package id.temansehat.app.ui.screen.medicine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.domain.FieldError
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.common.messageRes
import id.temansehat.app.ui.components.ConfirmDialog
import id.temansehat.app.ui.components.DateField
import id.temansehat.app.ui.components.LabeledTextField
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.SecondaryButton
import id.temansehat.app.ui.components.TimeField
import id.temansehat.app.ui.components.TsTextButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate
import java.time.LocalTime

/** Formulir Tambah atau Ubah obat. [medicineId] null berarti tambah baru. */
@Composable
fun MedicineFormRoute(
  medicineId: Long?,
  onClose: () -> Unit,
  viewModel: MedicineFormViewModel = viewModel(factory = MedicineFormViewModel.factory(medicineId)),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  // Teks pesan diambil di sini (di dalam composable), lalu dipilih saat kejadian datang.
  val savedText = stringResource(R.string.msg_medicine_saved)
  val deletedText = stringResource(R.string.msg_deleted)
  val saveFailedText = stringResource(R.string.msg_save_failed)
  CollectEvents(viewModel.events) { event ->
    when (event) {
      is FormEvent.Done -> {
        snackbar.show(if (event.messageRes == R.string.msg_deleted) deletedText else savedText)
        onClose()
      }
      FormEvent.SaveFailed -> snackbar.show(saveFailedText)
    }
  }
  // Obat yang sudah tidak ada (misalnya dihapus di tempat lain) langsung menutup formulir.
  LaunchedEffect(state.notFound) {
    if (state.notFound) onClose()
  }
  MedicineFormScreen(
    state = state,
    onBack = onClose,
    onNameChange = viewModel::onNameChange,
    onDoseChange = viewModel::onDoseChange,
    onRuleChange = viewModel::onRuleChange,
    onTimeChange = viewModel::onTimeChange,
    onTimeRemove = viewModel::onTimeRemove,
    onTimeAdd = viewModel::onTimeAdd,
    onStartChange = viewModel::onStartChange,
    onEndChange = viewModel::onEndChange,
    onEndClear = viewModel::onEndClear,
    onSave = viewModel::onSave,
    onDeleteRequest = viewModel::onDeleteRequest,
    onDeleteDismiss = viewModel::onDeleteDismiss,
    onDeleteConfirm = viewModel::onDeleteConfirm,
  )
}

/**
 * Isi formulir obat. Obat yang sudah selesai menampilkan isiannya tanpa tombol Simpan, Tambah waktu,
 * Hapus waktu, atau Hapus tanggal selesai. Hanya tombol Hapus obat yang tersisa.
 */
@Composable
fun MedicineFormScreen(
  state: MedicineFormUiState,
  onBack: () -> Unit,
  onNameChange: (String) -> Unit,
  onDoseChange: (String) -> Unit,
  onRuleChange: (String) -> Unit,
  onTimeChange: (Int, LocalTime) -> Unit,
  onTimeRemove: (Int) -> Unit,
  onTimeAdd: () -> Unit,
  onStartChange: (LocalDate) -> Unit,
  onEndChange: (LocalDate) -> Unit,
  onEndClear: () -> Unit,
  onSave: () -> Unit,
  onDeleteRequest: () -> Unit,
  onDeleteDismiss: () -> Unit,
  onDeleteConfirm: () -> Unit,
) {
  val editable = !state.readOnly
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(if (state.isEdit) R.string.medicine_edit_title else R.string.medicine_add_title), onBack = onBack)
    if (state.loading) return@Column
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap),
    ) {
      LabeledTextField(
        label = stringResource(R.string.medicine_name_label),
        value = state.name,
        onValueChange = onNameChange,
        placeholder = stringResource(R.string.medicine_name_placeholder),
        helper = stringResource(R.string.medicine_name_helper),
        error = state.nameError?.let { stringResource(it.messageRes()) },
      )
      LabeledTextField(
        label = stringResource(R.string.medicine_dose_label),
        value = state.dose,
        onValueChange = onDoseChange,
        helper = stringResource(R.string.medicine_dose_helper),
        error = state.doseError?.let { stringResource(it.messageRes()) },
      )
      LabeledTextField(
        label = stringResource(R.string.medicine_rule_label),
        value = state.usageRule,
        onValueChange = onRuleChange,
        helper = stringResource(R.string.medicine_rule_helper),
        optional = true,
        imeAction = ImeAction.Done,
      )
      TimesSection(
        state = state,
        editable = editable,
        onTimeChange = onTimeChange,
        onTimeRemove = onTimeRemove,
        onTimeAdd = onTimeAdd,
      )
      DateField(
        label = stringResource(R.string.medicine_start_label),
        date = state.startDate,
        onDateChange = onStartChange,
        error = state.startError?.let { stringResource(it.messageRes()) },
      )
      DateField(
        label = stringResource(R.string.medicine_end_label),
        date = state.endDate,
        onDateChange = onEndChange,
        helper = stringResource(R.string.medicine_end_helper),
        error = state.endError?.let { stringResource(it.messageRes()) },
        optional = true,
        onClear = if (editable) onEndClear else null,
      )
    }
    // Tombol utama selalu terlihat di bawah, juga saat papan ketik terbuka.
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
          .padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (editable) {
        PrimaryButton(text = stringResource(R.string.medicine_save), onClick = onSave, enabled = !state.saving)
      }
      if (state.isEdit) {
        TsTextButton(text = stringResource(R.string.medicine_delete), onClick = onDeleteRequest, destructive = true)
      }
    }
  }
  if (state.confirmDelete) {
    ConfirmDialog(
      title = stringResource(R.string.medicine_delete_title),
      body = stringResource(R.string.medicine_delete_body),
      confirmText = stringResource(R.string.medicine_delete),
      onConfirm = onDeleteConfirm,
      onDismiss = onDeleteDismiss,
    )
  }
}

