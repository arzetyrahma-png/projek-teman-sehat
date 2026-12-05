package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

/** Obat beserta semua waktu minumnya. */
data class MedicineWithTimes(
  @Embedded val medicine: MedicineEntity,
  @Relation(parentColumn = "id", entityColumn = "medicineId") val times: List<MedicineTimeEntity>,
) {
  /** Waktu minum yang sudah diurutkan dari pagi ke malam. */
  val sortedTimes: List<LocalTime>
    get() = times.map { it.time }.sorted()
}

/**
 * Akses data obat dan waktu minumnya.
 * Tidak ada REPLACE: mengganti baris obat akan ikut menghapus waktu minum dan riwayatnya.
 */
@Dao
interface MedicineDao {
  @Transaction
  @Query("SELECT * FROM medicine ORDER BY name COLLATE NOCASE, id")
  fun observeAllWithTimes(): Flow<List<MedicineWithTimes>>

  @Transaction
  @Query("SELECT * FROM medicine ORDER BY name COLLATE NOCASE, id")
  suspend fun getAllWithTimes(): List<MedicineWithTimes>

  @Transaction
  @Query("SELECT * FROM medicine WHERE id = :id")
  fun observeWithTimes(id: Long): Flow<MedicineWithTimes?>

  @Transaction
  @Query("SELECT * FROM medicine WHERE id = :id")
  suspend fun getWithTimes(id: Long): MedicineWithTimes?

  @Insert suspend fun insert(medicine: MedicineEntity): Long

  @Insert suspend fun insertAll(medicines: List<MedicineEntity>)

  @Update suspend fun update(medicine: MedicineEntity)

  @Query("UPDATE medicine SET ledgerThrough = :through WHERE id = :id")
  suspend fun updateLedgerThrough(id: Long, through: LocalDateTime)

  /** Menghapus obat. Waktu minum dan riwayat dosisnya ikut terhapus (CASCADE). */
  @Query("DELETE FROM medicine WHERE id = :id") suspend fun delete(id: Long)

  @Query("DELETE FROM medicine") suspend fun deleteAll()

  @Insert suspend fun insertTimes(times: List<MedicineTimeEntity>)

  @Query("DELETE FROM medicine_time WHERE medicineId = :medicineId AND time IN (:times)")
  suspend fun deleteTimes(medicineId: Long, times: List<LocalTime>)

  @Query("SELECT * FROM medicine_time") suspend fun getAllTimes(): List<MedicineTimeEntity>
}
