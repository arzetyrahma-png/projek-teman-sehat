package id.temansehat.app.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.domain.DayPart
import id.temansehat.app.domain.TodayDose
import id.temansehat.app.domain.TodayDoseState
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.common.doseDetail
import id.temansehat.app.ui.components.DoseCard
import id.temansehat.app.ui.components.DoseStatusUi
import id.temansehat.app.ui.components.IconCircle
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.SecondaryButton
import id.temansehat.app.ui.components.StatusBanner
import id.temansehat.app.ui.components.TsTextButton
import id.temansehat.app.ui.components.cornerGlow
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.LocalStatusColors
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Beranda: sapaan, obat hari ini, dan kontrol berikutnya. */
@Composable
fun HomeRoute(
  onAddMedicine: () -> Unit,
  onAddCheckup: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenReminders: () -> Unit,
  viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  val resources = LocalResources.current
  // Pengaturan bisa berubah saat pengguna keluar ke pengaturan ponsel, jadi dibaca ulang setiap kali tampil.
  LifecycleResumeEffect(Unit) {
    viewModel.refreshReminderStatus()
    onPauseOrDispose {}
  }
  CollectEvents(viewModel.events) { event ->
    when (event) {
      is HomeEvent.Confirmed ->
        snackbar.show(
          message = resources.getString(R.string.msg_dose_confirmed),
          actionLabel = resources.getString(R.string.action_undo),
          onAction = { viewModel.undo(event.dose) },
        )
    }
  }
  HomeScreen(
    state = state,
    onConfirm = viewModel::confirm,
    onAddMedicine = onAddMedicine,
    onAddCheckup = onAddCheckup,
    onOpenHistory = onOpenHistory,
    onOpenReminders = onOpenReminders,
  )
}

@Composable
fun HomeScreen(
  state: HomeUiState,
  onConfirm: (TodayDose) -> Unit,
  onAddMedicine: () -> Unit,
  onAddCheckup: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenReminders: () -> Unit,
) {
  if (state.loading) return
  Box(Modifier.fillMaxSize().cornerGlow()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
      contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item(key = "header") {
        Column {
          Text(
            text = stringResource(state.dayPart.greetingRes(), state.name),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
          )
          Text(text = IdFormat.dayDate(state.today), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      if (state.showReminderWarning) {
        item(key = "warning") {
          StatusBanner(
            title = stringResource(R.string.home_reminder_warning),
            body = stringResource(R.string.home_reminder_warning_body),
            positive = false,
            icon = Icons.Outlined.NotificationsOff,
            actionText = stringResource(R.string.home_reminder_warning_action),
            onAction = onOpenReminders,
          )
        }
      }
      item(key = "medicine-title") {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
          SectionTitle(stringResource(R.string.home_today_medicine), Modifier.weight(1f))
          if (state.doses.isNotEmpty()) {
            Text(
              text = stringResource(R.string.home_taken_count, state.takenCount, state.doses.size),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      if (state.doses.isEmpty()) {
        item(key = "medicine-empty") { NoMedicineCard(onAddMedicine) }
      } else {
        if (state.allTaken) item(key = "all-taken") { AllTakenBanner() }
        items(state.doses, key = { "${it.medicineId}-${it.time}" }) { dose ->
          DoseCard(
            time = IdFormat.time(dose.time),
            name = dose.name,
            detail = doseDetail(dose.dose, dose.usageRule),
            status =
              when (dose.state) {
                TodayDoseState.NOT_DUE -> null
                TodayDoseState.PENDING -> DoseStatusUi.Pending
                TodayDoseState.TAKEN -> DoseStatusUi.Taken
              },
            onConfirm = { onConfirm(dose) },
          )
        }
      }
      item(key = "checkup-title") { SectionTitle(stringResource(R.string.home_next_checkup), Modifier.padding(top = 8.dp)) }
      item(key = "checkup") {
        val checkup = state.nextCheckup
        if (checkup == null) NoCheckupCard(onAddCheckup) else NextCheckupCard(checkup)
      }
      item(key = "history") { TsTextButton(text = stringResource(R.string.home_see_history), onClick = onOpenHistory) }
    }
  }
}

/** Judul bagian, misalnya "Obat hari ini". */
@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
  Text(text = text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, modifier = modifier.semantics { heading() })
}

/** Kotak hijau "Semua obat hari ini sudah diminum." */
@Composable
private fun AllTakenBanner() {
  val colors = LocalStatusColors.current
  Row(
    modifier = Modifier.fillMaxWidth().background(colors.successContainer, MaterialTheme.shapes.medium).padding(20.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.successContent, modifier = Modifier.size(32.dp))
    Spacer(Modifier.width(16.dp))
    Text(stringResource(R.string.home_all_taken), style = MaterialTheme.typography.titleSmall, color = colors.successContent)
  }
}

/** Kotak kosong jika belum ada obat, dengan tombol "Tambah obat". */
@Composable
private fun NoMedicineCard(onAddMedicine: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium).padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    IconCircle(
      icon = Icons.Outlined.Medication,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      size = 64.dp,
    )
    Spacer(Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.medicine_empty),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(16.dp))
    PrimaryButton(text = stringResource(R.string.medicine_add_title), onClick = onAddMedicine)
  }
}

/** Kotak "Belum ada jadwal kontrol." dengan tombol tambah. */
@Composable
private fun NoCheckupCard(onAddCheckup: () -> Unit) {
  Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium).padding(24.dp)) {
    Text(stringResource(R.string.home_no_checkup), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(16.dp))
    SecondaryButton(text = stringResource(R.string.checkup_add_title), onClick = onAddCheckup)
  }
}

