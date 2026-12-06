package id.temansehat.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.AlarmManagerCompat
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {
  private val alarmManager = context.getSystemService(AlarmManager::class.java)

  fun canScheduleExact(): Boolean = AlarmManagerCompat.canScheduleExactAlarms(alarmManager)

  fun schedule(at: LocalDateTime, zone: ZoneId) {
    val triggerAtMillis = at.atZone(zone).toInstant().toEpochMilli()
    val pending = pendingIntent()
    if (AlarmManagerCompat.canScheduleExactAlarms(alarmManager)) {
      try {
        AlarmManagerCompat.setExactAndAllowWhileIdle(alarmManager, AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        return
      } catch (_: SecurityException) {
      }
    }
    AlarmManagerCompat.setAndAllowWhileIdle(alarmManager, AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
  }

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
