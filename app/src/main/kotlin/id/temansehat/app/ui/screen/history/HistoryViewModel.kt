package id.temansehat.app.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.repo.HistoryRepository
import id.temansehat.app.domain.HistoryDay
import id.temansehat.app.domain.HistoryFilter
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Isi layar Riwayat. [zone] dipakai untuk jam konfirmasi minum obat, bukan locale ponsel. */
data class HistoryUiState(
  val loading: Boolean = true,
  val filter: HistoryFilter = HistoryFilter.ALL,
  val days: List<HistoryDay> = emptyList(),
  val zone: ZoneId = ZoneId.systemDefault(),
)

/** Menyimpan filter yang dipilih dan menyusun daftar Riwayat dari repositori. */
class HistoryViewModel(repository: HistoryRepository, clock: AppClock) : ViewModel() {
  private val filter = MutableStateFlow(HistoryFilter.ALL)

  val uiState: StateFlow<HistoryUiState> =
    combine(filter, repository.observe(filter)) { selected, days ->
        HistoryUiState(loading = false, filter = selected, days = days, zone = clock.zone())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

  /** Memilih filter. Daftar langsung disusun ulang untuk filter itu. */
  fun selectFilter(value: HistoryFilter) {
    filter.value = value
  }

  companion object {
    val Factory = appViewModelFactory { HistoryViewModel(it.historyRepository, it.clock) }
  }
}