/**
 * Bagian waktu minum: satu [TimeField] per waktu, tombol Tambah waktu, dan teks bantuan.
 * Tombol Hapus di tiap waktu hanya muncul jika ada lebih dari satu waktu.
 */
@Composable
private fun TimesSection(
  state: MedicineFormUiState,
  editable: Boolean,
  onTimeChange: (Int, LocalTime) -> Unit,
  onTimeRemove: (Int) -> Unit,
  onTimeAdd: () -> Unit,
) {
  val canRemove = editable && state.times.size > 1
  Column(verticalArrangement = Arrangement.spacedBy(Dimens.SmallGap)) {
    Text(
      text = stringResource(R.string.medicine_times_label),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    state.times.forEachIndexed { index, time ->
      TimeField(
        time = time,
        onTimeChange = { onTimeChange(index, it) },
        onRemove = if (canRemove) { { onTimeRemove(index) } } else null,
        error = if (index in state.timeDuplicateIndexes) stringResource(FieldError.TIME_DUPLICATE.messageRes()) else null,
      )
    }
    if (editable) {
      SecondaryButton(text = stringResource(R.string.medicine_add_time), onClick = onTimeAdd)
    }
    // Galat waktu menggantikan teks bantuan, sama seperti kolom isian lain.
    val timesError = state.timesError?.let { stringResource(it.messageRes()) }
    Text(
      text = timesError ?: stringResource(R.string.medicine_times_helper),
      style = MaterialTheme.typography.bodySmall,
      color = if (timesError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MedicineFormNewPreview() {
  TemanSehatTheme {
    MedicineFormScreen(
      state =
        MedicineFormUiState(
          isEdit = false,
          loading = false,
          times = listOf(LocalTime.of(7, 0)),
          startDate = LocalDate.of(2026, 11, 12),
        ),
      onBack = {},
      onNameChange = {},
      onDoseChange = {},
      onRuleChange = {},
      onTimeChange = { _, _ -> },
      onTimeRemove = {},
      onTimeAdd = {},
      onStartChange = {},
      onEndChange = {},
      onEndClear = {},
      onSave = {},
      onDeleteRequest = {},
      onDeleteDismiss = {},
      onDeleteConfirm = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MedicineFormEditErrorPreview() {
  TemanSehatTheme {
    MedicineFormScreen(
      state =
        MedicineFormUiState(
          isEdit = true,
          loading = false,
          name = "",
          dose = "1 tablet",
          usageRule = "Sesudah makan",
          times = listOf(LocalTime.of(7, 0), LocalTime.of(19, 0), LocalTime.of(7, 0)),
          startDate = LocalDate.of(2026, 11, 12),
          endDate = LocalDate.of(2026, 11, 1),
          nameError = FieldError.REQUIRED,
          timeDuplicateIndexes = setOf(2),
          endError = FieldError.END_BEFORE_START,
        ),
      onBack = {},
      onNameChange = {},
      onDoseChange = {},
      onRuleChange = {},
      onTimeChange = { _, _ -> },
      onTimeRemove = {},
      onTimeAdd = {},
      onStartChange = {},
      onEndChange = {},
      onEndClear = {},
      onSave = {},
      onDeleteRequest = {},
      onDeleteDismiss = {},
      onDeleteConfirm = {},
    )
  }
}
