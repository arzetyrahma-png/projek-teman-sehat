package id.temansehat.app.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface TopLevelRoute : NavKey

@Serializable data object Welcome : NavKey

@Serializable data object CreateProfile : NavKey

@Serializable data object NotificationPermission : NavKey

@Serializable data object Home : TopLevelRoute

@Serializable data object Medicines : TopLevelRoute

@Serializable data object Checkups : TopLevelRoute

@Serializable data object Notes : TopLevelRoute

@Serializable data object More : TopLevelRoute

@Serializable data class MedicineForm(val medicineId: Long? = null) : NavKey

@Serializable data class ConfirmDose(val medicineId: Long, val epochDay: Long, val secondOfDay: Int) : NavKey

@Serializable data class CheckupForm(val checkupId: Long? = null) : NavKey

@Serializable data class ComplaintForm(val complaintId: Long? = null) : NavKey

@Serializable data class MeasurementForm(val measurementId: Long? = null) : NavKey

@Serializable data object HistoryPage : NavKey

@Serializable data object Hospital : NavKey

@Serializable data object ProfilePage : NavKey

@Serializable data object Reminders : NavKey

@Serializable data object Backup : NavKey
