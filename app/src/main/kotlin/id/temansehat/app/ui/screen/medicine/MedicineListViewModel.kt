package id.temansehat.app.ui.screen.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.minuteTicks
import id.temansehat.app.data.db.dao.MedicineWithTimes
import id.temansehat.app.data.repo.MedicineRepository
import id.temansehat.app.domain.ScheduleSpec
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Isi layar Obat. */
data class MedicineListUiState(
  val loading: Boolean = true,
  /** Obat yang masih dijadwalkan, urut seperti dari repositori. Bisa diubah. */
  val active: List<MedicineWithTimes> = emptyList(),
  /** Obat yang masa minumnya sudah lewat. Dibuka hanya untuk dihapus. */
  val finished: List<MedicineWithTimes> = emptyList(),
) {
  val isEmpty: Boolean
    get() = !loading && active.isEmpty() && finished.isEmpty()
}

/** Apakah masa minum obat ini sudah berakhir pada [today]. */
internal fun MedicineWithTimes.isFinished(today: LocalDate): Boolean =
  ScheduleSpec(medicine.startDate, medicine.endDate, sortedTimes).isFinished(today)

/** ViewModel layar Obat: membagi obat menjadi yang masih berjalan dan yang sudah selesai. */
class MedicineListViewModel(repository: MedicineRepository, clock: AppClock) : ViewModel() {
  val uiState: StateFlow<MedicineListUiState> =
    combine(repository.observeAll(), clock.minuteTicks().map { it.toLocalDate() }.distinctUntilChanged()) { all, today ->
        val (finished, active) = all.partition { it.isFinished(today) }
        MedicineListUiState(loading = false, active = active, finished = finished)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MedicineListUiState())

  companion object {
    val Factory = appViewModelFactory { MedicineListViewModel(it.medicineRepository, it.clock) }
  }
}
