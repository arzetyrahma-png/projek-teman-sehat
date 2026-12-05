package id.temansehat.app.ui.screen.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.repo.NotesRepository
import id.temansehat.app.ui.common.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Isi layar Catatan: dua daftar untuk dua tab. */
data class NotesUiState(
  val loading: Boolean = true,
  /** Keluhan, yang terbaru di atas. */
  val complaints: List<ComplaintEntity> = emptyList(),
  /** Catatan kesehatan, yang terbaru di atas. */
  val measurements: List<MeasurementEntity> = emptyList(),
)

/** Mengambil kedua daftar catatan dari repositori. Urutan sudah diatur oleh database. */
class NotesViewModel(repository: NotesRepository) : ViewModel() {
  val uiState: StateFlow<NotesUiState> =
    combine(repository.observeComplaints(), repository.observeMeasurements()) { complaints, measurements ->
        NotesUiState(loading = false, complaints = complaints, measurements = measurements)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesUiState())

  companion object {
    val Factory = appViewModelFactory { NotesViewModel(it.notesRepository) }
  }
}
