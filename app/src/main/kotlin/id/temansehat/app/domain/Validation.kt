package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalTime

/** Jenis galat di formulir. Teksnya ada di strings.xml (lihat FieldError.messageRes di lapisan UI). */
enum class FieldError { REQUIRED, END_BEFORE_START, DATE_PAST, TIME_DUPLICATE, VALUE_INVALID }

/** Aturan isian formulir. Fungsi yang mengembalikan [FieldError] memberi null jika isiannya sudah benar. */
object Validation {
  /** REQUIRED jika teks kosong atau hanya spasi. */
  fun required(value: String): FieldError? = if (value.isBlank()) FieldError.REQUIRED else null

  /** REQUIRED jika tanggal belum dipilih. */
  fun requiredDate(value: LocalDate?): FieldError? = if (value == null) FieldError.REQUIRED else null

  /** END_BEFORE_START jika end != null dan end sebelum start (tanggal sama boleh). null jika start null. */
  fun endDate(start: LocalDate?, end: LocalDate?): FieldError? =
    if (start != null && end != null && end.isBefore(start)) FieldError.END_BEFORE_START else null

  /** REQUIRED jika null; DATE_PAST jika sebelum today (hari ini boleh). */
  fun checkupDate(date: LocalDate?, today: LocalDate): FieldError? =
    when {
      date == null -> FieldError.REQUIRED
      date.isBefore(today) -> FieldError.DATE_PAST
      else -> null
    }

  /** REQUIRED jika daftar kosong. */
  fun times(times: List<LocalTime>): FieldError? = if (times.isEmpty()) FieldError.REQUIRED else null

  /** Indeks waktu yang sama dengan waktu SEBELUMNYA di daftar (kemunculan pertama tidak ditandai). Contoh [07.00, 19.00, 07.00] → {2}. */
  fun duplicateTimeIndexes(times: List<LocalTime>): Set<Int> {
    val seen = HashSet<LocalTime>()
    val duplicates = mutableSetOf<Int>()
    times.forEachIndexed { index, time ->
      // add mengembalikan false jika waktu ini sudah pernah muncul.
      if (!seen.add(time)) duplicates += index
    }
    return duplicates
  }

  /** Teks opsional: null jika kosong/spasi, selain itu teks yang sudah di-trim. */
  fun optionalText(value: String): String? {
    val trimmed = value.trim()
    return if (trimmed.isEmpty()) null else trimmed
  }
}
