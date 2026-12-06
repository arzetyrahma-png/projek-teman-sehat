package id.temansehat.app.domain

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.MeasurementEntity
import java.time.LocalDate

enum class HistoryFilter {
  ALL,
  MEDICINE,
  CHECKUP,
  NOTES,
}

sealed interface HistoryItem {
  val date: LocalDate

  data class Dose(val log: DoseLogEntity) : HistoryItem {
    override val date: LocalDate
      get() = log.date
  }

  data class Checkup(val checkup: CheckupEntity) : HistoryItem {
    override val date: LocalDate
      get() = checkup.date
  }

  data class Complaint(val complaint: ComplaintEntity) : HistoryItem {
    override val date: LocalDate
      get() = complaint.date
  }

  data class Measurement(val measurement: MeasurementEntity) : HistoryItem {
    override val date: LocalDate
      get() = measurement.date
  }
}

data class HistoryDay(val date: LocalDate, val items: List<HistoryItem>)

object History {
  fun build(
    doses: List<DoseLogEntity>,
    checkups: List<CheckupEntity>,
    complaints: List<ComplaintEntity>,
    measurements: List<MeasurementEntity>,
    today: LocalDate,
    filter: HistoryFilter,
  ): List<HistoryDay> {
    val items = buildList {
      if (filter == HistoryFilter.ALL || filter == HistoryFilter.MEDICINE) {
        doses.sortedWith(compareBy<DoseLogEntity> { it.scheduledTime }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.medicineName })
          .forEach { add(HistoryItem.Dose(it)) }
      }
      if (filter == HistoryFilter.ALL || filter == HistoryFilter.CHECKUP) {
        checkups.filter { it.date.isBefore(today) }.forEach { add(HistoryItem.Checkup(it)) }
      }
      if (filter == HistoryFilter.ALL || filter == HistoryFilter.NOTES) {
        complaints.sortedBy { it.createdAt }.forEach { add(HistoryItem.Complaint(it)) }
        measurements.sortedBy { it.createdAt }.forEach { add(HistoryItem.Measurement(it)) }
      }
    }
    return items.groupBy { it.date }.toSortedMap(compareByDescending { it }).map { (date, list) -> HistoryDay(date, list) }
  }
}
