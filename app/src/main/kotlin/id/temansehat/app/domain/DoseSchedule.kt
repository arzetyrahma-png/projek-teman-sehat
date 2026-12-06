package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class ScheduleSpec(
  val startDate: LocalDate,
  val endDate: LocalDate?,
  val times: List<LocalTime>,
) {
  fun isActiveOn(date: LocalDate): Boolean = !date.isBefore(startDate) && (endDate == null || !date.isAfter(endDate))

  fun isFinished(today: LocalDate): Boolean = endDate != null && endDate.isBefore(today)
}

object DoseSchedule {
  const val MAX_CATCH_UP_DAYS = 366L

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

  fun nextAfter(spec: ScheduleSpec, after: LocalDateTime): LocalDateTime? {
    if (spec.times.isEmpty()) return null
    val times = spec.times.distinct().sorted()
    var day = maxOf(after.toLocalDate(), spec.startDate)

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

  fun initialLedgerThrough(startDate: LocalDate, now: LocalDateTime): LocalDateTime =
    maxOf(startDate, now.toLocalDate()).atStartOfDay().minusSeconds(1)
  val CHECKUP_REMINDER_TIME: LocalTime = LocalTime.of(8, 0)

  fun checkupReminderAt(checkupDate: LocalDate): LocalDateTime = checkupDate.minusDays(1).atTime(CHECKUP_REMINDER_TIME)
}
