package id.temansehat.app.ui.screen.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.data.repo.MeasurementInput
import id.temansehat.app.data.repo.NotesRepository
import id.temansehat.app.domain.FieldError
import id.temansehat.app.domain.MeasurementValues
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

/** Isi formulir catatan kesehatan. Galat hanya muncul setelah tombol Simpan ditekan. */
data class MeasurementFormUiState(
  val isEdit: Boolean,
  val loading: Boolean,
  val date: LocalDate? = null,
  val type: MeasurementType = MeasurementType.BLOOD_PRESSURE,
  /** Teks isian Nilai, misalnya "130/85" atau "62,5". */
  val value: String = "",
  val note: String = "",
  val dateError: FieldError? = null,
  /** REQUIRED jika kosong, VALUE_INVALID jika tidak bisa dibaca untuk jenis yang dipilih. */
  val valueError: FieldError? = null,
  val saving: Boolean = false,
  val confirmDelete: Boolean = false,
)

/**
 * Formulir Tambah atau Ubah catatan kesehatan. [measurementId] null berarti tambah baru,
 * dengan tanggal hari ini dan jenis tekanan darah.
 */
class MeasurementFormViewModel(private val measurementId: Long?, private val repository: NotesRepository, private val clock: AppClock) : ViewModel() {
  private val _uiState =
    MutableStateFlow(
      MeasurementFormUiState(
        isEdit = measurementId != null,
        loading = measurementId != null,
        date = if (measurementId == null) clock.today() else null,
      )
    )
  val uiState: StateFlow<MeasurementFormUiState> = _uiState.asStateFlow()

  private val _events = Channel<FormEvent>(Channel.BUFFERED)
  val events: Flow<FormEvent> = _events.receiveAsFlow()

  init {
    if (measurementId != null) {
      viewModelScope.launch {
        val measurement = repository.getMeasurement(measurementId)
        _uiState.update {
          if (measurement == null) it.copy(loading = false)
          else
            it.copy(
              loading = false,
              date = measurement.date,
              type = measurement.type,
              value = MeasurementValues.format(measurement.type, measurement.value1, measurement.value2),
              note = measurement.note.orEmpty(),
            )
        }
      }
    }
  }

  fun onDateChange(value: LocalDate) = _uiState.update { it.copy(date = value, dateError = null) }

  /** Mengganti jenis menghapus galat Nilai, tetapi teks yang sudah diketik tetap ada. */
  fun onTypeChange(value: MeasurementType) = _uiState.update { it.copy(type = value, valueError = null) }

  fun onValueChange(value: String) = _uiState.update { it.copy(value = value, valueError = null) }

  fun onNoteChange(value: String) = _uiState.update { it.copy(note = value) }

  fun onSave() {
    val state = _uiState.value
    if (state.saving || state.loading) return
    val dateError = Validation.requiredDate(state.date)
    val parsed = MeasurementValues.parse(state.type, state.value)
    val valueError = Validation.required(state.value) ?: if (parsed == null) FieldError.VALUE_INVALID else null
    if (dateError != null || valueError != null || parsed == null) {
      _uiState.update { it.copy(dateError = dateError, valueError = valueError) }
      return
    }
    val input =
      MeasurementInput(
        date = requireNotNull(state.date),
        type = state.type,
        value1 = parsed.first,
        value2 = parsed.second,
        note = Validation.optionalText(state.note),
      )
    _uiState.update { it.copy(saving = true) }
    viewModelScope.launch {
      try {
        if (measurementId == null) repository.addMeasurement(input) else repository.updateMeasurement(measurementId, input)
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
    val id = measurementId ?: return
    _uiState.update { it.copy(confirmDelete = false, saving = true) }
    viewModelScope.launch {
      try {
        repository.deleteMeasurement(id)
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
    fun factory(measurementId: Long?) = appViewModelFactory { MeasurementFormViewModel(measurementId, it.notesRepository, it.clock) }
  }
}
