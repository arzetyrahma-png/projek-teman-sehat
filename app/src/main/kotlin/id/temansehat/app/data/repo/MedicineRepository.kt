package id.temansehat.app.data.repo

import androidx.room.withTransaction
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import id.temansehat.app.data.db.dao.MedicineWithTimes
import id.temansehat.app.domain.DoseSchedule
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

/** Isian formulir Tambah atau Ubah obat yang sudah lolos pemeriksaan. */
data class MedicineInput(
  val name: String,
  val dose: String,
  val usageRule: String?,
  val times: List<LocalTime>,
  val startDate: LocalDate,
  val endDate: LocalDate?,
)

/** Data obat dan jadwal minumnya. */
class MedicineRepository(
  private val db: AppDatabase,
  private val doses: DoseRepository,
  private val clock: AppClock,
  private val listener: ScheduleChangeListener,
) {
  private val dao = db.medicineDao()

  fun observeAll(): Flow<List<MedicineWithTimes>> = dao.observeAllWithTimes()

  fun observe(id: Long): Flow<MedicineWithTimes?> = dao.observeWithTimes(id)

  suspend fun get(id: Long): MedicineWithTimes? = dao.getWithTimes(id)

  /** Menambah obat baru. Hasilnya id obat. */
  suspend fun add(input: MedicineInput): Long {
    val now = clock.now()
    val instant = clock.instant()
    val id =
      db.withTransaction {
        val id =
          dao.insert(
            MedicineEntity(
              name = input.name.trim(),
              dose = input.dose.trim(),
              usageRule = input.usageRule?.trim()?.ifEmpty { null },
              startDate = input.startDate,
              endDate = input.endDate,
              createdAt = instant,
              updatedAt = instant,
              ledgerThrough = DoseSchedule.initialLedgerThrough(input.startDate, now),
            )
          )
        dao.insertTimes(input.times.distinct().map { MedicineTimeEntity(medicineId = id, time = it) })
        id
      }
    listener.onScheduleChanged()
    return id
  }

  /**
   * Mengubah obat. Sebelum jadwal diubah, buku dosis diisi dulu dengan jadwal lama sampai saat ini,
   * supaya riwayat yang sudah lewat tidak ikut berubah.
   */
  suspend fun update(id: Long, input: MedicineInput) {
    db.withTransaction {
      val now = clock.now()
      val current = dao.getWithTimes(id) ?: return@withTransaction
      doses.catchUp(current, now)
      val old = dao.getWithTimes(id)?.medicine ?: return@withTransaction
      // Obat yang belum mulai: batas buku dosis mengikuti tanggal mulai yang baru.
      // Obat yang sudah mulai: batas tidak pernah mundur.
      val ledgerThrough =
        if (old.startDate.isAfter(now.toLocalDate())) DoseSchedule.initialLedgerThrough(input.startDate, now) else maxOf(old.ledgerThrough, now)
      dao.update(
        old.copy(
          name = input.name.trim(),
          dose = input.dose.trim(),
          usageRule = input.usageRule?.trim()?.ifEmpty { null },
          startDate = input.startDate,
          endDate = input.endDate,
          updatedAt = clock.instant(),
          ledgerThrough = ledgerThrough,
        )
      )
      val oldTimes = current.times.map { it.time }.toSet()
      val newTimes = input.times.toSet()
      val removed = (oldTimes - newTimes).toList()
      val added = (newTimes - oldTimes).map { MedicineTimeEntity(medicineId = id, time = it) }
      if (removed.isNotEmpty()) dao.deleteTimes(id, removed)
      if (added.isNotEmpty()) dao.insertTimes(added)
    }
    listener.onScheduleChanged()
  }

  /** Menghapus obat beserta waktu minum dan riwayatnya. */
  suspend fun delete(id: Long) {
    dao.delete(id)
    listener.onScheduleChanged()
  }
}
