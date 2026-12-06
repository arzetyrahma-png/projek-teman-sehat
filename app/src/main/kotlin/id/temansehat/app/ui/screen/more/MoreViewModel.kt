package id.temansehat.app.ui.screen.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.data.db.PatientEntity
import id.temansehat.app.data.repo.ProfileRepository
import id.temansehat.app.ui.common.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MoreUiState(val profile: PatientEntity? = null)

class MoreViewModel(profiles: ProfileRepository) : ViewModel() {
  val uiState: StateFlow<MoreUiState> =
    profiles
      .observe()
      .map { MoreUiState(profile = it) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MoreUiState())

  companion object {
    val Factory = appViewModelFactory { MoreViewModel(it.profileRepository) }
  }
}
