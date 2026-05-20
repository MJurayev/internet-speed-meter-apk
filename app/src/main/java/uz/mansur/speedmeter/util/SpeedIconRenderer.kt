package uz.mansur.speedmeter.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.util.Locale

/**
 * Render an internet-speed value into a small white-on-transparent bitmap
 * suitable for use as a notification small-icon. The status bar will
 * downscale this to ~24dp and apply its own tint mask.
 *
 * Layout (two lines):
 *   line 1 (large) — numeric value, e.g. "1.2" / "245" / "0"
 *   line 2 (small) — arrow + unit, e.g. "↓K" / "↑M"
 */
object SpeedIconRenderer {

    private const val SIZE = 96
    private const val VALUE_TEXT_SIZE = 46f
    private const val UNIT_TEXT_SIZE = 38f
    private const val VALUE_BASELINE_Y = 44f
    private const val UNIT_BASELINE_Y = 90f

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = VALUE_TEXT_SIZE
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = UNIT_TEXT_SIZE
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    fun render(bytesPerSec: Long, isDownload: Boolean): Bitmap {
        val (value, unit) = compactParts(bytesPerSec)
        val arrow = if (isDownload) "↓" else "↑"

        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // shrink value font slightly if string is wide (e.g. "999")
        if (value.length >= 3) {
            valuePaint.textSize = 38f
        } else {
            valuePaint.textSize = VALUE_TEXT_SIZE
        }

        canvas.drawText(value, SIZE / 2f, VALUE_BASELINE_Y, valuePaint)
        canvas.drawText("$arrow$unit", SIZE / 2f, UNIT_BASELINE_Y, unitPaint)
        return bmp
    }

    private fun compactParts(bps: Long): Pair<String, String> = when {
        bps <= 0L -> "0" to "K"
        bps < 1024L -> bps.toString() to "B"
        bps < 1024L * 1024L -> {
            val kb = bps / 1024.0
            val v = if (kb < 10.0) String.format(Locale.US, "%.1f", kb)
                    else kb.toInt().toString()
            v to "K"
        }
        bps < 1024L * 1024L * 1024L -> {
            val mb = bps / (1024.0 * 1024.0)
            val v = if (mb < 10.0) String.format(Locale.US, "%.1f", mb)
                    else mb.toInt().toString()
            v to "M"
        }
        else -> {
            val gb = bps / (1024.0 * 1024.0 * 1024.0)
            String.format(Locale.US, "%.1f", gb) to "G"
        }
    }
}
