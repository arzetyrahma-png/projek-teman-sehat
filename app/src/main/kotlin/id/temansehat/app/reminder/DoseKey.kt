package id.temansehat.app.reminder

import android.net.Uri
import java.time.LocalDate
import java.time.LocalTime

/**
 * Penanda satu jadwal minum obat: obat, tanggal, dan jam.
 * Dipakai di notifikasi dan tautan ke layar Konfirmasi minum obat.
 */
data class DoseKey(val medicineId: Long, val date: LocalDate, val time: LocalTime) {
  /** Alamat unik, misalnya `temansehat://dose/3/20770/25200`. Membuat PendingIntent setiap jadwal berbeda. */
  fun toUri(): Uri = Uri.parse("$SCHEME://$HOST_DOSE/$medicineId/${date.toEpochDay()}/${time.toSecondOfDay()}")

  /** Tag notifikasi untuk jadwal ini, supaya notifikasi bisa dibatalkan setelah dikonfirmasi. */
  val notificationTag: String
    get() = "dose:$medicineId:${date.toEpochDay()}:${time.toSecondOfDay()}"

  companion object {
    const val SCHEME = "temansehat"
    const val HOST_DOSE = "dose"
    const val HOST_CHECKUP = "checkup"

    /** Membaca [DoseKey] dari alamat buatan [toUri]. Hasil null jika alamatnya bukan untuk jadwal obat. */
    fun fromUri(uri: Uri?): DoseKey? {
      if (uri == null || uri.scheme != SCHEME || uri.host != HOST_DOSE) return null
      val parts = uri.pathSegments
      if (parts.size != 3) return null
      val medicineId = parts[0].toLongOrNull() ?: return null
      val epochDay = parts[1].toLongOrNull() ?: return null
      val second = parts[2].toIntOrNull()?.takeIf { it in 0 until 86_400 } ?: return null
      return DoseKey(medicineId, LocalDate.ofEpochDay(epochDay), LocalTime.ofSecondOfDay(second.toLong()))
    }

    fun checkupUri(checkupId: Long): Uri = Uri.parse("$SCHEME://$HOST_CHECKUP/$checkupId")
  }
}
