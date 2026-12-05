package id.temansehat.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import id.temansehat.app.ui.common.AppSnackbar
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.screen.backup.BackupRoute
import id.temansehat.app.ui.screen.checkup.CheckupFormRoute
import id.temansehat.app.ui.screen.checkup.CheckupListRoute
import id.temansehat.app.ui.screen.confirm.ConfirmDoseRoute
import id.temansehat.app.ui.screen.history.HistoryRoute
import id.temansehat.app.ui.screen.home.HomeRoute
import id.temansehat.app.ui.screen.hospital.HospitalRoute
import id.temansehat.app.ui.screen.medicine.MedicineFormRoute
import id.temansehat.app.ui.screen.medicine.MedicineListRoute
import id.temansehat.app.ui.screen.more.MoreRoute
import id.temansehat.app.ui.screen.notes.ComplaintFormRoute
import id.temansehat.app.ui.screen.notes.MeasurementFormRoute
import id.temansehat.app.ui.screen.notes.NotesRoute
import id.temansehat.app.ui.screen.onboarding.NotificationPermissionRoute
import id.temansehat.app.ui.screen.onboarding.WelcomeRoute
import id.temansehat.app.ui.screen.profile.ProfileFormRoute
import id.temansehat.app.ui.screen.reminders.RemindersRoute
import id.temansehat.app.reminder.DoseKey
import kotlinx.coroutines.flow.Flow

/** Tautan dari luar aplikasi, misalnya dari notifikasi. */
sealed interface DeepLink {
  data class Dose(val key: DoseKey) : DeepLink

  data object Checkups : DeepLink
}

/**
 * Navigasi seluruh aplikasi. [startOnboarding] diputuskan sebelum fungsi ini dipanggil:
 * true jika profil belum ada.
 *
 * Tumpukan layar: Beranda selalu di dasar. Tab lain berada di atas Beranda, sehingga tombol kembali
 * dari tab mana pun membawa ke Beranda dulu.
 */
@Composable
fun AppNavigation(startOnboarding: Boolean, deepLinks: Flow<DeepLink>) {
  val backStack = rememberNavBackStack(if (startOnboarding) Welcome else Home)
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val snackbar = remember { AppSnackbar(snackbarHostState, scope) }

  LaunchedEffect(deepLinks) {
    deepLinks.collect { link ->
      // Selama perkenalan belum selesai, tautan dari luar diabaikan.
      if (backStack.none { it is TopLevelRoute }) return@collect
      when (link) {
        is DeepLink.Dose -> backStack.push(ConfirmDose(link.key.medicineId, link.key.date.toEpochDay(), link.key.time.toSecondOfDay()))
        DeepLink.Checkups -> backStack.showTab(Tab.CHECKUP)
      }
    }
  }

  val top = backStack.lastOrNull()
  CompositionLocalProvider(LocalAppSnackbar provides snackbar) {
    Scaffold(
      contentWindowInsets = WindowInsets(0),
      snackbarHost = {
        // Tanpa bilah bawah, pesan harus naik di atas bilah navigasi sistem dan papan ketik.
        val hostModifier = if (top is TopLevelRoute) Modifier else Modifier.windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
        SnackbarHost(snackbarHostState, hostModifier)
      },
      bottomBar = { if (top is TopLevelRoute) BottomBar(selected = top, onSelect = { backStack.showTab(it) }) },
    ) { padding ->
      NavDisplay(
        backStack = backStack,
        modifier = Modifier.padding(padding),
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider =
          entryProvider {
            entry<Welcome> { WelcomeRoute(onStart = { backStack.push(CreateProfile) }) }
            entry<CreateProfile> { ProfileFormRoute(onboarding = true, onDone = { backStack.push(NotificationPermission) }) }
            entry<NotificationPermission> { NotificationPermissionRoute(onDone = { backStack.replaceAll(Home) }) }

            entry<Home> {
              HomeRoute(
                onAddMedicine = { backStack.push(MedicineForm()) },
                onAddCheckup = { backStack.push(CheckupForm()) },
                onOpenHistory = { backStack.push(HistoryPage) },
                onOpenReminders = { backStack.push(Reminders) },
              )
            }
            entry<Medicines> { MedicineListRoute(onAdd = { backStack.push(MedicineForm()) }, onEdit = { backStack.push(MedicineForm(it)) }) }
            entry<Checkups> { CheckupListRoute(onAdd = { backStack.push(CheckupForm()) }, onEdit = { backStack.push(CheckupForm(it)) }) }
            entry<Notes> {
              NotesRoute(
                onAddComplaint = { backStack.push(ComplaintForm()) },
                onEditComplaint = { backStack.push(ComplaintForm(it)) },
                onAddMeasurement = { backStack.push(MeasurementForm()) },
                onEditMeasurement = { backStack.push(MeasurementForm(it)) },
              )
            }
            entry<More> {
              MoreRoute(
                onOpenHistory = { backStack.push(HistoryPage) },
                onOpenHospital = { backStack.push(Hospital) },
                onOpenProfile = { backStack.push(ProfilePage) },
                onOpenReminders = { backStack.push(Reminders) },
                onOpenBackup = { backStack.push(Backup) },
              )
            }

            entry<MedicineForm> { MedicineFormRoute(medicineId = it.medicineId, onClose = { backStack.pop(it) }) }
            entry<ConfirmDose> { ConfirmDoseRoute(it.medicineId, it.epochDay, it.secondOfDay, onClose = { backStack.pop(it) }) }
            entry<CheckupForm> { CheckupFormRoute(checkupId = it.checkupId, onClose = { backStack.pop(it) }) }
            entry<ComplaintForm> { ComplaintFormRoute(complaintId = it.complaintId, onClose = { backStack.pop(it) }) }
            entry<MeasurementForm> { MeasurementFormRoute(measurementId = it.measurementId, onClose = { backStack.pop(it) }) }
            entry<HistoryPage> { HistoryRoute(onBack = { backStack.pop(it) }) }
            entry<Hospital> { HospitalRoute(onBack = { backStack.pop(it) }) }
            entry<ProfilePage> { ProfileFormRoute(onboarding = false, onDone = { backStack.pop(it) }) }
            entry<Reminders> { RemindersRoute(onBack = { backStack.pop(it) }) }
            entry<Backup> { BackupRoute(onBack = { backStack.pop(it) }) }
          },
      )
    }
  }
}

/**
 * Membuka layar baru di atas tumpukan. Diabaikan jika layar yang sama sudah di puncak,
 * misalnya karena tombol diketuk dua kali dengan cepat.
 */
private fun NavBackStack<NavKey>.push(key: NavKey) {
  if (lastOrNull() != key) add(key)
}

/** Membuka tab: Beranda menjadi satu-satunya layar, tab lain diletakkan di atas Beranda. */
private fun NavBackStack<NavKey>.showTab(tab: Tab) {
  if (tab.route == Home) replaceAll(Home) else replaceAll(Home, tab.route)
}

private fun NavBackStack<NavKey>.replaceAll(vararg keys: NavKey) {
  clear()
  addAll(keys)
}

/**
 * Menutup layar [key] jika masih di puncak tumpukan.
 * Mencegah layar lain ikut tertutup jika tombol ditekan dua kali dengan cepat.
 */
private fun NavBackStack<NavKey>.pop(key: NavKey) {
  if (lastOrNull() == key && size > 1) removeAt(lastIndex)
}
