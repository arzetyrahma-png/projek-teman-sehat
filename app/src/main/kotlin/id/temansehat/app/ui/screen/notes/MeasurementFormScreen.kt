package id.temansehat.app.ui.screen.notes

import androidx.annotation.StringRes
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.domain.FieldError
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.common.labelRes
import id.temansehat.app.ui.common.messageRes
import id.temansehat.app.ui.common.unitRes
import id.temansehat.app.ui.components.ChoiceField
import id.temansehat.app.ui.components.ConfirmDialog
import id.temansehat.app.ui.components.DateField
import id.temansehat.app.ui.components.LabeledTextField
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.TsTextButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate

/** Contoh format tekanan darah untuk pesan galat Nilai, dari docs/ui-brief.md ("Tekanan darah 130/85 mmHg"). */
private const val EXAMPLE_BLOOD_PRESSURE = "130/85"

/** Contoh format gula darah untuk pesan galat Nilai, dari docs/ui-brief.md ("Gula darah 110 mg/dL"). */
private const val EXAMPLE_BLOOD_SUGAR = "110"

/** Contoh format berat badan untuk pesan galat Nilai, dari docs/ui-brief.md ("Berat badan 62 kg"). */
private const val EXAMPLE_WEIGHT = "62"

/**
 * Formulir Tambah atau Ubah catatan kesehatan. [measurementId] null berarti tambah baru.
 */
@Composable
fun MeasurementFormRoute(
  measurementId: Long?,
  onClose: () -> Unit,
  viewModel: MeasurementFormViewModel = viewModel(factory = MeasurementFormViewModel.factory(measurementId)),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  val resources = LocalResources.current
  CollectEvents(viewModel.events) { event ->
    when (event) {
      is FormEvent.Done -> {
        snackbar.show(resources.getString(event.messageRes))
        onClose()
      }
      FormEvent.SaveFailed -> snackbar.show(resources.getString(R.string.msg_save_failed))
    }
  }
  MeasurementFormScreen(
    state = state,
    onBack = onClose,
    onDateChange = viewModel::onDateChange,
    onTypeChange = viewModel::onTypeChange,
    onValueChange = viewModel::onValueChange,
    onNoteChange = viewModel::onNoteChange,
    onSave = viewModel::onSave,
    onDeleteRequest = viewModel::onDeleteRequest,
    onDeleteDismiss = viewModel::onDeleteDismiss,
    onDeleteConfirm = viewModel::onDeleteConfirm,
  )
}

/**
 * Isi formulir catatan kesehatan: tanggal, jenis, nilai, dan keterangan. Satuan di kolom Nilai
 * mengikuti jenis yang dipilih. Tekanan darah memakai papan ketik teks karena butuh tanda "/".
 */
@Composable
fun MeasurementFormScreen(
  state: MeasurementFormUiState,
  onBack: () -> Unit,
  onDateChange: (LocalDate) -> Unit,
  onTypeChange: (MeasurementType) -> Unit,
  onValueChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onSave: () -> Unit,
  onDeleteRequest: () -> Unit,
  onDeleteDismiss: () -> Unit,
  onDeleteConfirm: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(if (state.isEdit) R.string.measurement_edit_title else R.string.measurement_add_title), onBack = onBack)
    if (state.loading) return@Column
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap),
    ) {
      DateField(
        label = stringResource(R.string.measurement_date_label),
        date = state.date,
        onDateChange = onDateChange,
        error = state.dateError?.let { stringResource(it.messageRes()) },
      )
      ChoiceField(
        label = stringResource(R.string.measurement_type_label),
        options = MeasurementType.entries.map { it to stringResource(it.labelRes()) },
        selected = state.type,
        onSelect = onTypeChange,
      )
      val valueError =
        state.valueError?.let { error ->
          // VALUE_INVALID butuh contoh format di dalam teksnya, jadi tidak lewat messageRes().
          if (error == FieldError.VALUE_INVALID) stringResource(R.string.error_value_invalid, state.type.example())
          else stringResource(error.messageRes())
        }
      LabeledTextField(
        label = stringResource(R.string.measurement_value_label),
        value = state.value,
        onValueChange = onValueChange,
        placeholder = stringResource(state.type.placeholderRes()),
        helper = stringResource(R.string.measurement_value_helper),
        error = valueError,
        keyboardType = if (state.type == MeasurementType.BLOOD_PRESSURE) KeyboardType.Text else KeyboardType.Decimal,
        suffix = stringResource(state.type.unitRes()),
      )
      LabeledTextField(
        label = stringResource(R.string.measurement_note_label),
        value = state.note,
        onValueChange = onNoteChange,
        helper = stringResource(R.string.measurement_note_helper),
        optional = true,
        imeAction = ImeAction.Done,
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
      PrimaryButton(text = stringResource(R.string.measurement_save), onClick = onSave, enabled = !state.saving)
      if (state.isEdit) {
        TsTextButton(text = stringResource(R.string.measurement_delete), onClick = onDeleteRequest, destructive = true)
      }
    }
  }
  if (state.confirmDelete) {
    ConfirmDialog(
      title = stringResource(R.string.measurement_delete_title),
      body = stringResource(R.string.measurement_delete_body),
      confirmText = stringResource(R.string.measurement_delete),
      onConfirm = onDeleteConfirm,
      onDismiss = onDeleteDismiss,
    )
  }
}

/** Contoh format untuk jenis ini, dipakai di pesan galat Nilai. */
private fun MeasurementType.example(): String =
  when (this) {
    MeasurementType.BLOOD_PRESSURE -> EXAMPLE_BLOOD_PRESSURE
    MeasurementType.BLOOD_SUGAR -> EXAMPLE_BLOOD_SUGAR
    MeasurementType.WEIGHT -> EXAMPLE_WEIGHT
  }

/** Contoh yang tampil di dalam kolom Nilai saat kosong. */
@StringRes
private fun MeasurementType.placeholderRes(): Int =
  when (this) {
    MeasurementType.BLOOD_PRESSURE -> R.string.measurement_value_placeholder_blood_pressure
    MeasurementType.BLOOD_SUGAR -> R.string.measurement_value_placeholder_blood_sugar
    MeasurementType.WEIGHT -> R.string.measurement_value_placeholder_weight
  }

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MeasurementFormPreview() {
  TemanSehatTheme {
    MeasurementFormScreen(
      state = MeasurementFormUiState(isEdit = false, loading = false, date = LocalDate.of(2026, 11, 12)),
      onBack = {},
      onDateChange = {},
      onTypeChange = {},
      onValueChange = {},
      onNoteChange = {},
      onSave = {},
      onDeleteRequest = {},
      onDeleteDismiss = {},
      onDeleteConfirm = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MeasurementFormValueErrorPreview() {
  TemanSehatTheme {
    MeasurementFormScreen(
      state =
        MeasurementFormUiState(
          isEdit = false,
          loading = false,
          date = LocalDate.of(2026, 11, 12),
          type = MeasurementType.BLOOD_PRESSURE,
          value = "130 85",
          valueError = FieldError.VALUE_INVALID,
        ),
      onBack = {},
      onDateChange = {},
      onTypeChange = {},
      onValueChange = {},
      onNoteChange = {},
      onSave = {},
      onDeleteRequest = {},
      onDeleteDismiss = {},
      onDeleteConfirm = {},
    )
  }
}
