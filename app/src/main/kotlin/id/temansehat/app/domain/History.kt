package id.temansehat.app.domain

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.MeasurementEntity
import java.time.LocalDate

/** Pilihan saring di halaman Riwayat. */
enum class HistoryFilter {
  ALL,
  MEDICINE,
  CHECKUP,
  NOTES,
}

/** Satu baris di halaman Riwayat. */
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

/** Kumpulan baris Riwayat untuk satu tanggal. */
data class HistoryDay(val date: LocalDate, val items: List<HistoryItem>)

object History {
  /**
   * Menyusun Riwayat: dikelompokkan per tanggal, tanggal terbaru di atas.
   * Dalam satu tanggal: obat menurut jam, lalu kontrol, keluhan, dan catatan kesehatan.
   * Kontrol hanya yang tanggalnya sudah lewat (sebelum [today]).
   */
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
    // groupBy menjaga urutan di dalam setiap tanggal.
    return items.groupBy { it.date }.toSortedMap(compareByDescending { it }).map { (date, list) -> HistoryDay(date, list) }
  }
}
