package id.temansehat.app.domain

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderPlanTest {
  private val day = LocalDate.of(2026, 11, 12)

  private fun at(hour: Int, minute: Int = 0, date: LocalDate = day) = LocalDateTime.of(date, LocalTime.of(hour, minute))

  private fun log(id: Long, hour: Int, status: DoseStatus = DoseStatus.PENDING, date: LocalDate = day) =
    DoseLogEntity(id, id, date, LocalTime.of(hour, 0), "Obat $id", "1 tablet", null, status, null)

  private fun checkup(id: Long, date: LocalDate) = CheckupEntity(id, date, "Poli Penyakit Dalam", null, null, Instant.EPOCH)

  private fun medicine(id: Long, vararg hours: Int, end: LocalDate? = null) =
    MedicineWithTimes(
      MedicineEntity(id, "Obat $id", "1 tablet", null, day.minusDays(3), end, Instant.EPOCH, Instant.EPOCH, at(0)),
      hours.map { MedicineTimeEntity(0, id, LocalTime.of(it, 0)) },
    )

  @Test
  fun firstRunSendsNothing() = assertNull(ReminderPlan.notifyWindow(null, at(9)))

  @Test
  fun windowIsCappedAtTwoHoursAndEmptyWhenClockGoesBack() {
    assertEquals(NotifyWindow(at(7), at(9)), ReminderPlan.notifyWindow(at(1), at(9)))
    assertEquals(NotifyWindow(at(8, 30), at(9)), ReminderPlan.notifyWindow(at(8, 30), at(9)))
    assertNull(ReminderPlan.notifyWindow(at(10), at(9)))
    assertNull(ReminderPlan.notifyWindow(at(9), at(9)))
  }

  @Test
  fun twoMedicinesAtTheSameMinuteBothNotify() {
    val window = NotifyWindow(at(6, 59), at(7))
    val rows = listOf(log(1, 7), log(2, 7), log(3, 7, DoseStatus.TAKEN), log(4, 8))
    assertEquals(listOf(1L, 2L), ReminderPlan.dosesToNotify(rows, window).map { it.id })
  }

  @Test
  fun checkupNoticeOnlyOnTheDayBefore() {
    val tomorrow = day.plusDays(1)
    val window = NotifyWindow(at(7, 59), at(8))
    assertEquals(listOf(1L), ReminderPlan.checkupsToNotify(listOf(checkup(1, tomorrow), checkup(2, day.plusDays(2))), window).map { it.id })
    // Alarm yang terlambat sampai lewat tengah malam: kontrolnya sudah hari ini, tidak dikirim.
    val late = NotifyWindow(at(23, 0, day), at(0, 30, tomorrow))
    assertEquals(emptyList<CheckupEntity>(), ReminderPlan.checkupsToNotify(listOf(checkup(1, tomorrow)), late))
  }

  @Test
  fun nextTriggerPicksEarliestDoseOrCheckup() {
    val meds = listOf(medicine(1, 7, 19), medicine(2, 13))
    assertEquals(at(13), ReminderPlan.nextTrigger(meds, emptyList(), at(9)))
    assertEquals(at(8), ReminderPlan.nextTrigger(meds, listOf(checkup(1, day.plusDays(1))), at(7, 30)))
    assertEquals(at(7, date = day.plusDays(1)), ReminderPlan.nextTrigger(meds, emptyList(), at(19)))
    assertNull(ReminderPlan.nextTrigger(listOf(medicine(1, 7, end = day)), emptyList(), at(8)))
    assertNull(ReminderPlan.nextTrigger(emptyList(), listOf(checkup(1, day)), at(9)))
  }
}
