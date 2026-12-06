package id.temansehat.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class PatientType {
  BPJS,
  UMUM,
}

@Entity(tableName = "patient")
data class PatientEntity(
  @PrimaryKey val id: Long = SINGLE_ID,
  val name: String,
  val phone: String?,
  val patientType: PatientType,
  val registeredAt: Instant,
) {
  companion object {
    const val SINGLE_ID = 1L
  }
}

@Entity(tableName = "medicine")
data class MedicineEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val dose: String,
  val usageRule: String?,
  val startDate: LocalDate,
  val endDate: LocalDate?,
  val createdAt: Instant,
  val updatedAt: Instant,
  val ledgerThrough: LocalDateTime,
)

@Entity(
  tableName = "medicine_time",
  foreignKeys =
    [
      ForeignKey(
        entity = MedicineEntity::class,
        parentColumns = ["id"],
        childColumns = ["medicineId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["medicineId", "time"], unique = true)],
)
data class MedicineTimeEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val medicineId: Long,
  val time: LocalTime,
)

enum class DoseStatus {
    PENDING,

  TAKEN,
}

@Entity(
  tableName = "dose_log",
  foreignKeys =
    [
      ForeignKey(
        entity = MedicineEntity::class,
        parentColumns = ["id"],
        childColumns = ["medicineId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["medicineId", "date", "scheduledTime"], unique = true), Index(value = ["date"])],
)
data class DoseLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val medicineId: Long,
  val date: LocalDate,
  val scheduledTime: LocalTime,
  val medicineName: String,
  val dose: String,
  val usageRule: String?,
  val status: DoseStatus,
  val confirmedAt: Instant?,
)

@Entity(tableName = "checkup", indices = [Index(value = ["date"])])
data class CheckupEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: LocalDate,
  val clinic: String,
  val doctorName: String?,
  val note: String?,
  val createdAt: Instant,
)

@Entity(tableName = "complaint", indices = [Index(value = ["date"])])
data class ComplaintEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: LocalDate,
  val description: String,
  val createdAt: Instant,
)

enum class MeasurementType(val unit: String) {
  BLOOD_PRESSURE("mmHg"),
  BLOOD_SUGAR("mg/dL"),
  WEIGHT("kg"),
}

@Entity(tableName = "measurement", indices = [Index(value = ["date"])])
data class MeasurementEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: LocalDate,
  val type: MeasurementType,
  val value1: Double,
  val value2: Double?,
  val unit: String,
  val note: String?,
  val createdAt: Instant,
)
