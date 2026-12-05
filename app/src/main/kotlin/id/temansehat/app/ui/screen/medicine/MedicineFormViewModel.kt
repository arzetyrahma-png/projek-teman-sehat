package id.temansehat.app.ui.screen.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.repo.MedicineInput
import id.temansehat.app.data.repo.MedicineRepository
import id.temansehat.app.domain.FieldError
import id.temansehat.app.domain.Validation
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import java.time.LocalTime
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Isi formulir Tambah atau Ubah obat. Galat hanya muncul setelah tombol Simpan ditekan. */
data class MedicineFormUiState(
  val isEdit: Boolean,
  val loading: Boolean,
  /** Obat sudah selesai: isian hanya dibaca dan hanya tombol Hapus yang tampil. */
  val readOnly: Boolean = false,
  /** Obat yang diubah tidak ada lagi (mungkin sudah dihapus). Layar akan menutup formulir. */
  val notFound: Boolean = false,
  val name: String = "",
  val dose: String = "",
  val usageRule: String = "",
  val times: List<LocalTime> = emptyList(),
  val startDate: LocalDate? = null,
  val endDate: LocalDate? = null,
  val nameError: FieldError? = null,
  val doseError: FieldError? = null,
  val timesError: FieldError? = null,
  /** Posisi waktu yang sama dengan waktu sebelumnya di daftar. */
  val timeDuplicateIndexes: Set<Int> = emptySet(),
  val startError: FieldError? = null,
  val endError: FieldError? = null,
  val saving: Boolean = false,
  val confirmDelete: Boolean = false,
)

/** ViewModel formulir obat. [medicineId] null berarti tambah baru; isi berasal dari repositori jika ada. */
class MedicineFormViewModel(private val medicineId: Long?, private val repository: MedicineRepository, private val clock: AppClock) : ViewModel() {
  private val _uiState =
    MutableStateFlow(
      MedicineFormUiState(
        isEdit = medicineId != null,
        loading = medicineId != null,
        // Obat baru mulai dengan satu waktu minum 07.00 dan tanggal mulai hari ini.
        times = if (medicineId == null) listOf(DefaultTime) else emptyList(),
        startDate = if (medicineId == null) clock.today() else null,
      )
    )
  val uiState: StateFlow<MedicineFormUiState> = _uiState.asStateFlow()

  private val _events = Channel<FormEvent>(Channel.BUFFERED)
  val events: Flow<FormEvent> = _events.receiveAsFlow()

  init {
    if (medicineId != null) {
      viewModelScope.launch {
        val medicine = repository.get(medicineId)
        if (medicine == null) {
          _uiState.update { it.copy(loading = false, notFound = true) }
          return@launch
        }
        _uiState.update {
          it.copy(
            loading = false,
            readOnly = medicine.isFinished(clock.today()),
            name = medicine.medicine.name,
            dose = medicine.medicine.dose,
            usageRule = medicine.medicine.usageRule.orEmpty(),
            times = medicine.sortedTimes,
            startDate = medicine.medicine.startDate,
            endDate = medicine.medicine.endDate,
          )
        }
      }
    }
  }

  fun onNameChange(value: String) = change { it.copy(name = value, nameError = null) }

  fun onDoseChange(value: String) = change { it.copy(dose = value, doseError = null) }

  fun onRuleChange(value: String) = change { it.copy(usageRule = value) }

  /** Mengubah satu waktu. Galat waktu ganda dihapus karena daftarnya sudah berubah. */
  fun onTimeChange(index: Int, value: LocalTime) =
    change { state ->
      state.copy(
        times = state.times.mapIndexed { i, time -> if (i == index) value else time },
        timesError = null,
        timeDuplicateIndexes = emptySet(),
      )
    }

  /** Menghapus satu waktu. Minimal tinggal satu waktu. */
  fun onTimeRemove(index: Int) =
    change { state ->
      if (state.times.size < 2) {
        state
      } else {
        state.copy(
          times = state.times.filterIndexed { i, _ -> i != index },
          timesError = null,
          timeDuplicateIndexes = emptySet(),
        )
      }
    }

  /** Menambah waktu: satu jam setelah waktu terakhir, atau 07.00 jika daftar kosong. */
  fun onTimeAdd() =
    change { state ->
      val next = state.times.lastOrNull()?.plusHours(1) ?: DefaultTime
      state.copy(times = state.times + next, timesError = null, timeDuplicateIndexes = emptySet())
    }

  /** Tanggal selesai dicek terhadap tanggal mulai, jadi galat tanggal selesai ikut dihapus. */
  fun onStartChange(value: LocalDate) = change { it.copy(startDate = value, startError = null, endError = null) }

  fun onEndChange(value: LocalDate) = change { it.copy(endDate = value, endError = null) }

  fun onEndClear() = change { it.copy(endDate = null, endError = null) }

  fun onSave() {
    val state = _uiState.value
    if (state.saving || state.loading || state.readOnly) return
    val nameError = Validation.required(state.name)
    val doseError = Validation.required(state.dose)
    val timesError = Validation.times(state.times)
    val duplicates = Validation.duplicateTimeIndexes(state.times)
    val startError = Validation.requiredDate(state.startDate)
    val endError = Validation.endDate(state.startDate, state.endDate)
    if (nameError != null || doseError != null || timesError != null || duplicates.isNotEmpty() || startError != null || endError != null) {
      _uiState.update {
        it.copy(
          nameError = nameError,
          doseError = doseError,
          timesError = timesError,
          timeDuplicateIndexes = duplicates,
          startError = startError,
          endError = endError,
        )
      }
      return
    }
    val input =
      MedicineInput(
        name = state.name,
        dose = state.dose,
        usageRule = Validation.optionalText(state.usageRule),
        times = state.times,
        startDate = requireNotNull(state.startDate),
        endDate = state.endDate,
      )
    _uiState.update { it.copy(saving = true) }
    viewModelScope.launch {
      try {
        if (medicineId == null) repository.add(input) else repository.update(medicineId, input)
        _events.send(FormEvent.Done(R.string.msg_medicine_saved))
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
    val id = medicineId ?: return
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

  /** Mengubah isian kecuali saat obat sudah selesai. Perubahan dari layar diabaikan di sana. */
  private fun change(block: (MedicineFormUiState) -> MedicineFormUiState) {
    if (_uiState.value.readOnly) return
    _uiState.update(block)
  }

  companion object {
    /** Waktu minum pertama untuk obat baru. */
    private val DefaultTime: LocalTime = LocalTime.of(7, 0)

    fun factory(medicineId: Long?) = appViewModelFactory { MedicineFormViewModel(medicineId, it.medicineRepository, it.clock) }
  }
}
