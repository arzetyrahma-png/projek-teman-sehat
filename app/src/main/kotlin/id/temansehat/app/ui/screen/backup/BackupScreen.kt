package id.temansehat.app.ui.screen.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.components.ConfirmDialog
import id.temansehat.app.ui.components.InfoBox
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.SecondaryButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate

/** Jenis file yang boleh dipilih saat memulihkan. Aplikasi lain sering menandai file JSON sebagai octet-stream. */
private val RestoreMimeTypes = arrayOf("application/json", "text/plain", "application/octet-stream")

/** Cadangkan data: menyimpan salinan ke file dan memulihkan dari file. Tidak memakai internet. */
@Composable
fun BackupRoute(onBack: () -> Unit, viewModel: BackupViewModel = viewModel(factory = BackupViewModel.Factory)) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  val resources = LocalResources.current
  val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> uri?.let(viewModel::export) }
  val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(viewModel::requestRestore) }
  CollectEvents(viewModel.messages) { snackbar.show(resources.getString(it)) }
  BackupScreen(
    state = state,
    onBack = onBack,
    onSave = { createFile.launch(viewModel.suggestedFileName { date -> resources.getString(R.string.backup_file_name, date) }) },
    onRestore = { openFile.launch(RestoreMimeTypes) },
    onConfirmRestore = viewModel::confirmRestore,
    onDismissRestore = viewModel::dismissRestore,
  )
}

@Composable
fun BackupScreen(
  state: BackupUiState,
  onBack: () -> Unit,
  onSave: () -> Unit,
  onRestore: () -> Unit,
  onConfirmRestore: () -> Unit,
  onDismissRestore: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.backup_title), onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap),
    ) {
      Text(stringResource(R.string.backup_body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
      Text(
        text = state.lastBackup?.let { stringResource(R.string.backup_last, IdFormat.date(it)) } ?: stringResource(R.string.backup_never),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      InfoBox(text = stringResource(R.string.backup_note), icon = Icons.Outlined.Lock)
    }
    Column(
      modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      PrimaryButton(text = stringResource(R.string.backup_save), onClick = onSave, enabled = !state.busy)
      SecondaryButton(text = stringResource(R.string.backup_restore), onClick = { if (!state.busy) onRestore() })
    }
  }
  if (state.pendingRestore != null) {
    ConfirmDialog(
      title = stringResource(R.string.backup_restore_title),
      body = stringResource(R.string.backup_restore_body),
      confirmText = stringResource(R.string.backup_restore_confirm),
      onConfirm = onConfirmRestore,
      onDismiss = onDismissRestore,
    )
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun BackupPreview() {
  TemanSehatTheme { BackupScreen(BackupUiState(lastBackup = LocalDate.of(2026, 11, 30)), {}, {}, {}, {}, {}) }
}
