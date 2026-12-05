package id.temansehat.app.ui.screen.notes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.domain.MeasurementValues
import id.temansehat.app.ui.common.icon
import id.temansehat.app.ui.common.labelRes
import id.temansehat.app.ui.common.unitRes
import id.temansehat.app.ui.components.AddFab
import id.temansehat.app.ui.components.EmptyState
import id.temansehat.app.ui.components.ListRow
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant
import java.time.LocalDate

/** Indeks tab Keluhan di layar Catatan. */
private const val TAB_COMPLAINT = 0

/** Indeks tab Kesehatan di layar Catatan. */
private const val TAB_HEALTH = 1

/**
 * Layar Catatan: mengambil data dari ViewModel lalu menampilkan [NotesScreen].
 * Tab yang dipilih disimpan, jadi tetap sama setelah membuka formulir lalu kembali.
 */
@Composable
fun NotesRoute(
  onAddComplaint: () -> Unit,
  onEditComplaint: (Long) -> Unit,
  onAddMeasurement: () -> Unit,
  onEditMeasurement: (Long) -> Unit,
  viewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var selectedTab by rememberSaveable { mutableIntStateOf(TAB_COMPLAINT) }
  NotesScreen(
    state = state,
    selectedTab = selectedTab,
    onTabSelect = { selectedTab = it },
    onAddComplaint = onAddComplaint,
    onEditComplaint = onEditComplaint,
    onAddMeasurement = onAddMeasurement,
    onEditMeasurement = onEditMeasurement,
  )
}

/**
 * Layar Catatan dengan dua tab: Keluhan dan Kesehatan. Setiap tab punya daftar sendiri,
 * atau keadaan kosong dengan tombol tambah.
 */
@Composable
fun NotesScreen(
  state: NotesUiState,
  selectedTab: Int,
  onTabSelect: (Int) -> Unit,
  onAddComplaint: () -> Unit,
  onEditComplaint: (Long) -> Unit,
  onAddMeasurement: () -> Unit,
  onEditMeasurement: (Long) -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.notes_title))
    PrimaryTabRow(selectedTabIndex = selectedTab) {
      Tab(
        selected = selectedTab == TAB_COMPLAINT,
        onClick = { onTabSelect(TAB_COMPLAINT) },
        selectedContentColor = MaterialTheme.colorScheme.primary,
        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        text = { Text(stringResource(R.string.notes_tab_complaint), style = MaterialTheme.typography.labelLarge) },
      )
      Tab(
        selected = selectedTab == TAB_HEALTH,
        onClick = { onTabSelect(TAB_HEALTH) },
        selectedContentColor = MaterialTheme.colorScheme.primary,
        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        text = { Text(stringResource(R.string.notes_tab_health), style = MaterialTheme.typography.labelLarge) },
      )
    }
    when {
      state.loading -> Unit
      selectedTab == TAB_COMPLAINT ->
        ComplaintList(complaints = state.complaints, onAdd = onAddComplaint, onEdit = onEditComplaint)
      else ->
        MeasurementList(measurements = state.measurements, onAdd = onAddMeasurement, onEdit = onEditMeasurement)
    }
  }
}

/** Daftar keluhan yang terbaru di atas. Baris bisa diketuk untuk diubah. */
@Composable
private fun ComplaintList(complaints: List<ComplaintEntity>, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
  if (complaints.isEmpty()) {
    EmptyState(
      icon = Icons.Outlined.EditNote,
      message = stringResource(R.string.complaint_empty),
      actionText = stringResource(R.string.complaint_add),
      onAction = onAdd,
      modifier = Modifier.fillMaxSize(),
    )
  } else {
    Box(Modifier.fillMaxSize()) {
      LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Dimens.FabClearance)) {
        items(complaints, key = { it.id }) { complaint ->
          ListRow(
            icon = Icons.Outlined.EditNote,
            title = IdFormat.date(complaint.date),
            supporting = complaint.description,
            onClick = { onEdit(complaint.id) },
          )
        }
      }
      AddFab(
        text = stringResource(R.string.complaint_add),
        onClick = onAdd,
        modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.ScreenPadding),
      )
    }
  }
}

