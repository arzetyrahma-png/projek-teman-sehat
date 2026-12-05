package id.temansehat.app.domain

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.db.MeasurementType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryTest {
  private val today = LocalDate.of(2026, 11, 12)

  private fun dose(day: LocalDate, hour: Int, name: String) =
    DoseLogEntity(0, 1, day, LocalTime.of(hour, 0), name, "1 tablet", null, DoseStatus.PENDING, null)

  private val doses = listOf(dose(today, 19, "Metformin"), dose(today, 7, "Amlodipin"), dose(today.minusDays(1), 7, "Amlodipin"))
  private val checkups =
    listOf(
      CheckupEntity(1, today.minusDays(7), "Poli Penyakit Dalam", "dr. Rina", null, Instant.EPOCH),
      CheckupEntity(2, today, "Poli Mata", null, null, Instant.EPOCH),
      CheckupEntity(3, today.plusDays(21), "Poli Penyakit Dalam", null, null, Instant.EPOCH),
    )
  private val complaints = listOf(ComplaintEntity(1, today, "Pusing", Instant.EPOCH))
  private val measurements = listOf(MeasurementEntity(1, today.minusDays(7), MeasurementType.WEIGHT, 62.0, null, "kg", null, Instant.EPOCH))

  @Test
  fun groupsByDateNewestFirstWithStableOrderInsideADay() {
    val days = History.build(doses, checkups, complaints, measurements, today, HistoryFilter.ALL)
    assertEquals(listOf(today, today.minusDays(1), today.minusDays(7)), days.map { it.date })
    val first = days.first().items
    assertEquals(3, first.size)
    assertEquals("Amlodipin", (first[0] as HistoryItem.Dose).log.medicineName)
    assertEquals("Metformin", (first[1] as HistoryItem.Dose).log.medicineName)
    assertEquals(HistoryItem.Complaint(complaints.single()), first[2])
    // Kontrol hari ini dan yang akan datang tidak masuk Riwayat.
    assertEquals(listOf(HistoryItem.Checkup(checkups[0]), HistoryItem.Measurement(measurements.single())), days.last().items)
  }

  @Test
  fun filters() {
    fun count(filter: HistoryFilter) = History.build(doses, checkups, complaints, measurements, today, filter).sumOf { it.items.size }
    assertEquals(3, count(HistoryFilter.MEDICINE))
    assertEquals(1, count(HistoryFilter.CHECKUP))
    assertEquals(2, count(HistoryFilter.NOTES))
    assertEquals(6, count(HistoryFilter.ALL))
  }
}
