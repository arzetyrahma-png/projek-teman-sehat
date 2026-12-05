package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.temansehat.app.data.db.MeasurementEntity
import kotlinx.coroutines.flow.Flow

/** Akses data catatan kesehatan. Daftar diurutkan dari yang terbaru. */
@Dao
interface MeasurementDao {
  @Query("SELECT * FROM measurement ORDER BY date DESC, createdAt DESC") fun observeAll(): Flow<List<MeasurementEntity>>

  @Query("SELECT * FROM measurement") suspend fun getAll(): List<MeasurementEntity>

  @Query("SELECT * FROM measurement WHERE id = :id") suspend fun get(id: Long): MeasurementEntity?

  @Insert suspend fun insert(measurement: MeasurementEntity): Long

  @Insert suspend fun insertAll(measurements: List<MeasurementEntity>)

  @Update suspend fun update(measurement: MeasurementEntity)

  @Query("DELETE FROM measurement WHERE id = :id") suspend fun delete(id: Long)

  @Query("DELETE FROM measurement") suspend fun deleteAll()
}
