package id.temansehat.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.data.repo.ProfileRepository
import id.temansehat.app.reminder.DoseKey
import id.temansehat.app.reminder.Notifications
import id.temansehat.app.ui.common.appViewModelFactory
import id.temansehat.app.ui.navigation.AppNavigation
import id.temansehat.app.ui.navigation.DeepLink
import id.temansehat.app.ui.theme.TemanSehatTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Satu-satunya activity. Menerima ketukan notifikasi dan menjalankan mesin pengingat setiap kali dibuka. */
class MainActivity : ComponentActivity() {
  private val deepLinks = Channel<DeepLink>(Channel.BUFFERED)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    // Intent awal hanya diproses sekali; setelah layar diputar, tumpukan layar sudah tersimpan.
    if (savedInstanceState == null) handleIntent(intent)
    addOnNewIntentListener { handleIntent(it) }

    setContent {
      TemanSehatTheme {
        val startViewModel: StartViewModel = viewModel(factory = StartViewModel.Factory)
        val hasProfile by startViewModel.hasProfile.collectAsStateWithLifecycle()
        when (val ready = hasProfile) {
          null -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
          else -> AppNavigation(startOnboarding = !ready, deepLinks = deepLinks.receiveAsFlow())
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    // Mengisi buku dosis dan memasang ulang alarm, misalnya setelah izin diubah di pengaturan.
    val container = (application as TemanSehatApp).container
    container.appScope.launch { container.reminderEngine.tick() }
  }

  private fun handleIntent(intent: Intent?) {
    if (intent == null) return
    // Dibuka lagi dari daftar aplikasi terbaru: intent notifikasi lama tidak boleh diproses ulang.
    if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
    val link =
      when (intent.action) {
        Notifications.ACTION_OPEN_DOSE -> DoseKey.fromUri(intent.data)?.let { DeepLink.Dose(it) }
        Notifications.ACTION_OPEN_CHECKUP -> DeepLink.Checkups
        else -> null
      } ?: return
    deepLinks.trySend(link)
    // Hapus tautan supaya tidak diproses lagi saat activity dibuat ulang.
    intent.action = Intent.ACTION_MAIN
    intent.data = null
  }
}

/** Memeriksa satu kali apakah profil sudah ada, untuk menentukan layar pertama. */
class StartViewModel(profiles: ProfileRepository) : ViewModel() {
  val hasProfile: StateFlow<Boolean?> =
    flow { emit(profiles.get() != null) }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

  companion object {
    val Factory = appViewModelFactory { StartViewModel(it.profileRepository) }
  }
}
