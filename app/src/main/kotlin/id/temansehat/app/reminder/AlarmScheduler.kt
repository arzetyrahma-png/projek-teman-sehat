package id.temansehat.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.AlarmManagerCompat
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Satu-satunya alarm aplikasi: membangunkan mesin pengingat pada jadwal berikutnya.
 * Memakai alarm tepat waktu jika diizinkan; jika tidak, alarm biasa yang bisa sedikit terlambat.
 */
class AlarmScheduler(private val context: Context) {
  private val alarmManager = context.getSystemService(AlarmManager::class.java)

  /** Apakah alarm tepat waktu diizinkan. Selalu true sebelum Android 12. */
  fun canScheduleExact(): Boolean = AlarmManagerCompat.canScheduleExactAlarms(alarmManager)

  /** Menjadwalkan alarm pada [at] (jam setempat). Alarm lama diganti. */
  fun schedule(at: LocalDateTime, zone: ZoneId) {
    val triggerAtMillis = at.atZone(zone).toInstant().toEpochMilli()
    val pending = pendingIntent()
    if (AlarmManagerCompat.canScheduleExactAlarms(alarmManager)) {
      try {
        AlarmManagerCompat.setExactAndAllowWhileIdle(alarmManager, AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        return
      } catch (_: SecurityException) {
        // Izin dicabut di antara pemeriksaan dan pemanggilan. Pakai alarm biasa di bawah.
      }
    }
    AlarmManagerCompat.setAndAllowWhileIdle(alarmManager, AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
  }

  /** Membatalkan alarm, misalnya jika tidak ada jadwal lagi. */
  fun cancel() = alarmManager.cancel(pendingIntent())

  private fun pendingIntent(): PendingIntent =
    PendingIntent.getBroadcast(
      context,
      REQUEST_CODE,
      Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_TICK),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

  private companion object {
    const val REQUEST_CODE = 100
  }
}
