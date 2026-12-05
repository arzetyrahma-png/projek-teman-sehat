package id.temansehat.app.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.data.db.PatientType
import id.temansehat.app.data.repo.ProfileRepository
import id.temansehat.app.domain.FieldError
import id.temansehat.app.domain.Validation
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.appViewModelFactory
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Isi formulir profil. Galat hanya muncul setelah tombol Simpan ditekan. */
data class ProfileFormUiState(
  val loading: Boolean = false,
  val name: String = "",
  val patientType: PatientType? = null,
  val phone: String = "",
  val nameError: FieldError? = null,
  val typeError: FieldError? = null,
  val saving: Boolean = false,
)

/**
 * ViewModel formulir profil. [onboarding] hanya menentukan apakah profil yang sudah ada dimuat dulu.
 */
class ProfileFormViewModel(onboarding: Boolean, private val repository: ProfileRepository) : ViewModel() {
  private val _uiState = MutableStateFlow(ProfileFormUiState(loading = !onboarding))
  val uiState: StateFlow<ProfileFormUiState> = _uiState.asStateFlow()

  private val _events = Channel<FormEvent>(Channel.BUFFERED)
  val events: Flow<FormEvent> = _events.receiveAsFlow()

  init {
    // Saat perkenalan profil belum ada. Saat diubah, isian diambil dari data yang tersimpan.
    if (!onboarding) {
      viewModelScope.launch {
        val profile = repository.get()
        _uiState.update {
          if (profile == null) {
            it.copy(loading = false)
          } else {
            it.copy(loading = false, name = profile.name, patientType = profile.patientType, phone = profile.phone.orEmpty())
          }
        }
      }
    }
  }

  fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }

  fun onTypeChange(value: PatientType) = _uiState.update { it.copy(patientType = value, typeError = null) }

  fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

  fun onSave() {
    val state = _uiState.value
    if (state.saving || state.loading) return
    val nameError = Validation.required(state.name)
    val typeError = if (state.patientType == null) FieldError.REQUIRED else null
    if (nameError != null || typeError != null) {
      _uiState.update { it.copy(nameError = nameError, typeError = typeError) }
      return
    }
    val patientType = requireNotNull(state.patientType)
    _uiState.update { it.copy(saving = true) }
    viewModelScope.launch {
      try {
        repository.save(name = state.name, phone = Validation.optionalText(state.phone), patientType = patientType)
        // Tombol simpan aktif lagi: saat perkenalan, pengguna bisa kembali ke layar ini dari layar izin.
        _uiState.update { it.copy(saving = false) }
        _events.send(FormEvent.Done(R.string.msg_profile_saved))
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update { it.copy(saving = false) }
        _events.send(FormEvent.SaveFailed)
      }
    }
  }

  companion object {
    /** Factory untuk [ProfileFormViewModel]. [onboarding] true saat profil dibuat pertama kali. */
    fun factory(onboarding: Boolean) = appViewModelFactory { ProfileFormViewModel(onboarding, it.profileRepository) }
  }
}
