package id.temansehat.app.data.backup

import kotlinx.serialization.Serializable

// Bentuk file salinan Teman Sehat (JSON). Tanggal dan jam ditulis sebagai teks ISO 8601
// supaya file tetap terbaca walaupun struktur database berubah.

@Serializable
data class BackupFile(
  val format: String,
  val version: Int,
  val exportedAt: String,
  val patient: PatientDto? = null,
  val medicines: List<MedicineDto> = emptyList(),
  val doseLogs: List<DoseLogDto> = emptyList(),
  val checkups: List<CheckupDto> = emptyList(),
  val complaints: List<ComplaintDto> = emptyList(),
  val measurements: List<MeasurementDto> = emptyList(),
) {
  companion object {
    /** Penanda bahwa file ini salinan Teman Sehat. */
    const val FORMAT = "teman-sehat-backup"

    /** Versi format file. Naikkan jika bentuk file berubah. */
    const val VERSION = 1
  }
}

@Serializable data class PatientDto(val name: String, val phone: String? = null, val patientType: String, val registeredAt: String)

@Serializable
data class MedicineDto(
  val id: Long,
  val name: String,
  val dose: String,
  val usageRule: String? = null,
  val startDate: String,
  val endDate: String? = null,
  val createdAt: String,
  val updatedAt: String,
  val ledgerThrough: String,
  val times: List<String>,
)

@Serializable
data class DoseLogDto(
  val medicineId: Long,
  val date: String,
  val scheduledTime: String,
  val medicineName: String,
  val dose: String,
  val usageRule: String? = null,
  val status: String,
  val confirmedAt: String? = null,
)

@Serializable
data class CheckupDto(val id: Long, val date: String, val clinic: String, val doctorName: String? = null, val note: String? = null, val createdAt: String)

@Serializable data class ComplaintDto(val id: Long, val date: String, val description: String, val createdAt: String)

@Serializable
data class MeasurementDto(
  val id: Long,
  val date: String,
  val type: String,
  val value1: Double,
  val value2: Double? = null,
  val unit: String,
  val note: String? = null,
  val createdAt: String,
)
