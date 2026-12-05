package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.temansehat.app.data.db.CheckupEntity
import kotlinx.coroutines.flow.Flow

/** Akses data jadwal kontrol. */
@Dao
interface CheckupDao {
  @Query("SELECT * FROM checkup ORDER BY date, id") fun observeAll(): Flow<List<CheckupEntity>>

  @Query("SELECT * FROM checkup ORDER BY date, id") suspend fun getAll(): List<CheckupEntity>

  @Query("SELECT * FROM checkup WHERE id = :id") fun observe(id: Long): Flow<CheckupEntity?>

  @Query("SELECT * FROM checkup WHERE id = :id") suspend fun get(id: Long): CheckupEntity?

  @Insert suspend fun insert(checkup: CheckupEntity): Long

  @Insert suspend fun insertAll(checkups: List<CheckupEntity>)

  @Update suspend fun update(checkup: CheckupEntity)

  @Query("DELETE FROM checkup WHERE id = :id") suspend fun delete(id: Long)

  @Query("DELETE FROM checkup") suspend fun deleteAll()
}
