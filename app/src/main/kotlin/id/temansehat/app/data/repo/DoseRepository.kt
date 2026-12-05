package id.temansehat.app.data.repo

import androidx.room.withTransaction
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.minuteTicks
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.dao.MedicineWithTimes
import id.temansehat.app.domain.DoseSchedule
import id.temansehat.app.domain.ScheduleSpec
import id.temansehat.app.domain.TodayDose
import id.temansehat.app.domain.TodayDoseState
import id.temansehat.app.domain.TodayDoses
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Buku dosis: mencatat setiap jadwal minum obat yang waktunya sudah tiba,
 * dan statusnya (belum dikonfirmasi atau sudah diminum).
 */
class DoseRepository(private val db: AppDatabase, private val clock: AppClock) {
  private val medicineDao = db.medicineDao()
  private val logDao = db.doseLogDao()

  /** Mengisi buku dosis semua obat sampai [now]. Aman dipanggil berkali-kali. */
  suspend fun catchUpAll(now: LocalDateTime = clock.now()) {
    db.withTransaction { medicineDao.getAllWithTimes().forEach { catchUp(it, now) } }
  }

  /**
   * Mengisi buku dosis satu obat sampai [now] dengan jadwalnya saat ini.
   * Harus dipanggil di dalam transaksi, sebelum jadwal obat diubah.
   */
  internal suspend fun catchUp(item: MedicineWithTimes, now: LocalDateTime) {
    val medicine = item.medicine
    if (!now.isAfter(medicine.ledgerThrough)) {
      // Obat yang sudah mulai tidak boleh punya batas di masa depan, misalnya setelah jam ponsel dimundurkan.
      if (!medicine.startDate.isAfter(now.toLocalDate()) && medicine.ledgerThrough.isAfter(now)) {
        medicineDao.updateLedgerThrough(medicine.id, now)
      }
      return
    }
    val spec = ScheduleSpec(medicine.startDate, medicine.endDate, item.sortedTimes)
    val rows =
      DoseSchedule.occurrences(spec, medicine.ledgerThrough, now).map { at ->
        DoseLogEntity(
          medicineId = medicine.id,
          date = at.toLocalDate(),
          scheduledTime = at.toLocalTime(),
          medicineName = medicine.name,
          dose = medicine.dose,
          usageRule = medicine.usageRule,
          status = DoseStatus.PENDING,
          confirmedAt = null,
        )
      }
    if (rows.isNotEmpty()) logDao.insertIgnore(rows)
    medicineDao.updateLedgerThrough(medicine.id, now)
  }

  /** Daftar obat hari ini untuk Beranda. Diperbarui setiap menit dan setiap kali data berubah. */
  @OptIn(ExperimentalCoroutinesApi::class)
  fun observeToday(): Flow<List<TodayDose>> {
    val ticks = clock.minuteTicks()
    val logsToday = clock.minuteTicks().map { it.toLocalDate() }.distinctUntilChanged().flatMapLatest { logDao.observeForDate(it) }
    return combine(ticks, medicineDao.observeAllWithTimes(), logsToday) { now, medicines, logs ->
        TodayDoses.build(medicines, logs, now)
      }
      .distinctUntilChanged()
  }

  /**
   * Satu jadwal minum obat untuk layar Konfirmasi minum obat.
   *
   * - Jika sudah ada di buku dosis: memakai status dan data yang tersimpan.
   * - Jika belum: jadwal itu harus ada di jadwal obat saat ini; statusnya "belum tiba" atau "belum dikonfirmasi".
   * - Hasil null jika obatnya sudah dihapus atau jadwal itu tidak ada.
   */
  fun observeDose(medicineId: Long, date: LocalDate, time: LocalTime): Flow<TodayDose?> =
    combine(clock.minuteTicks(), medicineDao.observeWithTimes(medicineId), logDao.observe(medicineId, date, time)) { now, item, log ->
        when {
          log != null ->
            TodayDose(
              medicineId = medicineId,
              date = date,
              time = time,
              name = log.medicineName,
              dose = log.dose,
              usageRule = log.usageRule,
              state = if (log.status == DoseStatus.TAKEN) TodayDoseState.TAKEN else TodayDoseState.PENDING,
            )
          item == null -> null
          else -> {
            val medicine = item.medicine
            val spec = ScheduleSpec(medicine.startDate, medicine.endDate, item.sortedTimes)
            if (!spec.isActiveOn(date) || time !in spec.times) {
              null
            } else {
              val state = if (date.atTime(time).isAfter(now)) TodayDoseState.NOT_DUE else TodayDoseState.PENDING
              TodayDose(medicineId, date, time, medicine.name, medicine.dose, medicine.usageRule, state)
            }
          }
        }
      }
      .distinctUntilChanged()

  /** Menandai jadwal sudah diminum. Hasil false jika obatnya sudah tidak ada atau jadwal itu tidak ada atau belum tiba. */
  suspend fun markTaken(medicineId: Long, date: LocalDate, time: LocalTime): Boolean =
    db.withTransaction {
      val confirmedAt = clock.instant()
      if (logDao.setStatus(medicineId, date, time, DoseStatus.TAKEN, confirmedAt) > 0) return@withTransaction true
      val item = medicineDao.getWithTimes(medicineId) ?: return@withTransaction false
      val medicine = item.medicine
      // Baris baru hanya untuk jadwal yang memang ada pada obat ini dan jamnya sudah tiba.
      val spec = ScheduleSpec(medicine.startDate, medicine.endDate, item.sortedTimes)
      if (!spec.isActiveOn(date) || time !in spec.times || date.atTime(time).isAfter(clock.now())) return@withTransaction false
      logDao.insertIgnore(
        listOf(
          DoseLogEntity(
            medicineId = medicineId,
            date = date,
            scheduledTime = time,
            medicineName = medicine.name,
            dose = medicine.dose,
            usageRule = medicine.usageRule,
            status = DoseStatus.TAKEN,
            confirmedAt = confirmedAt,
          )
        )
      )
      true
    }

  /** Membatalkan tanda sudah diminum ("Urungkan"). Jadwal kembali menjadi belum dikonfirmasi. */
  suspend fun markPending(medicineId: Long, date: LocalDate, time: LocalTime) {
    logDao.setStatus(medicineId, date, time, DoseStatus.PENDING, null)
  }

  /** Semua baris buku dosis untuk Riwayat. */
  fun observeAll(): Flow<List<DoseLogEntity>> = logDao.observeAll()

  /** Jadwal belum dikonfirmasi di antara dua tanggal, untuk mesin pengingat. */
  suspend fun pendingBetween(from: LocalDate, to: LocalDate): List<DoseLogEntity> = logDao.getPendingBetween(from, to)
}
