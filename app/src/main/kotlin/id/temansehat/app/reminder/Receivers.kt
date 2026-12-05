package id.temansehat.app.reminder

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.temansehat.app.TemanSehatApp
import kotlinx.coroutines.launch

/**
 * Menjalankan [block] di latar belakang tanpa menahan penerima siaran.
 * Sistem memberi waktu sekitar 10 detik sebelum `finish()` harus dipanggil.
 */
private fun BroadcastReceiver.runAsync(context: Context, block: suspend (TemanSehatApp) -> Unit) {
  val app = context.applicationContext as TemanSehatApp
  val pending = goAsync()
  app.container.appScope.launch {
    try {
      block(app)
    } finally {
      pending.finish()
    }
  }
}

/** Dibangunkan oleh alarm pada jadwal berikutnya. */
class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != ACTION_TICK) return
    runAsync(context) { it.container.reminderEngine.tick() }
  }

  companion object {
    const val ACTION_TICK = "id.temansehat.app.action.REMINDER_TICK"
  }
}

/** Tombol "Tandai sudah diminum" di notifikasi. */
class DoseActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != ACTION_MARK_TAKEN) return
    val key = DoseKey.fromUri(intent.data) ?: return
    runAsync(context) { app ->
      app.container.doseRepository.markTaken(key.medicineId, key.date, key.time)
      app.container.reminderEngine.onDoseTaken(key)
    }
  }

  companion object {
    const val ACTION_MARK_TAKEN = "id.temansehat.app.action.MARK_TAKEN"
  }
}

/**
 * Siaran sistem yang membuat alarm hilang atau salah waktu: ponsel dinyalakan ulang, aplikasi diperbarui,
 * jam atau zona waktu diubah, atau izin alarm tepat waktu berubah. Semua cukup menjalankan mesin pengingat lagi.
 */
class SystemEventsReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action !in HANDLED_ACTIONS) return
    runAsync(context) { it.container.reminderEngine.tick() }
  }

  private companion object {
    val HANDLED_ACTIONS =
      setOf(
        Intent.ACTION_BOOT_COMPLETED,
        Intent.ACTION_MY_PACKAGE_REPLACED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED,
        AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
      )
  }
}
