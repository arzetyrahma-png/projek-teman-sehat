package id.temansehat.app.ui.screen.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.domain.HistoryDay
import id.temansehat.app.domain.HistoryFilter
import id.temansehat.app.domain.HistoryItem
import id.temansehat.app.domain.MeasurementValues
import id.temansehat.app.ui.common.icon
import id.temansehat.app.ui.common.labelRes
import id.temansehat.app.ui.common.unitRes
import id.temansehat.app.ui.components.DoseStatusUi
import id.temansehat.app.ui.components.EmptyState
import id.temansehat.app.ui.components.ListRow
import id.temansehat.app.ui.components.SectionHeader
import id.temansehat.app.ui.components.StatusLabel
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Layar Riwayat: mengambil daftar dari ViewModel lalu menampilkan [HistoryScreen]. */
@Composable
fun HistoryRoute(onBack: () -> Unit, viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  HistoryScreen(state = state, onFilterSelected = viewModel::selectFilter, onBack = onBack)
}

/**
 * Riwayat pengobatan: pilihan saring di atas, lalu daftar per tanggal dengan yang terbaru di atas.
 * Baris Riwayat hanya dibaca dan tidak bisa diketuk.
 */
@Composable
fun HistoryScreen(state: HistoryUiState, onFilterSelected: (HistoryFilter) -> Unit, onBack: () -> Unit) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.history_title), onBack = onBack)
    FilterRow(selected = state.filter, onSelect = onFilterSelected)
    when {
      state.loading -> Unit
      state.days.isEmpty() ->
        Box(
          modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars),
          contentAlignment = Alignment.Center,
        ) {
          EmptyState(icon = Icons.Outlined.History, message = stringResource(R.string.history_empty))
        }
      else ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = WindowInsets.navigationBars.asPaddingValues()) {
          state.days.forEach { day -> dayItems(day, state.zone) }
        }
    }
  }
}

/** Satu tanggal: judul tanggal, lalu barisnya. */
private fun LazyListScope.dayItems(day: HistoryDay, zone: ZoneId) {
  item(key = "day-${day.date}") { SectionHeader(IdFormat.dayDate(day.date)) }
  items(day.items) { entry -> HistoryRow(entry = entry, zone = zone) }
}

/** Pilihan saring: Semua, Obat, Kontrol, Catatan. Chip yang dipilih diberi ikon centang. */
@Composable
private fun FilterRow(selected: HistoryFilter, onSelect: (HistoryFilter) -> Unit) {
  val checkIcon: @Composable () -> Unit = {
    Icon(
      imageVector = Icons.Outlined.Check,
      contentDescription = null,
      modifier = Modifier.size(FilterChipDefaults.IconSize),
    )
  }
  LazyRow(
    contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding),
    horizontalArrangement = Arrangement.spacedBy(Dimens.SmallGap),
  ) {
    items(HistoryFilter.entries) { filter ->
      val isSelected = filter == selected
      FilterChip(
        selected = isSelected,
        onClick = { onSelect(filter) },
        label = { Text(stringResource(filterLabel(filter))) },
        leadingIcon = if (isSelected) checkIcon else null,
        modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer),
      )
    }
  }
}

/** Label chip untuk tiap filter. */
private fun filterLabel(filter: HistoryFilter): Int =
  when (filter) {
    HistoryFilter.ALL -> R.string.history_filter_all
    HistoryFilter.MEDICINE -> R.string.history_filter_medicine
    HistoryFilter.CHECKUP -> R.string.history_filter_checkup
    HistoryFilter.NOTES -> R.string.history_filter_notes
  }

/** Satu baris Riwayat sesuai jenisnya. Semua redup dan tidak bisa diketuk. */
@Composable
private fun HistoryRow(entry: HistoryItem, zone: ZoneId) {
  when (entry) {
    is HistoryItem.Dose -> DoseRow(log = entry.log, zone = zone)
    is HistoryItem.Checkup ->
      ListRow(
        icon = Icons.Outlined.EventAvailable,
        title = stringResource(R.string.history_checkup, entry.checkup.clinic),
        supporting = entry.checkup.doctorName,
        muted = true,
      )
    is HistoryItem.Complaint ->
      ListRow(
        icon = Icons.Outlined.EditNote,
        title = stringResource(R.string.history_complaint),
        supporting = entry.complaint.description,
        muted = true,
      )
    is HistoryItem.Measurement -> MeasurementRow(measurement = entry.measurement)
  }
}

