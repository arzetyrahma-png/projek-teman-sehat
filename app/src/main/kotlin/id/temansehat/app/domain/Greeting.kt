package id.temansehat.app.domain

import java.time.LocalTime

/** Bagian hari untuk sapaan di Beranda. */
enum class DayPart { MORNING, NOON, AFTERNOON, EVENING }

object Greeting {
  /** Bagian hari untuk [time]. Waktu tepat di batas awal sudah masuk rentang itu, misalnya 04.00 sudah pagi. */
  fun partOf(time: LocalTime): DayPart {
    val minute = time.hour * 60 + time.minute
    return when {
      // 00.00 sampai 03.59
      minute < 4 * 60 -> DayPart.EVENING
      // 04.00 sampai 10.59
      minute < 11 * 60 -> DayPart.MORNING
      // 11.00 sampai 14.59
      minute < 15 * 60 -> DayPart.NOON
      // 15.00 sampai 17.59
      minute < 18 * 60 -> DayPart.AFTERNOON
      // 18.00 sampai 23.59
      else -> DayPart.EVENING
    }
  }
}
