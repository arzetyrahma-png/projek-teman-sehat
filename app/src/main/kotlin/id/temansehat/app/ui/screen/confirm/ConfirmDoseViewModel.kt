package id.temansehat.app.ui.screen.confirm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.data.repo.DoseRepository
import id.temansehat.app.domain.TodayDose
import id.temansehat.app.domain.TodayDoseState
import id.temansehat.app.reminder.DoseKey
import id.temansehat.app.reminder.ReminderEngine
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Isi layar Konfirmasi minum obat. [dose] null berarti jadwalnya tidak ditemukan. */
data class ConfirmDoseUiState(val loading: Boolean = true, val dose: TodayDose? = null)

class ConfirmDoseViewModel(
  private val key: DoseKey,
  private val doses: DoseRepository,
  private val reminderEngine: ReminderEngine,
  private val appScope: CoroutineScope,
) : ViewModel() {
  val uiState: StateFlow<ConfirmDoseUiState> =
    doses.observeDose(key.medicineId, key.date, key.time).map { ConfirmDoseUiState(loading = false, dose = it) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConfirmDoseUiState())

  private val _confirmed = Channel<Unit>(Channel.BUFFERED)

  /** Sekali kirim setiap kali obat berhasil ditandai, untuk menampilkan pesan dengan "Urungkan". */
  val confirmed: Flow<Unit> = _confirmed.receiveAsFlow()

  fun confirm() {
    if (uiState.value.dose?.state != TodayDoseState.PENDING) return
    viewModelScope.launch {
      if (doses.markTaken(key.medicineId, key.date, key.time)) {
        reminderEngine.onDoseTaken(key)
        _confirmed.send(Unit)
      }
    }
  }

  /** "Urungkan". Memakai lingkup aplikasi, karena pesannya bisa diketuk setelah layar ini ditutup. */
  fun undo() {
    appScope.launch { doses.markPending(key.medicineId, key.date, key.time) }
  }

  companion object {
    fun factory(medicineId: Long, epochDay: Long, secondOfDay: Int) = appViewModelFactory {
      val key = DoseKey(medicineId, LocalDate.ofEpochDay(epochDay), LocalTime.ofSecondOfDay(secondOfDay.toLong()))
      ConfirmDoseViewModel(key, it.doseRepository, it.reminderEngine, it.appScope)
    }
  }
}
