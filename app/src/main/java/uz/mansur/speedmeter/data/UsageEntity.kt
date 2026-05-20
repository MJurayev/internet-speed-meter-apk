package uz.mansur.speedmeter.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage")
data class UsageEntity(
    @PrimaryKey val date: String,
    val rxBytes: Long,
    val txBytes: Long
)
