package id.temansehat.app.ui.screen.notes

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
import id.temansehat.app.ui.components.TsTextButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate

/** Formulir Tambah atau Ubah keluhan. [complaintId] null berarti tambah baru. */
@Composable
fun ComplaintFormRoute(
  complaintId: Long?,
  onClose: () -> Unit,
  viewModel: ComplaintFormViewModel = viewModel(factory = ComplaintFormViewModel.factory(complaintId)),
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
  ComplaintFormScreen(
    state = state,
    onBack = onClose,
    onDateChange = viewModel::onDateChange,
    onTextChange = viewModel::onTextChange,
    onSave = viewModel::onSave,
    onDeleteRequest = viewModel::onDeleteRequest,
    onDeleteDismiss = viewModel::onDeleteDismiss,
    onDeleteConfirm = viewModel::onDeleteConfirm,
  )
}

/**
 * Isi formulir keluhan: tanggal dan teks keluhan. Tombol Simpan selalu di bawah,
 * dan Hapus muncul hanya saat mengubah catatan.
 */
@Composable
fun ComplaintFormScreen(
  state: ComplaintFormUiState,
  onBack: () -> Unit,
  onDateChange: (LocalDate) -> Unit,
  onTextChange: (String) -> Unit,
  onSave: () -> Unit,
  onDeleteRequest: () -> Unit,
  onDeleteDismiss: () -> Unit,
  onDeleteConfirm: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(if (state.isEdit) R.string.complaint_edit_title else R.string.complaint_add_title), onBack = onBack)
    if (state.loading) return@Column
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap),
    ) {
      DateField(
        label = stringResource(R.string.complaint_date_label),
        date = state.date,
        onDateChange = onDateChange,
        error = state.dateError?.let { stringResource(it.messageRes()) },
      )
      LabeledTextField(
        label = stringResource(R.string.complaint_text_label),
        value = state.text,
        onValueChange = onTextChange,
        placeholder = stringResource(R.string.complaint_text_placeholder),
        helper = stringResource(R.string.complaint_text_helper),
        error = state.textError?.let { stringResource(it.messageRes()) },
        singleLine = false,
        minLines = 4,
        imeAction = ImeAction.Default,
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
      PrimaryButton(text = stringResource(R.string.complaint_save), onClick = onSave, enabled = !state.saving)
      if (state.isEdit) {
        TsTextButton(text = stringResource(R.string.complaint_delete), onClick = onDeleteRequest, destructive = true)
      }
    }
  }
  if (state.confirmDelete) {
    ConfirmDialog(
      title = stringResource(R.string.complaint_delete_title),
      body = stringResource(R.string.complaint_delete_body),
      confirmText = stringResource(R.string.complaint_delete),
      onConfirm = onDeleteConfirm,
      onDismiss = onDeleteDismiss,
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ComplaintFormPreview() {
  TemanSehatTheme {
    ComplaintFormScreen(
      state = ComplaintFormUiState(isEdit = false, loading = false, date = LocalDate.of(2026, 11, 12), text = "Pusing sejak pagi"),
      onBack = {},
      onDateChange = {},
      onTextChange = {},
      onSave = {},
      onDeleteRequest = {},
      onDeleteDismiss = {},
      onDeleteConfirm = {},
    )
  }
}
