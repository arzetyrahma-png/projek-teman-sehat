package id.temansehat.app.ui.screen.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.repo.NotesRepository
import id.temansehat.app.domain.FieldError
import id.temansehat.app.domain.Validation
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Isi formulir keluhan. Galat hanya muncul setelah tombol Simpan ditekan. */
data class ComplaintFormUiState(
  val isEdit: Boolean,
  val loading: Boolean,
  val date: LocalDate? = null,
  val text: String = "",
  val dateError: FieldError? = null,
  val textError: FieldError? = null,
  val saving: Boolean = false,
  val confirmDelete: Boolean = false,
)

/** Formulir Tambah atau Ubah keluhan. [complaintId] null berarti tambah baru, dengan tanggal hari ini. */
class ComplaintFormViewModel(private val complaintId: Long?, private val repository: NotesRepository, private val clock: AppClock) : ViewModel() {
  private val _uiState =
    MutableStateFlow(
      ComplaintFormUiState(
        isEdit = complaintId != null,
        loading = complaintId != null,
        date = if (complaintId == null) clock.today() else null,
      )
    )
  val uiState: StateFlow<ComplaintFormUiState> = _uiState.asStateFlow()

  private val _events = Channel<FormEvent>(Channel.BUFFERED)
  val events: Flow<FormEvent> = _events.receiveAsFlow()

  init {
    if (complaintId != null) {
      viewModelScope.launch {
        val complaint = repository.getComplaint(complaintId)
        _uiState.update {
          if (complaint == null) it.copy(loading = false)
          else it.copy(loading = false, date = complaint.date, text = complaint.description)
        }
      }
    }
  }

  fun onDateChange(value: LocalDate) = _uiState.update { it.copy(date = value, dateError = null) }

  fun onTextChange(value: String) = _uiState.update { it.copy(text = value, textError = null) }

  fun onSave() {
    val state = _uiState.value
    if (state.saving || state.loading) return
    val dateError = Validation.requiredDate(state.date)
    val textError = Validation.required(state.text)
    if (dateError != null || textError != null) {
      _uiState.update { it.copy(dateError = dateError, textError = textError) }
      return
    }
    val date = requireNotNull(state.date)
    _uiState.update { it.copy(saving = true) }
    viewModelScope.launch {
      try {
        if (complaintId == null) repository.addComplaint(date, state.text) else repository.updateComplaint(complaintId, date, state.text)
        _events.send(FormEvent.Done(R.string.msg_note_saved))
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update { it.copy(saving = false) }
        _events.send(FormEvent.SaveFailed)
      }
    }
  }

  fun onDeleteRequest() = _uiState.update { it.copy(confirmDelete = true) }

  fun onDeleteDismiss() = _uiState.update { it.copy(confirmDelete = false) }

  fun onDeleteConfirm() {
    val id = complaintId ?: return
    _uiState.update { it.copy(confirmDelete = false, saving = true) }
    viewModelScope.launch {
      try {
        repository.deleteComplaint(id)
        _events.send(FormEvent.Done(R.string.msg_deleted))
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update { it.copy(saving = false) }
        _events.send(FormEvent.SaveFailed)
      }
    }
  }

  companion object {
    fun factory(complaintId: Long?) = appViewModelFactory { ComplaintFormViewModel(complaintId, it.notesRepository, it.clock) }
  }
}
