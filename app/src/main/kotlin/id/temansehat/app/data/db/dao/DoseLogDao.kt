package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIgnore(rows: List<DoseLogEntity>)

  @Insert suspend fun insertAll(rows: List<DoseLogEntity>)

  @Query("SELECT * FROM dose_log WHERE date = :date ORDER BY scheduledTime, medicineName COLLATE NOCASE")
  fun observeForDate(date: LocalDate): Flow<List<DoseLogEntity>>

  @Query("SELECT * FROM dose_log WHERE medicineId = :medicineId AND date = :date AND scheduledTime = :time")
  suspend fun get(medicineId: Long, date: LocalDate, time: LocalTime): DoseLogEntity?

  @Query("SELECT * FROM dose_log WHERE medicineId = :medicineId AND date = :date AND scheduledTime = :time")
  fun observe(medicineId: Long, date: LocalDate, time: LocalTime): Flow<DoseLogEntity?>

  @Query(
    "UPDATE dose_log SET status = :status, confirmedAt = :confirmedAt " +
      "WHERE medicineId = :medicineId AND date = :date AND scheduledTime = :time"
  )
  suspend fun setStatus(medicineId: Long, date: LocalDate, time: LocalTime, status: DoseStatus, confirmedAt: Instant?): Int

  @Query("SELECT * FROM dose_log WHERE status = 'PENDING' AND date BETWEEN :from AND :to")
  suspend fun getPendingBetween(from: LocalDate, to: LocalDate): List<DoseLogEntity>

  @Query("SELECT * FROM dose_log ORDER BY date DESC, scheduledTime DESC, medicineName COLLATE NOCASE")
  fun observeAll(): Flow<List<DoseLogEntity>>

  @Query("SELECT * FROM dose_log") suspend fun getAll(): List<DoseLogEntity>

  @Query("DELETE FROM dose_log") suspend fun deleteAll()
}
