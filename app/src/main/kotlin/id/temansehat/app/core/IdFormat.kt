package id.temansehat.app.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Format tanggal dan jam dalam Bahasa Indonesia.
 *
 * Selalu memakai locale id-ID, bukan bahasa ponsel, supaya tampilan sama di semua ponsel.
 * Contoh hasil: "3 Desember 2026", "Kamis, 3 Desember 2026", "07.00".
 */
object IdFormat {
  /** Locale Bahasa Indonesia. */
  val Locale: Locale = java.util.Locale.forLanguageTag("id-ID")

  private val date = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale)
  private val dayDate = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale)
  private val time = DateTimeFormatter.ofPattern("HH.mm", Locale)
  private val shortMonth = DateTimeFormatter.ofPattern("MMM", Locale)
  private val isoDate = DateTimeFormatter.ISO_LOCAL_DATE

  /** "3 Desember 2026" */
  fun date(value: LocalDate): String = date.format(value)

  /** "Kamis, 3 Desember 2026" */
  fun dayDate(value: LocalDate): String = dayDate.format(value)

  /** "07.00" */
  fun time(value: LocalTime): String = time.format(value)

  /** Nama bulan singkat dengan huruf awal kapital, misalnya "Des" untuk kotak tanggal di Beranda. */
  fun shortMonth(value: LocalDate): String =
    shortMonth.format(value).removeSuffix(".").replaceFirstChar { it.titlecase(Locale) }

  /** "2026-12-03", untuk nama file salinan. */
  fun isoDate(value: LocalDate): String = isoDate.format(value)

  /**
   * Mengubah nilai milidetik dari DatePicker Material ke tanggal.
   * DatePicker selalu memakai UTC, jadi zona waktu ponsel tidak boleh ikut dihitung.
   */
  fun dateFromPickerMillis(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

  /** Kebalikan dari [dateFromPickerMillis]. */
  fun dateToPickerMillis(value: LocalDate): Long = value.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

  /** Jam setempat dari sebuah [Instant], misalnya jam konfirmasi minum obat. */
  fun localTime(instant: Instant, zone: ZoneId): LocalTime = instant.atZone(zone).toLocalTime()
}