/** Daftar catatan kesehatan yang terbaru di atas. Baris bisa diketuk untuk diubah. */
@Composable
private fun MeasurementList(measurements: List<MeasurementEntity>, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
  if (measurements.isEmpty()) {
    EmptyState(
      icon = Icons.Outlined.MonitorHeart,
      message = stringResource(R.string.measurement_empty),
      actionText = stringResource(R.string.measurement_add),
      onAction = onAdd,
      modifier = Modifier.fillMaxSize(),
    )
  } else {
    Box(Modifier.fillMaxSize()) {
      LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Dimens.FabClearance)) {
        items(measurements, key = { it.id }) { measurement ->
          // Jenis, tanggal, lalu keterangan jika ada. Keterangan yang kosong dilewati.
          val lines = listOfNotNull(stringResource(measurement.type.labelRes()), IdFormat.date(measurement.date), measurement.note)
          ListRow(
            icon = measurement.type.icon(),
            title =
              stringResource(
                R.string.measurement_value_with_unit,
                MeasurementValues.format(measurement.type, measurement.value1, measurement.value2),
                stringResource(measurement.type.unitRes()),
              ),
            supporting = lines.joinToString("\n"),
            onClick = { onEdit(measurement.id) },
          )
        }
      }
      AddFab(
        text = stringResource(R.string.measurement_add),
        onClick = onAdd,
        modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.ScreenPadding),
      )
    }
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun NotesComplaintPreview() {
  TemanSehatTheme {
    NotesScreen(
      state =
        NotesUiState(
          loading = false,
          complaints =
            listOf(
              ComplaintEntity(1, LocalDate.of(2026, 11, 12), "Pusing sejak pagi, terutama saat berdiri.", Instant.EPOCH),
              ComplaintEntity(2, LocalDate.of(2026, 11, 9), "Kaki agak bengkak sore hari.", Instant.EPOCH),
            ),
        ),
      selectedTab = TAB_COMPLAINT,
      onTabSelect = {},
      onAddComplaint = {},
      onEditComplaint = {},
      onAddMeasurement = {},
      onEditMeasurement = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun NotesComplaintEmptyPreview() {
  TemanSehatTheme {
    NotesScreen(
      state = NotesUiState(loading = false),
      selectedTab = TAB_COMPLAINT,
      onTabSelect = {},
      onAddComplaint = {},
      onEditComplaint = {},
      onAddMeasurement = {},
      onEditMeasurement = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun NotesHealthPreview() {
  TemanSehatTheme {
    NotesScreen(
      state =
        NotesUiState(
          loading = false,
          measurements =
            listOf(
              MeasurementEntity(1, LocalDate.of(2026, 11, 12), MeasurementType.BLOOD_PRESSURE, 130.0, 85.0, "mmHg", "Diukur sebelum sarapan", Instant.EPOCH),
              MeasurementEntity(2, LocalDate.of(2026, 11, 10), MeasurementType.BLOOD_SUGAR, 110.0, null, "mg/dL", "Sebelum makan", Instant.EPOCH),
              MeasurementEntity(3, LocalDate.of(2026, 11, 5), MeasurementType.WEIGHT, 62.0, null, "kg", null, Instant.EPOCH),
            ),
        ),
      selectedTab = TAB_HEALTH,
      onTabSelect = {},
      onAddComplaint = {},
      onEditComplaint = {},
      onAddMeasurement = {},
      onEditMeasurement = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun NotesHealthEmptyPreview() {
  TemanSehatTheme {
    NotesScreen(
      state = NotesUiState(loading = false),
      selectedTab = TAB_HEALTH,
      onTabSelect = {},
      onAddComplaint = {},
      onEditComplaint = {},
      onAddMeasurement = {},
      onEditMeasurement = {},
    )
  }
}
