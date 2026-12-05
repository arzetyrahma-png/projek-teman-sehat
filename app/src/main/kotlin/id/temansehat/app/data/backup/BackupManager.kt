package id.temansehat.app.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.prefs.AppPreferences
import id.temansehat.app.reminder.Notifications
import id.temansehat.app.reminder.ReminderEngine
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Membuat file salinan data dan memulihkan data dari file salinan, lewat pemilih file Android. */
class BackupManager(
  private val context: Context,
  private val db: AppDatabase,
  private val clock: AppClock,
  private val prefs: AppPreferences,
  private val reminderEngine: ReminderEngine,
  private val notifications: Notifications,
) {
  /** Hasil pemulihan. */
  enum class RestoreResult {
    RESTORED,
    INVALID_FILE,
  }

  /** Menulis semua data ke [uri]. Melempar [IOException] jika file tidak bisa ditulis. */
  suspend fun export(uri: Uri) {
    val text =
      db.withTransaction {
        BackupCodec.encode(
          patient = db.patientDao().get(),
          medicines = db.medicineDao().getAllWithTimes(),
          doseLogs = db.doseLogDao().getAll(),
          checkups = db.checkupDao().getAll(),
          complaints = db.complaintDao().getAll(),
          measurements = db.measurementDao().getAll(),
          exportedAt = clock.instant(),
        )
      }
    withContext(Dispatchers.IO) {
      val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Tidak bisa membuka $uri")
      stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }
    prefs.setLastBackupDate(clock.today())
  }

  /**
   * Mengganti semua data dengan isi file di [uri]. File diperiksa seluruhnya dulu;
   * jika tidak sah, data di ponsel tidak berubah.
   */
  suspend fun restore(uri: Uri): RestoreResult {
    val text =
      withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri) ?: return@withContext null
        stream.use { input ->
          val bytes = input.readNBytesCompat(MAX_FILE_BYTES + 1)
          if (bytes.size > MAX_FILE_BYTES) null else bytes.toString(Charsets.UTF_8)
        }
      } ?: return RestoreResult.INVALID_FILE
    val content = BackupCodec.decode(text) ?: return RestoreResult.INVALID_FILE

    db.withTransaction {
      // Hapus anak sebelum induk, lalu isi induk sebelum anak.
      db.doseLogDao().deleteAll()
      db.medicineDao().deleteAll()
      db.checkupDao().deleteAll()
      db.complaintDao().deleteAll()
      db.measurementDao().deleteAll()
      db.patientDao().deleteAll()

      db.patientDao().insert(content.patient)
      db.medicineDao().insertAll(content.medicines)
      db.medicineDao().insertTimes(content.times)
      db.doseLogDao().insertAll(content.doseLogs)
      db.checkupDao().insertAll(content.checkups)
      db.complaintDao().insertAll(content.complaints)
      db.measurementDao().insertAll(content.measurements)
    }
    // Notifikasi yang masih tampil menunjuk data lama, jadi semuanya dihapus.
    notifications.cancelAll()
    // Jadwal lama dari salinan tidak dikirimi notifikasi lagi; hanya jadwal sesudah sekarang.
    prefs.setLastNotifiedThrough(clock.now())
    reminderEngine.tick()
    return RestoreResult.RESTORED
  }

  private companion object {
    /** Batas ukuran file salinan: 20 MB, jauh di atas data bertahun-tahun. */
    const val MAX_FILE_BYTES = 20 * 1024 * 1024
  }
}

/** Membaca paling banyak [limit] byte. InputStream.readNBytes baru ada sejak Android 13. */
private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
  val out = java.io.ByteArrayOutputStream()
  val buffer = ByteArray(8 * 1024)
  while (out.size() < limit) {
    val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
    if (read < 0) break
    out.write(buffer, 0, read)
  }
  return out.toByteArray()
}
