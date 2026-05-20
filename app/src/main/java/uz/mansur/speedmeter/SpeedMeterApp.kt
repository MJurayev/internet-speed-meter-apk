package uz.mansur.speedmeter

import android.app.Application
import uz.mansur.speedmeter.data.AppDatabase

class SpeedMeterApp : Application() {
    val database by lazy { AppDatabase.get(this) }
}
