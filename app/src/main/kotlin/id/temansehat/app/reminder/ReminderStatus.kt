package id.temansehat.app.reminder

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

/** Keadaan pengaturan ponsel yang memengaruhi pengingat. */
data class ReminderStatus(
  val notificationsEnabled: Boolean,
  val exactAlarmsAllowed: Boolean,
  val batteryUnrestricted: Boolean,
) {
  /** Peringatan di Beranda muncul jika notifikasi mati atau alarm tepat waktu tidak diizinkan. */
  val showHomeWarning: Boolean
    get() = !notificationsEnabled || !exactAlarmsAllowed

  /** Semua pengaturan sudah mendukung pengingat. */
  val allGood: Boolean
    get() = notificationsEnabled && exactAlarmsAllowed && batteryUnrestricted
}

/** Membaca pengaturan ponsel dan membuka halaman pengaturan yang sesuai. */
class ReminderSettings(private val context: Context, private val notifications: Notifications, private val alarms: AlarmScheduler) {
  fun read(): ReminderStatus =
    ReminderStatus(
      notificationsEnabled = notifications.canPost(),
      exactAlarmsAllowed = alarms.canScheduleExact(),
      batteryUnrestricted = context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName),
    )

  /** Halaman pengaturan notifikasi aplikasi ini. */
  fun notificationSettingsIntent(): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

  /** Halaman izin "Alarm & pengingat" (Android 12 ke atas). Sebelum Android 12 izinnya selalu ada. */
  fun exactAlarmSettingsIntent(): Intent? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
    } else {
      null
    }

  /**
   * Daftar pengoptimalan baterai. Tidak memakai permintaan langsung (REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
   * karena izin itu dibatasi Google Play.
   */
  fun batterySettingsIntent(): Intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)

  /** Halaman detail aplikasi, cadangan jika halaman khusus tidak ada di ponsel ini. */
  fun appDetailsIntent(): Intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
}

/** Membuka [intent]; jika ponsel tidak punya halaman itu, membuka [fallback]. Hasil false jika keduanya gagal. */
fun Context.startActivityOrFallback(intent: Intent?, fallback: Intent?): Boolean {
  for (candidate in listOfNotNull(intent, fallback)) {
    try {
      startActivity(candidate)
      return true
    } catch (_: ActivityNotFoundException) {
      // Coba pilihan berikutnya.
    }
  }
  return false
}
