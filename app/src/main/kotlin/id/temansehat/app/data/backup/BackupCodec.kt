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
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.serialization.json.Json

/** Semua isi database dalam bentuk entitas, siap disimpan atau dipulihkan. */
data class BackupContent(
  val patient: PatientEntity,
  val medicines: List<MedicineEntity>,
  val times: List<MedicineTimeEntity>,
  val doseLogs: List<DoseLogEntity>,
  val checkups: List<CheckupEntity>,
  val complaints: List<ComplaintEntity>,
  val measurements: List<MeasurementEntity>,
)

/** Mengubah isi database ke teks JSON dan sebaliknya. Tidak menyentuh database atau file. */
object BackupCodec {
  private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = false
    encodeDefaults = true
  }

  fun encode(
    patient: PatientEntity?,
    medicines: List<MedicineWithTimes>,
    doseLogs: List<DoseLogEntity>,
    checkups: List<CheckupEntity>,
    complaints: List<ComplaintEntity>,
    measurements: List<MeasurementEntity>,
    exportedAt: Instant,
  ): String {
    val file =
      BackupFile(
        format = BackupFile.FORMAT,
        version = BackupFile.VERSION,
        exportedAt = exportedAt.toString(),
        patient = patient?.let { PatientDto(it.name, it.phone, it.patientType.name, it.registeredAt.toString()) },
        medicines =
          medicines.map { item ->
            val m = item.medicine
            MedicineDto(
              id = m.id,
              name = m.name,
              dose = m.dose,
              usageRule = m.usageRule,
              startDate = m.startDate.toString(),
              endDate = m.endDate?.toString(),
              createdAt = m.createdAt.toString(),
              updatedAt = m.updatedAt.toString(),
              ledgerThrough = m.ledgerThrough.toString(),
              times = item.sortedTimes.map { it.toString() },
            )
          },
        doseLogs =
          doseLogs.map {
            DoseLogDto(it.medicineId, it.date.toString(), it.scheduledTime.toString(), it.medicineName, it.dose, it.usageRule, it.status.name, it.confirmedAt?.toString())
          },
        checkups = checkups.map { CheckupDto(it.id, it.date.toString(), it.clinic, it.doctorName, it.note, it.createdAt.toString()) },
        complaints = complaints.map { ComplaintDto(it.id, it.date.toString(), it.description, it.createdAt.toString()) },
        measurements =
          measurements.map { MeasurementDto(it.id, it.date.toString(), it.type.name, it.value1, it.value2, it.unit, it.note, it.createdAt.toString()) },
      )
    return json.encodeToString(BackupFile.serializer(), file)
  }

  /**
   * Membaca dan memeriksa seluruh isi file. Hasil null jika file bukan salinan Teman Sehat
   * atau isinya rusak (format, tanggal, atau rujukan antardata tidak sah).
   * Tidak ada data yang ditulis sebelum seluruh file lolos pemeriksaan.
   */
  fun decode(text: String): BackupContent? =
    try {
      val file = json.decodeFromString(BackupFile.serializer(), text)
      if (file.format != BackupFile.FORMAT || file.version !in 1..BackupFile.VERSION) null else toContent(file)
    } catch (e: IllegalArgumentException) {
      // JSON rusak (SerializationException) atau nilai enum yang tidak dikenal.
      null
    } catch (e: DateTimeException) {
      // Tanggal atau jam yang tidak sah.
      null
    }

  private fun toContent(file: BackupFile): BackupContent? {
    val p = file.patient ?: return null
    if (p.name.isBlank()) return null
    val patient = PatientEntity(name = p.name, phone = p.phone, patientType = PatientType.valueOf(p.patientType), registeredAt = Instant.parse(p.registeredAt))

    val medicineIds = file.medicines.map { it.id }
    if (medicineIds.toSet().size != medicineIds.size || medicineIds.any { it <= 0 }) return null
    val medicines = mutableListOf<MedicineEntity>()
    val times = mutableListOf<MedicineTimeEntity>()
    for (m in file.medicines) {
      if (m.name.isBlank() || m.dose.isBlank() || m.times.isEmpty()) return null
      val start = LocalDate.parse(m.startDate)
      val end = m.endDate?.let(LocalDate::parse)
      if (end != null && end.isBefore(start)) return null
      medicines +=
        MedicineEntity(
          id = m.id,
          name = m.name,
          dose = m.dose,
          usageRule = m.usageRule,
          startDate = start,
          endDate = end,
          createdAt = Instant.parse(m.createdAt),
          updatedAt = Instant.parse(m.updatedAt),
          ledgerThrough = LocalDateTime.parse(m.ledgerThrough),
        )
      val parsedTimes = m.times.map(LocalTime::parse).distinct()
      times += parsedTimes.map { MedicineTimeEntity(medicineId = m.id, time = it) }
    }

    val known = medicineIds.toSet()
    val logs =
      file.doseLogs.map {
        if (it.medicineId !in known) return null
        DoseLogEntity(
          medicineId = it.medicineId,
          date = LocalDate.parse(it.date),
          scheduledTime = LocalTime.parse(it.scheduledTime),
          medicineName = it.medicineName,
          dose = it.dose,
          usageRule = it.usageRule,
          status = DoseStatus.valueOf(it.status),
          confirmedAt = it.confirmedAt?.let(Instant::parse),
        )
      }
    if (logs.map { Triple(it.medicineId, it.date, it.scheduledTime) }.toSet().size != logs.size) return null

    val checkups = file.checkups.map { CheckupEntity(it.id, LocalDate.parse(it.date), it.clinic, it.doctorName, it.note, Instant.parse(it.createdAt)) }
    val complaints = file.complaints.map { ComplaintEntity(it.id, LocalDate.parse(it.date), it.description, Instant.parse(it.createdAt)) }
    val measurements =
      file.measurements.map {
        val type = MeasurementType.valueOf(it.type)
        MeasurementEntity(it.id, LocalDate.parse(it.date), type, it.value1, it.value2, type.unit, it.note, Instant.parse(it.createdAt))
      }
    if (listOf(checkups.map { it.id }, complaints.map { it.id }, measurements.map { it.id }).any { ids -> ids.toSet().size != ids.size || ids.any { it <= 0 } }) {
      return null
    }
    return BackupContent(patient, medicines, times, logs, checkups, complaints, measurements)
  }
}
