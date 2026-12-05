package id.temansehat.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.temansehat.app.MainActivity
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.DoseLogEntity

/** Membuat dan menampilkan notifikasi pengingat obat dan kontrol. */
class Notifications(private val context: Context) {
  private val manager = NotificationManagerCompat.from(context)

  /** Membuat kanal notifikasi. Aman dipanggil berkali-kali. */
  fun createChannels() {
    val medicine =
      NotificationChannel(CHANNEL_MEDICINE, context.getString(R.string.channel_medicine_name), NotificationManager.IMPORTANCE_HIGH).apply {
        description = context.getString(R.string.channel_medicine_description)
      }
    val checkup =
      NotificationChannel(CHANNEL_CHECKUP, context.getString(R.string.channel_checkup_name), NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = context.getString(R.string.channel_checkup_description)
      }
    context.getSystemService(NotificationManager::class.java).createNotificationChannels(listOf(medicine, checkup))
  }

  /** Apakah notifikasi pengingat obat bisa tampil: izin diberikan dan kanal obat tidak dimatikan. */
  fun canPost(): Boolean {
    if (!hasPermission() || !manager.areNotificationsEnabled()) return false
    val channel = manager.getNotificationChannel(CHANNEL_MEDICINE)
    return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
  }

  private fun hasPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

  /** Notifikasi "Waktunya minum obat" dengan tombol "Tandai sudah diminum". */
  fun showDose(log: DoseLogEntity) {
    if (!hasPermission()) return
    val key = DoseKey(log.medicineId, log.date, log.scheduledTime)
    val detail = listOfNotNull(log.medicineName, log.dose, log.usageRule).joinToString(", ")
    val open =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).setAction(ACTION_OPEN_DOSE).setData(key.toUri()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val markTaken =
      PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, DoseActionReceiver::class.java).setAction(DoseActionReceiver.ACTION_MARK_TAKEN).setData(key.toUri()),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val notification =
      NotificationCompat.Builder(context, CHANNEL_MEDICINE)
        .setSmallIcon(R.drawable.ic_stat_teman_sehat)
        .setContentTitle(context.getString(R.string.notif_dose_title))
        .setContentText(context.getString(R.string.notif_dose_body, detail))
        .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.notif_dose_body, detail)))
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(open)
        .setAutoCancel(true)
        .addAction(0, context.getString(R.string.dose_confirm), markTaken)
        .build()
    try {
      manager.notify(key.notificationTag, NOTIFICATION_ID, notification)
    } catch (_: SecurityException) {
      // Izin dicabut tepat saat notifikasi dikirim. Pengingat berikutnya tetap dijadwalkan.
    }
  }

  /** Notifikasi "Besok jadwal kontrol". */
  fun showCheckup(checkup: CheckupEntity) {
    if (!hasPermission()) return
    val open =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java)
          .setAction(ACTION_OPEN_CHECKUP)
          .setData(DoseKey.checkupUri(checkup.id))
          .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val body = context.getString(R.string.notif_checkup_body, checkup.clinic, IdFormat.dayDate(checkup.date))
    val notification =
      NotificationCompat.Builder(context, CHANNEL_CHECKUP)
        .setSmallIcon(R.drawable.ic_stat_teman_sehat)
        .setContentTitle(context.getString(R.string.notif_checkup_title))
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setContentIntent(open)
        .setAutoCancel(true)
        .build()
    try {
      manager.notify("checkup:${checkup.id}", NOTIFICATION_ID, notification)
    } catch (_: SecurityException) {
      // Lihat showDose.
    }
  }

  /** Menghapus semua notifikasi aplikasi, misalnya setelah data dipulihkan dari salinan. */
  fun cancelAll() = manager.cancelAll()

  /** Menghapus notifikasi satu jadwal obat, misalnya setelah ditandai sudah diminum. */
  fun cancelDose(key: DoseKey) = manager.cancel(key.notificationTag, NOTIFICATION_ID)

  companion object {
    const val CHANNEL_MEDICINE = "medicine"
    const val CHANNEL_CHECKUP = "checkup"
    const val ACTION_OPEN_DOSE = "id.temansehat.app.action.OPEN_DOSE"
    const val ACTION_OPEN_CHECKUP = "id.temansehat.app.action.OPEN_CHECKUP"
    private const val NOTIFICATION_ID = 1
  }
}
