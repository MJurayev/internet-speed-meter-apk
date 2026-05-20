package uz.mansur.speedmeter

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.mansur.speedmeter.service.SpeedMeterService
import uz.mansur.speedmeter.ui.HomeScreen
import uz.mansur.speedmeter.ui.StatsViewModel
import uz.mansur.speedmeter.ui.StatsViewModelFactory
import uz.mansur.speedmeter.ui.theme.SpeedMeterTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        startMeterService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationPermissionThenStart()

        setContent {
            SpeedMeterTheme {
                val app = applicationContext as SpeedMeterApp
                val vm: StatsViewModel = viewModel(
                    factory = StatsViewModelFactory(app.database)
                )
                HomeScreen(
                    viewModel = vm,
                    onOpenNotificationSettings = ::openNotificationSettings
                )
            }
        }
    }

    private fun ensureNotificationPermissionThenStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startMeterService()
    }

    private fun startMeterService() {
        val intent = Intent(this, SpeedMeterService::class.java)
        ContextCompat.startForegroundService(this, intent)
    }

    private fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        startActivity(intent)
    }
}
