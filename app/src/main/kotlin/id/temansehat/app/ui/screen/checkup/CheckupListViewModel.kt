package id.temansehat.app.ui.screen.checkup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.minuteTicks
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.repo.CheckupRepository
import id.temansehat.app.ui.common.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Isi layar Kontrol. */
data class CheckupListUiState(
  val loading: Boolean = true,
  /** Hari ini dan sesudahnya, yang paling dekat di atas. Bisa diubah. */
  val upcoming: List<CheckupEntity> = emptyList(),
  /** Sebelum hari ini, yang terbaru di atas. Hanya dibaca. */
  val past: List<CheckupEntity> = emptyList(),
) {
  val isEmpty: Boolean
    get() = !loading && upcoming.isEmpty() && past.isEmpty()
}

class CheckupListViewModel(repository: CheckupRepository, clock: AppClock) : ViewModel() {
  val uiState: StateFlow<CheckupListUiState> =
    combine(repository.observeAll(), clock.minuteTicks().map { it.toLocalDate() }.distinctUntilChanged()) { all, today ->
        CheckupListUiState(
          loading = false,
          upcoming = all.filter { !it.date.isBefore(today) }.sortedBy { it.date },
          past = all.filter { it.date.isBefore(today) }.sortedByDescending { it.date },
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckupListUiState())

  companion object {
    val Factory = appViewModelFactory { CheckupListViewModel(it.checkupRepository, it.clock) }
  }
}
