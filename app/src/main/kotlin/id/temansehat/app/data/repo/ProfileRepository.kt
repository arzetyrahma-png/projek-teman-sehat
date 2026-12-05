package id.temansehat.app.data.repo

import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.PatientEntity
import id.temansehat.app.data.db.PatientType
import id.temansehat.app.data.db.dao.PatientDao
import kotlinx.coroutines.flow.Flow

/** Profil pasien. Profil dibuat sekali saat pertama kali membuka aplikasi. */
class ProfileRepository(private val dao: PatientDao, private val clock: AppClock) {
  fun observe(): Flow<PatientEntity?> = dao.observe()

  suspend fun get(): PatientEntity? = dao.get()

  /** Menyimpan profil. Tanggal daftar diisi saat profil pertama dibuat dan tidak berubah. */
  suspend fun save(name: String, phone: String?, patientType: PatientType) {
    val registeredAt = dao.get()?.registeredAt ?: clock.instant()
    dao.upsert(PatientEntity(name = name.trim(), phone = phone?.trim()?.ifEmpty { null }, patientType = patientType, registeredAt = registeredAt))
  }
}
