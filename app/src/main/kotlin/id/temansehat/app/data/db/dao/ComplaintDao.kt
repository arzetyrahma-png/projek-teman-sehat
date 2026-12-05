package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.temansehat.app.data.db.ComplaintEntity
import kotlinx.coroutines.flow.Flow

/** Akses data catatan keluhan. Daftar diurutkan dari yang terbaru. */
@Dao
interface ComplaintDao {
  @Query("SELECT * FROM complaint ORDER BY date DESC, createdAt DESC") fun observeAll(): Flow<List<ComplaintEntity>>

  @Query("SELECT * FROM complaint") suspend fun getAll(): List<ComplaintEntity>

  @Query("SELECT * FROM complaint WHERE id = :id") suspend fun get(id: Long): ComplaintEntity?

  @Insert suspend fun insert(complaint: ComplaintEntity): Long

  @Insert suspend fun insertAll(complaints: List<ComplaintEntity>)

  @Update suspend fun update(complaint: ComplaintEntity)

  @Query("DELETE FROM complaint WHERE id = :id") suspend fun delete(id: Long)

  @Query("DELETE FROM complaint") suspend fun deleteAll()
}
