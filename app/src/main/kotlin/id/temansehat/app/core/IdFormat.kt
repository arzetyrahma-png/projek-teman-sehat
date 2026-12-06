package id.temansehat.app.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object IdFormat {
  val Locale: Locale = java.util.Locale.forLanguageTag("id-ID")

  private val date = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale)
  private val dayDate = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale)
  private val time = DateTimeFormatter.ofPattern("HH.mm", Locale)
  private val shortMonth = DateTimeFormatter.ofPattern("MMM", Locale)
  private val isoDate = DateTimeFormatter.ISO_LOCAL_DATE

  fun date(value: LocalDate): String = date.format(value)

  fun dayDate(value: LocalDate): String = dayDate.format(value)

  fun time(value: LocalTime): String = time.format(value)

  fun shortMonth(value: LocalDate): String =
    shortMonth.format(value).removeSuffix(".").replaceFirstChar { it.titlecase(Locale) }

  fun isoDate(value: LocalDate): String = isoDate.format(value)

  fun dateFromPickerMillis(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

  fun dateToPickerMillis(value: LocalDate): Long = value.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

  fun localTime(instant: Instant, zone: ZoneId): LocalTime = instant.atZone(zone).toLocalTime()
}
