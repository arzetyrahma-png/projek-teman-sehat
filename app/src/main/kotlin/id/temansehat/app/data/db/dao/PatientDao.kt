package id.temansehat.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import id.temansehat.app.data.db.PatientEntity
import kotlinx.coroutines.flow.Flow

/** Akses data profil pasien. Hanya ada satu baris. */
@Dao
interface PatientDao {
  @Query("SELECT * FROM patient WHERE id = ${PatientEntity.SINGLE_ID}")
  fun observe(): Flow<PatientEntity?>

  @Query("SELECT * FROM patient WHERE id = ${PatientEntity.SINGLE_ID}")
  suspend fun get(): PatientEntity?

  /** Menyimpan profil baru atau memperbarui yang lama. Tabel lain tidak bergantung pada tabel ini. */
  @Upsert suspend fun upsert(patient: PatientEntity)

  @Insert suspend fun insert(patient: PatientEntity)

  @Query("DELETE FROM patient") suspend fun deleteAll()
}
