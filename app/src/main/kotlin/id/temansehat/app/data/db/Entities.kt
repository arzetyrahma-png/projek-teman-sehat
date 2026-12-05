package id.temansehat.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Tabel database Teman Sehat. Rancangan awal ada di proposal bagian 5.2 (Tabel 1 sampai 6).
// Informasi rumah sakit (Tabel 7) tidak disimpan di database karena isinya tetap.

/** Jenis pasien di profil. */
enum class PatientType {
  BPJS,
  UMUM,
}

/**
 * Profil pasien (Tabel 1). Aplikasi hanya punya satu pengguna, jadi selalu ada paling banyak satu baris
 * dengan [id] = [PatientEntity.SINGLE_ID]. Kolom email dari proposal tidak dipakai karena tidak ada login.
 */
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

/**
 * Obat yang diminum pasien (Tabel 2). Waktu minum disimpan di tabel terpisah [MedicineTimeEntity]
 * karena satu obat bisa diminum beberapa kali sehari.
 *
 * [ledgerThrough] adalah batas waktu setempat yang sudah dicatat di buku dosis ([DoseLogEntity]).
 * Semua jadwal sampai waktu itu sudah punya baris di buku dosis.
 */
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

/** Satu waktu minum untuk satu obat, misalnya 07.00. Satu obat tidak boleh punya waktu yang sama dua kali. */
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

/** Status satu jadwal minum obat. */
enum class DoseStatus {
  /** Waktunya sudah tiba, tetapi pasien belum menandai sudah diminum. Tampil sebagai "Belum dikonfirmasi". */
  PENDING,

  /** Pasien sudah menandai obat diminum. Tampil sebagai "Sudah diminum". */
  TAKEN,
}

/**
 * Buku dosis (Tabel 4, Riwayat_Minum_Obat). Setiap jadwal yang waktunya sudah tiba punya satu baris.
 *
 * Nama, dosis, dan aturan pakai disalin saat baris dibuat, supaya riwayat tidak berubah
 * jika obatnya diubah kemudian. Baris ikut terhapus jika obatnya dihapus.
 */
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

/** Jadwal kontrol ke rumah sakit (Tabel 3). Kontrol hanya punya tanggal, tanpa jam. */
@Entity(tableName = "checkup", indices = [Index(value = ["date"])])
data class CheckupEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: LocalDate,
  val clinic: String,
  val doctorName: String?,
  val note: String?,
  val createdAt: Instant,
)

/** Catatan keluhan (Tabel 5). */
@Entity(tableName = "complaint", indices = [Index(value = ["date"])])
data class ComplaintEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: LocalDate,
  val description: String,
  val createdAt: Instant,
)

/** Jenis pengukuran kesehatan. Satuannya tetap untuk setiap jenis. */
enum class MeasurementType(val unit: String) {
  BLOOD_PRESSURE("mmHg"),
  BLOOD_SUGAR("mg/dL"),
  WEIGHT("kg"),
}

/**
 * Catatan kesehatan (Tabel 6). Tekanan darah memakai dua angka: [value1] sistolik dan [value2] diastolik.
 * Jenis lain hanya memakai [value1].
 */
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
