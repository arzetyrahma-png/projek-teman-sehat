package id.temansehat.app.reminder

import android.net.Uri
import java.time.LocalDate
import java.time.LocalTime

data class DoseKey(val medicineId: Long, val date: LocalDate, val time: LocalTime) {
  fun toUri(): Uri = Uri.parse("$SCHEME://$HOST_DOSE/$medicineId/${date.toEpochDay()}/${time.toSecondOfDay()}")

  val notificationTag: String
    get() = "dose:$medicineId:${date.toEpochDay()}:${time.toSecondOfDay()}"

  companion object {
    const val SCHEME = "temansehat"
    const val HOST_DOSE = "dose"
    const val HOST_CHECKUP = "checkup"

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
