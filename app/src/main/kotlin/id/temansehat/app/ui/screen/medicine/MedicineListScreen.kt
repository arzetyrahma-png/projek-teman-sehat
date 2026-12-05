package id.temansehat.app.ui.screen.medicine

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Medication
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
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import id.temansehat.app.data.db.dao.MedicineWithTimes
import id.temansehat.app.ui.common.doseDetail
import id.temansehat.app.ui.components.AddFab
import id.temansehat.app.ui.components.EmptyState
import id.temansehat.app.ui.components.ListRow
import id.temansehat.app.ui.components.SectionHeader
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Layar Obat: mengambil data dari ViewModel lalu menampilkan [MedicineListScreen]. */
@Composable
fun MedicineListRoute(onAdd: () -> Unit, onEdit: (Long) -> Unit, viewModel: MedicineListViewModel = viewModel(factory = MedicineListViewModel.Factory)) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  MedicineListScreen(state = state, onAdd = onAdd, onEdit = onEdit)
}

/**
 * Daftar obat. Obat yang masih dijadwalkan bisa diketuk untuk diubah.
 * Obat yang sudah selesai ada di bagian "Sudah selesai" dan hanya bisa dihapus dari formulirnya.
 */
@Composable
fun MedicineListScreen(state: MedicineListUiState, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.medicine_title))
    when {
      state.loading -> Unit
      state.isEmpty ->
        EmptyState(
          icon = Icons.Outlined.Medication,
          message = stringResource(R.string.medicine_empty),
          actionText = stringResource(R.string.medicine_add_title),
          onAction = onAdd,
          modifier = Modifier.fillMaxSize(),
        )
      else ->
        Box(Modifier.fillMaxSize()) {
          LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Dimens.FabClearance)) {
            items(state.active, key = { "a${it.medicine.id}" }) { medicine ->
              MedicineRow(medicine = medicine, muted = false, onEdit = onEdit)
            }
            if (state.finished.isNotEmpty()) {
              item(key = "finished") { SectionHeader(stringResource(R.string.medicine_finished_section)) }
              items(state.finished, key = { "f${it.medicine.id}" }) { medicine ->
                MedicineRow(medicine = medicine, muted = true, onEdit = onEdit)
              }
            }
          }
          AddFab(
            text = stringResource(R.string.medicine_add_title),
            onClick = onAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.ScreenPadding),
          )
        }
    }
  }
}

/** Satu baris obat: "1 tablet, sesudah makan · 07.00 dan 19.00". */
@Composable
private fun MedicineRow(medicine: MedicineWithTimes, muted: Boolean, onEdit: (Long) -> Unit) {
  val detail = doseDetail(medicine.medicine.dose, medicine.medicine.usageRule)
  val times = formatTimes(medicine.sortedTimes.map { IdFormat.time(it) }) { first, last -> stringResource(R.string.list_and, first, last) }
  ListRow(
    icon = Icons.Outlined.Medication,
    title = medicine.medicine.name,
    supporting = stringResource(R.string.separator_dot, detail, times),
    onClick = { onEdit(medicine.medicine.id) },
    muted = muted,
  )
}

/**
 * Menggabungkan jam minum menjadi satu kalimat Bahasa Indonesia.
 * Satu jam: "07.00". Dua jam: "07.00 dan 19.00". Lebih dari dua: jam sebelumnya dipisah koma,
 * lalu [and] untuk jam terakhir, misalnya "07.00, 13.00 dan 19.00".
 * Fungsi ini inline supaya [and] boleh memanggil stringResource di layar.
 */
internal inline fun formatTimes(times: List<String>, and: (String, String) -> String): String =
  when (times.size) {
    0 -> ""
    1 -> times[0]
    else -> and(times.dropLast(1).joinToString(", "), times.last())
  }

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MedicineListPreview() {
  val start = LocalDate.of(2026, 11, 12)
  TemanSehatTheme {
    MedicineListScreen(
      state =
        MedicineListUiState(
          loading = false,
          active =
            listOf(
              medicineWithTimes(1, "Amlodipin 5 mg", "1 tablet", "sesudah makan", start, null, LocalTime.of(7, 0)),
              medicineWithTimes(2, "Metformin 500 mg", "1 tablet", "sesudah makan", start, null, LocalTime.of(7, 0), LocalTime.of(19, 0)),
              medicineWithTimes(3, "Vitamin B1", "1 tablet", null, start, null, LocalTime.of(7, 0), LocalTime.of(13, 0), LocalTime.of(19, 0)),
            ),
          finished =
            listOf(
              medicineWithTimes(4, "Amoksisilin 500 mg", "1 kapsul", "sesudah makan", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 7), LocalTime.of(8, 0)),
            ),
        ),
      onAdd = {},
      onEdit = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MedicineListEmptyPreview() {
  TemanSehatTheme { MedicineListScreen(state = MedicineListUiState(loading = false), onAdd = {}, onEdit = {}) }
}

/** Data obat contoh untuk pratinjau. */
private fun medicineWithTimes(
  id: Long,
  name: String,
  dose: String,
  usageRule: String?,
  startDate: LocalDate,
  endDate: LocalDate?,
  vararg times: LocalTime,
): MedicineWithTimes {
  val medicine =
    MedicineEntity(
      id = id,
      name = name,
      dose = dose,
      usageRule = usageRule,
      startDate = startDate,
      endDate = endDate,
      createdAt = Instant.EPOCH,
      updatedAt = Instant.EPOCH,
      ledgerThrough = LocalDateTime.of(startDate, LocalTime.MIDNIGHT),
    )
  return MedicineWithTimes(medicine, times.map { MedicineTimeEntity(medicineId = id, time = it) })
}
