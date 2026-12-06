package id.temansehat.app.domain

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.LocalDateTime

data class NotifyWindow(val start: LocalDateTime, val end: LocalDateTime) {
  operator fun contains(at: LocalDateTime): Boolean = at.isAfter(start) && !at.isAfter(end)
}

object ReminderPlan {
  const val MAX_LATE_HOURS = 2L

  fun notifyWindow(lastNotifiedThrough: LocalDateTime?, now: LocalDateTime): NotifyWindow? {
    if (lastNotifiedThrough == null) return null
    val floor = now.minusHours(MAX_LATE_HOURS)
    val start = if (lastNotifiedThrough.isBefore(floor)) floor else lastNotifiedThrough
    return if (now.isAfter(start)) NotifyWindow(start, now) else null
  }

  fun dosesToNotify(rows: List<DoseLogEntity>, window: NotifyWindow): List<DoseLogEntity> =
    rows.filter { it.status == DoseStatus.PENDING && it.date.atTime(it.scheduledTime) in window }.sortedBy { it.date.atTime(it.scheduledTime) }

  fun checkupsToNotify(checkups: List<CheckupEntity>, window: NotifyWindow): List<CheckupEntity> =
    checkups.filter { DoseSchedule.checkupReminderAt(it.date) in window && it.date == window.end.toLocalDate().plusDays(1) }

  fun nextTrigger(medicines: List<MedicineWithTimes>, checkups: List<CheckupEntity>, now: LocalDateTime): LocalDateTime? {
    val doseTimes =
      medicines.mapNotNull { item ->
        val m = item.medicine
        DoseSchedule.nextAfter(ScheduleSpec(m.startDate, m.endDate, item.sortedTimes), now)
      }
    val checkupTimes = checkups.map { DoseSchedule.checkupReminderAt(it.date) }.filter { it.isAfter(now) }
    return (doseTimes + checkupTimes).minOrNull()
  }
}
