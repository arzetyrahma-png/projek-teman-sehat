package id.temansehat.app.ui.screen.confirm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.domain.TodayDose
import id.temansehat.app.domain.TodayDoseState
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.common.doseDetail
import id.temansehat.app.ui.components.DoseStatusUi
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.StatusLabel
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate
import java.time.LocalTime

/** Konfirmasi minum obat, dibuka dari notifikasi. */
@Composable
fun ConfirmDoseRoute(
  medicineId: Long,
  epochDay: Long,
  secondOfDay: Int,
  onClose: () -> Unit,
  viewModel: ConfirmDoseViewModel = viewModel(factory = ConfirmDoseViewModel.factory(medicineId, epochDay, secondOfDay)),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  val resources = LocalResources.current
  CollectEvents(viewModel.confirmed) {
    snackbar.show(resources.getString(R.string.msg_dose_confirmed), resources.getString(R.string.action_undo), viewModel::undo)
  }
  ConfirmDoseScreen(state = state, onBack = onClose, onConfirm = viewModel::confirm)
}

/**
 * Satu jadwal obat dengan tombol "Tandai sudah diminum". Setelah ditandai, layar tetap terbuka
 * dan menampilkan "Sudah diminum", supaya pasien melihat hasilnya dan bisa mengurungkan.
 */
@Composable
fun ConfirmDoseScreen(state: ConfirmDoseUiState, onBack: () -> Unit, onConfirm: () -> Unit) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.confirm_title), onBack = onBack)
    if (state.loading) return@Column
    val dose = state.dose
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp)) {
      if (dose == null) {
        Text(stringResource(R.string.confirm_not_found), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        return@Column
      }
      Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(IdFormat.time(dose.time), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(dose.name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
          doseDetail(dose.dose, dose.usageRule),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        if (dose.state != TodayDoseState.NOT_DUE) {
          Spacer(Modifier.height(16.dp))
          StatusLabel(if (dose.state == TodayDoseState.TAKEN) DoseStatusUi.Taken else DoseStatusUi.Pending)
        }
      }
      Spacer(Modifier.height(24.dp))
      Text(
        stringResource(if (dose.state == TodayDoseState.TAKEN) R.string.confirm_taken_body else R.string.confirm_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    // Tombol hanya muncul jika jadwalnya sudah tiba dan belum ditandai.
    if (dose?.state == TodayDoseState.PENDING) {
      PrimaryButton(
        text = stringResource(R.string.dose_confirm),
        onClick = onConfirm,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      )
    }
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ConfirmDosePreview() {
  TemanSehatTheme {
    ConfirmDoseScreen(
      state =
        ConfirmDoseUiState(
          loading = false,
          dose = TodayDose(1, LocalDate.of(2026, 11, 12), LocalTime.of(7, 0), "Amlodipin 5 mg", "1 tablet", "sesudah makan", TodayDoseState.PENDING),
        ),
      onBack = {},
      onConfirm = {},
    )
  }
}
