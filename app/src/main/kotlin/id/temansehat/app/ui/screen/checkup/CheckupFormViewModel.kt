package id.temansehat.app.ui.screen.checkup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.repo.CheckupInput
import id.temansehat.app.data.repo.CheckupRepository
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

/** Isi formulir jadwal kontrol. Galat hanya muncul setelah tombol Simpan ditekan. */
data class CheckupFormUiState(
  val isEdit: Boolean,
  val loading: Boolean,
  val date: LocalDate? = null,
  val clinic: String = "",
  val doctorName: String = "",
  val note: String = "",
  val dateError: FieldError? = null,
  val clinicError: FieldError? = null,
  val saving: Boolean = false,
  val confirmDelete: Boolean = false,
)

class CheckupFormViewModel(private val checkupId: Long?, private val repository: CheckupRepository, private val clock: AppClock) : ViewModel() {
  private val _uiState = MutableStateFlow(CheckupFormUiState(isEdit = checkupId != null, loading = checkupId != null))
  val uiState: StateFlow<CheckupFormUiState> = _uiState.asStateFlow()

  private val _events = Channel<FormEvent>(Channel.BUFFERED)
  val events: Flow<FormEvent> = _events.receiveAsFlow()

  init {
    if (checkupId != null) {
      viewModelScope.launch {
        val checkup = repository.get(checkupId)
        _uiState.update {
          if (checkup == null) it.copy(loading = false)
          else it.copy(loading = false, date = checkup.date, clinic = checkup.clinic, doctorName = checkup.doctorName.orEmpty(), note = checkup.note.orEmpty())
        }
      }
    }
  }

  fun onDateChange(value: LocalDate) = _uiState.update { it.copy(date = value, dateError = null) }

  fun onClinicChange(value: String) = _uiState.update { it.copy(clinic = value, clinicError = null) }

  fun onDoctorChange(value: String) = _uiState.update { it.copy(doctorName = value) }

  fun onNoteChange(value: String) = _uiState.update { it.copy(note = value) }

  fun onSave() {
    val state = _uiState.value
    if (state.saving || state.loading) return
    val dateError = Validation.checkupDate(state.date, clock.today())
    val clinicError = Validation.required(state.clinic)
    if (dateError != null || clinicError != null) {
      _uiState.update { it.copy(dateError = dateError, clinicError = clinicError) }
      return
    }
    val input = CheckupInput(date = requireNotNull(state.date), clinic = state.clinic, doctorName = Validation.optionalText(state.doctorName), note = Validation.optionalText(state.note))
    _uiState.update { it.copy(saving = true) }
    viewModelScope.launch {
      try {
        if (checkupId == null) repository.add(input) else repository.update(checkupId, input)
        _events.send(FormEvent.Done(R.string.msg_checkup_saved))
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
    val id = checkupId ?: return
    _uiState.update { it.copy(confirmDelete = false, saving = true) }
    viewModelScope.launch {
      try {
        repository.delete(id)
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
    fun factory(checkupId: Long?) = appViewModelFactory { CheckupFormViewModel(checkupId, it.checkupRepository, it.clock) }
  }
}
