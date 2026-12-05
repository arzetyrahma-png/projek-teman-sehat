package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Jadwal satu obat: berlaku dari [startDate] sampai [endDate] (atau seterusnya), pada setiap jam di [times]. */
data class ScheduleSpec(
  val startDate: LocalDate,
  val endDate: LocalDate?,
  val times: List<LocalTime>,
) {
  /** Apakah obat ini dijadwalkan pada [date]. */
  fun isActiveOn(date: LocalDate): Boolean = !date.isBefore(startDate) && (endDate == null || !date.isAfter(endDate))

  /** Apakah masa minum obat sudah berakhir pada [today]. */
  fun isFinished(today: LocalDate): Boolean = endDate != null && endDate.isBefore(today)
}

/** Perhitungan jadwal minum obat. Semua waktu memakai jam setempat. */
object DoseSchedule {
  /**
   * Batas paling jauh ke belakang saat mengisi buku dosis.
   * Jika aplikasi lama tidak dibuka, jadwal yang lebih lama dari ini tidak dicatat.
   */
  const val MAX_CATCH_UP_DAYS = 366L

  /**
   * Semua jadwal setelah [fromExclusive] sampai dengan [toInclusive], urut dari yang paling awal.
   * Rentang dibatasi [MAX_CATCH_UP_DAYS] hari sebelum [toInclusive].
   */
  fun occurrences(spec: ScheduleSpec, fromExclusive: LocalDateTime, toInclusive: LocalDateTime): List<LocalDateTime> {
    if (spec.times.isEmpty() || !toInclusive.isAfter(fromExclusive)) return emptyList()
    val floor = toInclusive.minusDays(MAX_CATCH_UP_DAYS)
    val from = if (fromExclusive.isBefore(floor)) floor else fromExclusive
    var day = maxOf(from.toLocalDate(), spec.startDate)
    val lastDay = spec.endDate?.let { minOf(it, toInclusive.toLocalDate()) } ?: toInclusive.toLocalDate()
    val times = spec.times.distinct().sorted()
    val result = mutableListOf<LocalDateTime>()
    while (!day.isAfter(lastDay)) {
      for (time in times) {
        val at = day.atTime(time)
        if (at.isAfter(from) && !at.isAfter(toInclusive)) result += at
      }
      day = day.plusDays(1)
    }
    return result
  }

  /** Jadwal pertama yang jatuh sesudah [after], atau null jika tidak ada lagi. */
  fun nextAfter(spec: ScheduleSpec, after: LocalDateTime): LocalDateTime? {
    if (spec.times.isEmpty()) return null
    val times = spec.times.distinct().sorted()
    var day = maxOf(after.toLocalDate(), spec.startDate)
    // Jadwal berulang setiap hari, jadi jadwal berikutnya pasti ada dalam dua hari pertama.
    repeat(2) {
      if (spec.endDate != null && day.isAfter(spec.endDate)) return null
      for (time in times) {
        val at = day.atTime(time)
        if (at.isAfter(after)) return at
      }
      day = day.plusDays(1)
    }
    return null
  }

  /**
   * Batas awal buku dosis untuk obat baru: awal hari mulai, tetapi tidak sebelum hari ini.
   * Jadwal hari ini yang jamnya sudah lewat ikut dicatat sebagai "Belum dikonfirmasi",
   * supaya pasien masih bisa menandainya. Hari-hari sebelumnya tidak diisi.
   */
  fun initialLedgerThrough(startDate: LocalDate, now: LocalDateTime): LocalDateTime =
    maxOf(startDate, now.toLocalDate()).atStartOfDay().minusSeconds(1)

  /** Jam pengingat kontrol: sehari sebelumnya pukul 08.00. */
  val CHECKUP_REMINDER_TIME: LocalTime = LocalTime.of(8, 0)

  fun checkupReminderAt(checkupDate: LocalDate): LocalDateTime = checkupDate.minusDays(1).atTime(CHECKUP_REMINDER_TIME)
}
