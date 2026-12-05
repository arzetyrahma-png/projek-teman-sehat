package id.temansehat.app.domain

import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Keadaan satu jadwal minum obat di Beranda. */
enum class TodayDoseState {
  /** Jamnya belum tiba. Kartu hanya menampilkan jam, nama, dan dosis. */
  NOT_DUE,

  /** Jamnya sudah tiba dan belum ditandai. Kartu menampilkan "Belum dikonfirmasi" dan tombol konfirmasi. */
  PENDING,

  /** Sudah ditandai diminum. */
  TAKEN,
}

/** Satu jadwal minum obat hari ini. */
data class TodayDose(
  val medicineId: Long,
  val date: LocalDate,
  val time: LocalTime,
  val name: String,
  val dose: String,
  val usageRule: String?,
  val state: TodayDoseState,
)

object TodayDoses {
  /**
   * Menyusun daftar obat hari ini dari buku dosis dan jadwal saat ini.
   *
   * - Baris di buku dosis untuk hari ini dipakai apa adanya (status tersimpan).
   * - Jadwal hari ini yang belum punya baris: jika jamnya belum tiba, "belum tiba";
   *   jika sudah tiba dan masih di dalam masa catat obat itu, "belum dikonfirmasi"
   *   (barisnya akan dibuat oleh pengisian buku dosis berikutnya).
   *
   * Hasil diurutkan menurut jam, lalu nama obat.
   */
  fun build(medicines: List<MedicineWithTimes>, logsToday: List<DoseLogEntity>, now: LocalDateTime): List<TodayDose> {
    val today = now.toLocalDate()
    val result = mutableListOf<TodayDose>()
    val logged = HashSet<Pair<Long, LocalTime>>()
    for (log in logsToday) {
      if (log.date != today) continue
      logged += log.medicineId to log.scheduledTime
      result +=
        TodayDose(
          medicineId = log.medicineId,
          date = log.date,
          time = log.scheduledTime,
          name = log.medicineName,
          dose = log.dose,
          usageRule = log.usageRule,
          state = if (log.status == DoseStatus.TAKEN) TodayDoseState.TAKEN else TodayDoseState.PENDING,
        )
    }
    for (item in medicines) {
      val medicine = item.medicine
      val spec = ScheduleSpec(medicine.startDate, medicine.endDate, item.sortedTimes)
      if (!spec.isActiveOn(today)) continue
      for (time in spec.times.distinct()) {
        if ((medicine.id to time) in logged) continue
        val at = today.atTime(time)
        val state =
          when {
            at.isAfter(now) -> TodayDoseState.NOT_DUE
            at.isAfter(medicine.ledgerThrough) -> TodayDoseState.PENDING
            // Jadwal ini sengaja tidak dicatat, misalnya obat baru ditambahkan sesudah jam ini.
            else -> null
          } ?: continue
        result += TodayDose(medicine.id, today, time, medicine.name, medicine.dose, medicine.usageRule, state)
      }
    }
    return result.sortedWith(compareBy<TodayDose> { it.time }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }.thenBy { it.medicineId })
  }
}
