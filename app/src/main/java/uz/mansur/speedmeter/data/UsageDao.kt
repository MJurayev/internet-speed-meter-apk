package uz.mansur.speedmeter.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class MonthlyUsage(
    val month: String,
    val rx: Long,
    val tx: Long
)

@Dao
interface UsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UsageEntity)

    @Query("UPDATE usage SET rxBytes = rxBytes + :rxDelta, txBytes = txBytes + :txDelta WHERE date = :date")
    suspend fun addDelta(date: String, rxDelta: Long, txDelta: Long): Int

    @Query("SELECT * FROM usage ORDER BY date DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<UsageEntity>>

    @Query("SELECT * FROM usage WHERE date = :date")
    fun observeByDate(date: String): Flow<UsageEntity?>

    @Query("SELECT SUBSTR(date,1,7) AS month, SUM(rxBytes) AS rx, SUM(txBytes) AS tx FROM usage GROUP BY month ORDER BY month DESC LIMIT :limit")
    fun observeMonthly(limit: Int): Flow<List<MonthlyUsage>>

    @Query("DELETE FROM usage WHERE date < :cutoff")
    suspend fun deleteOlderThan(cutoff: String): Int
}
