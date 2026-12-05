package id.temansehat.app.data.backup

import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import id.temansehat.app.data.db.PatientEntity
import id.temansehat.app.data.db.PatientType
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupCodecTest {
  private val now = Instant.parse("2026-11-12T02:41:00Z")
  private val day = LocalDate.of(2026, 11, 12)
  private val patient = PatientEntity(name = "Maria Tambunan", phone = null, patientType = PatientType.BPJS, registeredAt = now)
  private val medicine =
    MedicineWithTimes(
      MedicineEntity(3, "Metformin 500 mg", "1 tablet", "sesudah makan", day.minusDays(10), null, now, now, LocalDateTime.of(2026, 11, 12, 9, 41)),
      listOf(MedicineTimeEntity(1, 3, LocalTime.of(19, 0)), MedicineTimeEntity(2, 3, LocalTime.of(7, 0))),
    )
  private val log = DoseLogEntity(0, 3, day, LocalTime.of(7, 0), "Metformin 500 mg", "1 tablet", "sesudah makan", DoseStatus.TAKEN, now)

  private fun encode(medicines: List<MedicineWithTimes> = listOf(medicine), logs: List<DoseLogEntity> = listOf(log)) =
    BackupCodec.encode(
      patient = patient,
      medicines = medicines,
      doseLogs = logs,
      checkups = listOf(CheckupEntity(1, day.plusDays(21), "Poli Penyakit Dalam", null, "Bawa hasil laboratorium.", now)),
      complaints = listOf(ComplaintEntity(1, day, "Pusing sejak pagi, terutama saat berdiri.", now)),
      measurements = listOf(MeasurementEntity(1, day, MeasurementType.BLOOD_PRESSURE, 130.0, 85.0, "mmHg", null, now)),
      exportedAt = now,
    )

  @Test
  fun roundTripKeepsEverything() {
    val content = BackupCodec.decode(encode())
    assertNotNull(content)
    content!!
    assertEquals(patient, content.patient)
    assertEquals(listOf(medicine.medicine), content.medicines)
    assertEquals(setOf(LocalTime.of(7, 0), LocalTime.of(19, 0)), content.times.map { it.time }.toSet())
    assertEquals(listOf(log), content.doseLogs)
    assertEquals(1, content.checkups.size)
    assertEquals("Pusing sejak pagi, terutama saat berdiri.", content.complaints.single().description)
    assertEquals(85.0, content.measurements.single().value2)
  }

  @Test
  fun rejectsOtherFiles() {
    assertNull(BackupCodec.decode("bukan json"))
    assertNull(BackupCodec.decode("{}"))
    assertNull(BackupCodec.decode(encode().replace("teman-sehat-backup", "lain")))
    assertNull(BackupCodec.decode(encode().replace("\"version\":1", "\"version\":2")))
  }

  @Test
  fun rejectsBrokenReferencesAndValues() {
    // Riwayat dosis untuk obat yang tidak ada di file.
    assertNull(BackupCodec.decode(encode(logs = listOf(log.copy(medicineId = 99)))))
    // Tanggal rusak.
    assertNull(BackupCodec.decode(encode().replace("2026-11-02", "2026-13-02")))
    // Status yang tidak dikenal.
    assertNull(BackupCodec.decode(encode().replace("\"TAKEN\"", "\"MAYBE\"")))
    // Obat tanpa waktu minum.
    assertNull(BackupCodec.decode(encode(medicines = listOf(medicine.copy(times = emptyList())), logs = emptyList())))
  }

  @Test
  fun ignoresUnknownKeysFromNewerApps() {
    val withExtra = encode().replaceFirst("{", "{\"extra\":true,")
    assertNotNull(BackupCodec.decode(withExtra))
  }
}
