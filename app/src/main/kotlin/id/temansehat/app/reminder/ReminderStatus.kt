package id.temansehat.app.reminder

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

data class ReminderStatus(
  val notificationsEnabled: Boolean,
  val exactAlarmsAllowed: Boolean,
  val batteryUnrestricted: Boolean,
) {
  val showHomeWarning: Boolean
    get() = !notificationsEnabled || !exactAlarmsAllowed

  val allGood: Boolean
    get() = notificationsEnabled && exactAlarmsAllowed && batteryUnrestricted
}

class ReminderSettings(private val context: Context, private val notifications: Notifications, private val alarms: AlarmScheduler) {
  fun read(): ReminderStatus =
    ReminderStatus(
      notificationsEnabled = notifications.canPost(),
      exactAlarmsAllowed = alarms.canScheduleExact(),
      batteryUnrestricted = context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName),
    )

  fun notificationSettingsIntent(): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

  fun exactAlarmSettingsIntent(): Intent? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
    } else {
      null
    }

  fun batterySettingsIntent(): Intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)

  fun appDetailsIntent(): Intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
}

fun Context.startActivityOrFallback(intent: Intent?, fallback: Intent?): Boolean {
  for (candidate in listOfNotNull(intent, fallback)) {
    try {
      startActivity(candidate)
      return true
    } catch (_: ActivityNotFoundException) {
    }
  }
  return false
}
