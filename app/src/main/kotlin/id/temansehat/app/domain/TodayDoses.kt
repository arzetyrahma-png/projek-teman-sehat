package id.temansehat.app.domain

import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class TodayDoseState {
  NOT_DUE,

  PENDING,

  TAKEN,
}

data class TodayDose(
  val medicineId: Long,
  val date: LocalDate,
  val time: LocalTime,
  val name: String,
  val dose: String,
  val usageRule: String?,
  val state: TodayDoseState,
)

object TodayDoses {
  fun build(medicines: List<MedicineWithTimes>, logsToday: List<DoseLogEntity>, now: LocalDateTime): List<TodayDose> {
    val today = now.toLocalDate()
    val result = mutableListOf<TodayDose>()
    val logged = HashSet<Pair<Long, LocalTime>>()
    for (log in logsToday) {
      if (log.date != today) continue
      logged += log.medicineId to log.scheduledTime
      result +=
        TodayDose(
          medicineId = log.medicineId,
          date = log.date,
          time = log.scheduledTime,
          name = log.medicineName,
          dose = log.dose,
          usageRule = log.usageRule,
          state = if (log.status == DoseStatus.TAKEN) TodayDoseState.TAKEN else TodayDoseState.PENDING,
        )
    }
    for (item in medicines) {
      val medicine = item.medicine
      val spec = ScheduleSpec(medicine.startDate, medicine.endDate, item.sortedTimes)
      if (!spec.isActiveOn(today)) continue
      for (time in spec.times.distinct()) {
        if ((medicine.id to time) in logged) continue
        val at = today.atTime(time)
        val state =
          when {
            at.isAfter(now) -> TodayDoseState.NOT_DUE
            at.isAfter(medicine.ledgerThrough) -> TodayDoseState.PENDING
            else -> null
          } ?: continue
        result += TodayDose(medicine.id, today, time, medicine.name, medicine.dose, medicine.usageRule, state)
      }
    }
    return result.sortedWith(compareBy<TodayDose> { it.time }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }.thenBy { it.medicineId })
  }
}
