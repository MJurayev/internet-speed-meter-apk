package uz.mansur.speedmeter.util

import java.text.DecimalFormat

object Formatters {
    private val df = DecimalFormat("#.##")

    fun speed(bytesPerSec: Long): String = bytes(bytesPerSec) + "/s"

    fun bytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return "${df.format(kb)} KB"
        val mb = kb / 1024.0
        if (mb < 1024) return "${df.format(mb)} MB"
        val gb = mb / 1024.0
        return "${df.format(gb)} GB"
    }
}