/** Kartu kontrol berikutnya: kotak tanggal, poli, hari dan tanggal, serta catatan. */
@Composable
private fun NextCheckupCard(checkup: CheckupEntity) {
  Row(
    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium).padding(24.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier.background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small).padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(checkup.date.dayOfMonth.toString(), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
      Text(IdFormat.shortMonth(checkup.date), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
    Spacer(Modifier.width(20.dp))
    Column {
      Text(checkup.clinic, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      Text(IdFormat.dayDate(checkup.date), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      checkup.note?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
  }
}

private fun DayPart.greetingRes(): Int =
  when (this) {
    DayPart.MORNING -> R.string.greeting_morning
    DayPart.NOON -> R.string.greeting_noon
    DayPart.AFTERNOON -> R.string.greeting_afternoon
    DayPart.EVENING -> R.string.greeting_evening
  }

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun HomePreview() {
  val day = LocalDate.of(2026, 11, 12)
  fun dose(id: Long, hour: Int, name: String, state: TodayDoseState) = TodayDose(id, day, LocalTime.of(hour, 0), name, "1 tablet", "sesudah makan", state)
  TemanSehatTheme {
    HomeScreen(
      state =
        HomeUiState(
          loading = false,
          name = "Maria",
          today = day,
          doses = listOf(dose(1, 7, "Amlodipin 5 mg", TodayDoseState.TAKEN), dose(2, 7, "Metformin 500 mg", TodayDoseState.PENDING), dose(2, 19, "Metformin 500 mg", TodayDoseState.NOT_DUE)),
          nextCheckup = CheckupEntity(1, LocalDate.of(2026, 12, 3), "Poli Penyakit Dalam", null, "Bawa hasil laboratorium.", Instant.EPOCH),
          showReminderWarning = true,
        ),
      onConfirm = {},
      onAddMedicine = {},
      onAddCheckup = {},
      onOpenHistory = {},
      onOpenReminders = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeEmptyPreview() {
  TemanSehatTheme {
    HomeScreen(HomeUiState(loading = false, name = "Maria", today = LocalDate.of(2026, 11, 12)), {}, {}, {}, {}, {})
  }
}
