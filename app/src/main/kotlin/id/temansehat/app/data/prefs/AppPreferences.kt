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
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
  )

class AppPreferences(context: Context) {
  private val store = context.applicationContext.dataStore

  val lastBackupDate: Flow<LocalDate?> = store.data.map { prefs -> prefs[LAST_BACKUP_DAY]?.let(LocalDate::ofEpochDay) }

  suspend fun setLastBackupDate(date: LocalDate) {
    store.edit { it[LAST_BACKUP_DAY] = date.toEpochDay() }
  }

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
