package uz.mansur.speedmeter.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UsageRepository(private val dao: UsageDao) {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    suspend fun addUsage(date: String, rxDelta: Long, txDelta: Long) {
        val updated = dao.addDelta(date, rxDelta, txDelta)
        if (updated == 0) {
            dao.upsert(UsageEntity(date, rxDelta, txDelta))
        }
    }

    fun observeToday(): Flow<UsageEntity?> = dao.observeByDate(todayKey())

    fun observeRecentDays(limit: Int): Flow<List<UsageEntity>> = dao.observeRecent(limit)

    fun observeMonthly(limit: Int): Flow<List<MonthlyUsage>> = dao.observeMonthly(limit)

    suspend fun purgeOlderThanDays(days: Int) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -days) }
        val cutoff = dateFmt.format(cal.time)
        dao.deleteOlderThan(cutoff)
    }

    fun todayKey(): String = dateFmt.format(Date())
}
