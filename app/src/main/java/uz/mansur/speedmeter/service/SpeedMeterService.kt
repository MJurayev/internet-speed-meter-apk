package uz.mansur.speedmeter.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.net.TrafficStats
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.mansur.speedmeter.MainActivity
import uz.mansur.speedmeter.R
import uz.mansur.speedmeter.SpeedMeterApp
import uz.mansur.speedmeter.data.UsageRepository
import uz.mansur.speedmeter.util.Formatters
import uz.mansur.speedmeter.util.SpeedIconRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Foreground service that:
 *  - polls TrafficStats every TICK_MS
 *  - posts TWO ongoing notifications (one for ↓ download, one for ↑ upload)
 *    each with a dynamically-rendered bitmap small-icon showing the speed
 *    value, so both numbers appear simultaneously in the status bar
 *  - accumulates daily totals into Room (purges anything older than 90 days)
 */
class SpeedMeterService : LifecycleService() {

    private lateinit var nm: NotificationManager
    private lateinit var repo: UsageRepository

    private var lastRx = 0L
    private var lastTx = 0L
    private var lastTickMs = 0L

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    override fun onCreate() {
        super.onCreate()
        nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel()

        val app = applicationContext as SpeedMeterApp
        repo = UsageRepository(app.database.usageDao())

        // The "down" notification is the foreground anchor (keeps the
        // service alive); the "up" one is posted alongside as a regular
        // ongoing notification so both icons render in the status bar.
        startInForeground(buildSpeedNotification(0L, isDownload = true))
        nm.notify(NOTIF_ID_UP, buildSpeedNotification(0L, isDownload = false))

        lastRx = safeRx()
        lastTx = safeTx()
        lastTickMs = SystemClock.elapsedRealtime()

        lifecycleScope.launch { meterLoop() }
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { repo.purgeOlderThanDays(RETENTION_DAYS) }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    override fun onDestroy() {
        nm.cancel(NOTIF_ID_UP)
        super.onDestroy()
    }

    private fun startInForeground(notif: Notification) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIF_ID_DOWN, notif, type)
    }

    private suspend fun meterLoop() {
        while (lifecycleScope.isActive) {
            delay(TICK_MS)
            val nowMs = SystemClock.elapsedRealtime()
            val rx = safeRx()
            val tx = safeTx()

            if (rx < 0 || tx < 0) {
                nm.notify(NOTIF_ID_DOWN, buildUnsupportedNotification())
                nm.cancel(NOTIF_ID_UP)
                continue
            }

            val dtMs = (nowMs - lastTickMs).coerceAtLeast(1L)
            val rxDelta = (rx - lastRx).coerceAtLeast(0L)
            val txDelta = (tx - lastTx).coerceAtLeast(0L)
            val rxBps = (rxDelta * 1000L) / dtMs
            val txBps = (txDelta * 1000L) / dtMs

            if (rxDelta > 0 || txDelta > 0) {
                val today = dateFmt.format(Date())
                runCatching { repo.addUsage(today, rxDelta, txDelta) }
            }

            lastRx = rx
            lastTx = tx
            lastTickMs = nowMs

            nm.notify(NOTIF_ID_DOWN, buildSpeedNotification(rxBps, isDownload = true))
            nm.notify(NOTIF_ID_UP, buildSpeedNotification(txBps, isDownload = false))
        }
    }

    private fun safeRx(): Long {
        val v = TrafficStats.getTotalRxBytes()
        return if (v == TrafficStats.UNSUPPORTED.toLong()) -1L else v
    }

    private fun safeTx(): Long {
        val v = TrafficStats.getTotalTxBytes()
        return if (v == TrafficStats.UNSUPPORTED.toLong()) -1L else v
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildSpeedNotification(bytesPerSec: Long, isDownload: Boolean): Notification {
        val icon = IconCompat.createWithBitmap(
            SpeedIconRenderer.render(bytesPerSec, isDownload)
        )
        val arrow = if (isDownload) "↓" else "↑"
        val label = if (isDownload) "Yuklab olish" else "Yuborish"
        val title = "$arrow ${Formatters.speed(bytesPerSec)}  ($label)"

        val pi = PendingIntent.getActivity(
            this,
            if (isDownload) 0 else 1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(getString(R.string.notif_tap_to_open))
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setColor(Color.parseColor("#2196F3"))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSortKey(if (isDownload) "0_down" else "1_up")
            .setContentIntent(pi)
            .build()
    }

    private fun buildUnsupportedNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_speed)
            .setContentTitle(getString(R.string.unsupported_title))
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pi)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "speed_meter_channel"
        const val NOTIF_ID_DOWN = 1001
        const val NOTIF_ID_UP = 1002
        const val TICK_MS = 1000L
        const val RETENTION_DAYS = 90
    }
}
