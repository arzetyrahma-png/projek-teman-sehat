package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalTime

enum class FieldError { REQUIRED, END_BEFORE_START, DATE_PAST, TIME_DUPLICATE, VALUE_INVALID }

object Validation {
  fun required(value: String): FieldError? = if (value.isBlank()) FieldError.REQUIRED else null

  fun requiredDate(value: LocalDate?): FieldError? = if (value == null) FieldError.REQUIRED else null
  fun endDate(start: LocalDate?, end: LocalDate?): FieldError? =
    if (start != null && end != null && end.isBefore(start)) FieldError.END_BEFORE_START else null

  fun checkupDate(date: LocalDate?, today: LocalDate): FieldError? =
    when {
      date == null -> FieldError.REQUIRED
      date.isBefore(today) -> FieldError.DATE_PAST
      else -> null
    }

  fun times(times: List<LocalTime>): FieldError? = if (times.isEmpty()) FieldError.REQUIRED else null
  fun duplicateTimeIndexes(times: List<LocalTime>): Set<Int> {
    val seen = HashSet<LocalTime>()
    val duplicates = mutableSetOf<Int>()
    times.forEachIndexed { index, time ->
      if (!seen.add(time)) duplicates += index
    }
    return duplicates
  }
  fun optionalText(value: String): String? {
    val trimmed = value.trim()
    return if (trimmed.isEmpty()) null else trimmed
  }
}
