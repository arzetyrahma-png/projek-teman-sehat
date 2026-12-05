package id.temansehat.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import id.temansehat.app.data.db.dao.CheckupDao
import id.temansehat.app.data.db.dao.ComplaintDao
import id.temansehat.app.data.db.dao.DoseLogDao
import id.temansehat.app.data.db.dao.MeasurementDao
import id.temansehat.app.data.db.dao.MedicineDao
import id.temansehat.app.data.db.dao.PatientDao

/**
 * Database Room Teman Sehat. Semua data disimpan di ponsel; tidak ada server.
 * Skema setiap versi disimpan di `app/schemas` untuk migrasi berikutnya.
 */
@Database(
  entities =
    [
      PatientEntity::class,
      MedicineEntity::class,
      MedicineTimeEntity::class,
      DoseLogEntity::class,
      CheckupEntity::class,
      ComplaintEntity::class,
      MeasurementEntity::class,
    ],
  version = 1,
  exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun patientDao(): PatientDao

  abstract fun medicineDao(): MedicineDao

  abstract fun doseLogDao(): DoseLogDao

  abstract fun checkupDao(): CheckupDao

  abstract fun complaintDao(): ComplaintDao

  abstract fun measurementDao(): MeasurementDao

  companion object {
    private const val NAME = "teman-sehat.db"

    /** Membuat database. Dipanggil satu kali oleh AppContainer. */
    fun create(context: Context): AppDatabase =
      Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME).build()
  }
}