/** Baris obat: jadwal, jam konfirmasi jika sudah diminum, dan label status. */
@Composable
private fun DoseRow(log: DoseLogEntity, zone: ZoneId) {
  val taken = log.status == DoseStatus.TAKEN
  val confirmedAt = log.confirmedAt
  val supporting =
    if (taken && confirmedAt != null) {
      stringResource(
        R.string.history_scheduled_confirmed,
        IdFormat.time(log.scheduledTime),
        IdFormat.time(IdFormat.localTime(confirmedAt, zone)),
      )
    } else {
      stringResource(R.string.history_scheduled, IdFormat.time(log.scheduledTime))
    }
  ListRow(
    icon = Icons.Outlined.Medication,
    title = log.medicineName,
    supporting = supporting,
    muted = true,
    below = { StatusLabel(if (taken) DoseStatusUi.Taken else DoseStatusUi.Pending) },
  )
}

/** Baris catatan kesehatan: jenis pengukuran sebagai judul, nilai dengan satuan sebagai keterangan. */
@Composable
private fun MeasurementRow(measurement: MeasurementEntity) {
  val value = MeasurementValues.format(measurement.type, measurement.value1, measurement.value2)
  ListRow(
    icon = measurement.type.icon(),
    // Seperti desain: "Berat badan 62 kg", dengan keterangan "Catatan kesehatan".
    title =
      stringResource(
        R.string.history_measurement_title,
        stringResource(measurement.type.labelRes()),
        stringResource(R.string.measurement_value_with_unit, value, stringResource(measurement.type.unitRes())),
      ),
    supporting = stringResource(R.string.history_measurement),
    muted = true,
  )
}

private val PreviewZone: ZoneId = ZoneId.of("Asia/Jakarta")

private fun previewDays(): List<HistoryDay> {
  val day = LocalDate.of(2026, 11, 12)
  val earlier = LocalDate.of(2026, 11, 5)
  return listOf(
    HistoryDay(
      date = day,
      items =
        listOf(
          HistoryItem.Dose(
            DoseLogEntity(
              id = 1,
              medicineId = 1,
              date = day,
              scheduledTime = LocalTime.of(7, 0),
              medicineName = "Amlodipin 5 mg",
              dose = "1 tablet",
              usageRule = "Sesudah makan",
              status = DoseStatus.TAKEN,
              confirmedAt = Instant.parse("2026-11-12T00:05:00Z"),
            ),
          ),
          HistoryItem.Dose(
            DoseLogEntity(
              id = 2,
              medicineId = 2,
              date = day,
              scheduledTime = LocalTime.of(7, 0),
              medicineName = "Metformin 500 mg",
              dose = "1 tablet",
              usageRule = "Sesudah makan",
              status = DoseStatus.PENDING,
              confirmedAt = null,
            ),
          ),
          HistoryItem.Complaint(
            ComplaintEntity(id = 1, date = day, description = "Pusing sejak pagi, terutama saat berdiri.", createdAt = Instant.EPOCH),
          ),
        ),
    ),
    HistoryDay(
      date = earlier,
      items =
        listOf(
          HistoryItem.Checkup(
            CheckupEntity(id = 1, date = earlier, clinic = "Poli Penyakit Dalam", doctorName = "dr. Rina", note = null, createdAt = Instant.EPOCH),
          ),
          HistoryItem.Measurement(
            MeasurementEntity(
              id = 1,
              date = earlier,
              type = MeasurementType.WEIGHT,
              value1 = 62.0,
              value2 = null,
              unit = "kg",
              note = null,
              createdAt = Instant.EPOCH,
            ),
          ),
        ),
    ),
  )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HistoryFilledPreview() {
  TemanSehatTheme {
    HistoryScreen(
      state = HistoryUiState(loading = false, filter = HistoryFilter.ALL, days = previewDays(), zone = PreviewZone),
      onFilterSelected = {},
      onBack = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HistoryEmptyPreview() {
  TemanSehatTheme {
    HistoryScreen(
      state = HistoryUiState(loading = false, filter = HistoryFilter.ALL, days = emptyList(), zone = PreviewZone),
      onFilterSelected = {},
      onBack = {},
    )
  }
}
