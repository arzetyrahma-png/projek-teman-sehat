package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DoseScheduleTest {
  private val seven = LocalTime.of(7, 0)
  private val nineteen = LocalTime.of(19, 0)
  private val metformin = ScheduleSpec(LocalDate.of(2026, 11, 10), null, listOf(nineteen, seven))

  private fun at(day: Int, hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 11, day, hour, minute)

  @Test
  fun occurrencesAreHalfOpenAndSorted() {
    val result = DoseSchedule.occurrences(metformin, at(12, 7), at(13, 7))
    // 07.00 tanggal 12 tidak ikut (batas awal tidak termasuk), 07.00 tanggal 13 ikut.
    assertEquals(listOf(at(12, 19), at(13, 7)), result)
  }

  @Test
  fun occurrencesRespectStartAndEndDate() {
    val spec = ScheduleSpec(LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 13), listOf(seven))
    val result = DoseSchedule.occurrences(spec, at(1, 0), at(20, 0))
    assertEquals(listOf(at(12, 7), at(13, 7)), result)
  }

  @Test
  fun occurrencesEmptyWhenRangeEmptyOrNoTimes() {
    assertTrue(DoseSchedule.occurrences(metformin, at(13, 7), at(13, 7)).isEmpty())
    assertTrue(DoseSchedule.occurrences(metformin.copy(times = emptyList()), at(12, 0), at(14, 0)).isEmpty())
  }

  @Test
  fun occurrencesClampedToMaxCatchUp() {
    val now = at(12, 8)
    val result = DoseSchedule.occurrences(metformin.copy(startDate = LocalDate.of(2020, 1, 1)), LocalDateTime.of(2020, 1, 1, 0, 0), now)
    assertEquals(now.minusDays(DoseSchedule.MAX_CATCH_UP_DAYS), result.first().minusHours(11))
  }

  @Test
  fun duplicateTimesCountOnce() {
    val spec = metformin.copy(times = listOf(seven, seven))
    assertEquals(listOf(at(12, 7)), DoseSchedule.occurrences(spec, at(12, 0), at(12, 8)))
  }

  @Test
  fun nextAfterSameDayNextDayAndEnd() {
    assertEquals(at(12, 19), DoseSchedule.nextAfter(metformin, at(12, 7)))
    assertEquals(at(13, 7), DoseSchedule.nextAfter(metformin, at(12, 19)))
    val ending = metformin.copy(endDate = LocalDate.of(2026, 11, 12))
    assertNull(DoseSchedule.nextAfter(ending, at(12, 19)))
    // Obat yang baru mulai besok.
    assertEquals(at(10, 7), DoseSchedule.nextAfter(metformin, at(1, 9)))
  }

  @Test
  fun initialLedgerThroughIncludesTodayOnly() {
    val now = at(12, 9)
    val through = DoseSchedule.initialLedgerThrough(LocalDate.of(2026, 11, 1), now)
    // 07.00 hari ini tercatat, hari sebelumnya tidak.
    assertEquals(listOf(at(12, 7)), DoseSchedule.occurrences(metformin, through, now))
    // Obat yang mulai minggu depan tidak punya jadwal sebelum hari mulai.
    val future = DoseSchedule.initialLedgerThrough(LocalDate.of(2026, 11, 20), now)
    assertTrue(future.isAfter(now))
  }

  @Test
  fun activeAndFinished() {
    val spec = ScheduleSpec(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 12), listOf(seven))
    assertTrue(spec.isActiveOn(LocalDate.of(2026, 11, 12)))
    assertFalse(spec.isActiveOn(LocalDate.of(2026, 11, 13)))
    assertFalse(spec.isFinished(LocalDate.of(2026, 11, 12)))
    assertTrue(spec.isFinished(LocalDate.of(2026, 11, 13)))
  }

  @Test
  fun checkupReminderIsDayBeforeAtEight() {
    assertEquals(LocalDateTime.of(2026, 12, 2, 8, 0), DoseSchedule.checkupReminderAt(LocalDate.of(2026, 12, 3)))
  }
}
