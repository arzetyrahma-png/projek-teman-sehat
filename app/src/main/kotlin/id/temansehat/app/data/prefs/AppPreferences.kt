package id.temansehat.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by
  preferencesDataStore(
    name = "settings",
    // File pengaturan yang rusak diganti dengan pengaturan kosong, supaya aplikasi tetap bisa dibuka.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
  )

/** Pengaturan kecil yang bukan data kesehatan, disimpan dengan DataStore. */
class AppPreferences(context: Context) {
  private val store = context.applicationContext.dataStore

  /** Tanggal salinan data terakhir dibuat, untuk layar Cadangkan data. */
  val lastBackupDate: Flow<LocalDate?> = store.data.map { prefs -> prefs[LAST_BACKUP_DAY]?.let(LocalDate::ofEpochDay) }

  suspend fun setLastBackupDate(date: LocalDate) {
    store.edit { it[LAST_BACKUP_DAY] = date.toEpochDay() }
  }

  /**
   * Batas waktu setempat notifikasi terakhir. Jadwal sampai waktu ini sudah diberi notifikasi,
   * jadi tidak dikirim dua kali.
   */
  suspend fun lastNotifiedThrough(): LocalDateTime? =
    store.data.first()[LAST_NOTIFIED_THROUGH]?.let { LocalDateTime.ofEpochSecond(it, 0, ZoneOffset.UTC) }

  suspend fun setLastNotifiedThrough(value: LocalDateTime) {
    store.edit { it[LAST_NOTIFIED_THROUGH] = value.toEpochSecond(ZoneOffset.UTC) }
  }

  private companion object {
    val LAST_BACKUP_DAY = longPreferencesKey("last_backup_epoch_day")
    val LAST_NOTIFIED_THROUGH = longPreferencesKey("last_notified_through")
  }
}
