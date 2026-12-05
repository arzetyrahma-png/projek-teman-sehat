package id.temansehat.app.ui.screen.checkup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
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
import id.temansehat.app.ui.components.AddFab
import id.temansehat.app.ui.components.EmptyState
import id.temansehat.app.ui.components.ListRow
import id.temansehat.app.ui.components.SectionHeader
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant
import java.time.LocalDate

/** Layar Kontrol: mengambil data dari ViewModel lalu menampilkan [CheckupListScreen]. */
@Composable
fun CheckupListRoute(onAdd: () -> Unit, onEdit: (Long) -> Unit, viewModel: CheckupListViewModel = viewModel(factory = CheckupListViewModel.Factory)) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  CheckupListScreen(state = state, onAdd = onAdd, onEdit = onEdit)
}

/**
 * Daftar jadwal kontrol. Jadwal "Akan datang" bisa diketuk untuk diubah.
 * Jadwal "Sudah lewat" hanya dibaca (docs/ui-brief.md, layar Kontrol).
 */
@Composable
fun CheckupListScreen(state: CheckupListUiState, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.checkup_title))
    when {
      state.loading -> Unit
      state.isEmpty ->
        EmptyState(
          icon = Icons.Outlined.EventAvailable,
          message = stringResource(R.string.checkup_empty),
          actionText = stringResource(R.string.checkup_add_title),
          onAction = onAdd,
          modifier = Modifier.fillMaxSize(),
        )
      else ->
        Box(Modifier.fillMaxSize()) {
          LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Dimens.FabClearance)) {
            if (state.upcoming.isNotEmpty()) {
              item(key = "upcoming") { SectionHeader(stringResource(R.string.checkup_upcoming)) }
              items(state.upcoming, key = { "u${it.id}" }) { checkup ->
                ListRow(
                  icon = Icons.Outlined.EventAvailable,
                  title = IdFormat.date(checkup.date),
                  supporting = checkup.summary(),
                  onClick = { onEdit(checkup.id) },
                )
              }
            }
            if (state.past.isNotEmpty()) {
              item(key = "past") { SectionHeader(stringResource(R.string.checkup_past)) }
              items(state.past, key = { "p${it.id}" }) { checkup ->
                ListRow(icon = Icons.Outlined.CalendarToday, title = IdFormat.date(checkup.date), supporting = checkup.summary())
              }
            }
          }
          AddFab(
            text = stringResource(R.string.checkup_add_title),
            onClick = onAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.ScreenPadding),
          )
        }
    }
  }
}

/** "Poli Penyakit Dalam · dr. Rina · Bawa hasil laboratorium." Bagian yang kosong dilewati. */
@Composable
private fun CheckupEntity.summary(): String =
  listOfNotNull(clinic, doctorName, note).reduceOrNull { acc, part -> stringResource(R.string.separator_dot, acc, part) }.orEmpty()

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CheckupListPreview() {
  val today = LocalDate.of(2026, 11, 12)
  TemanSehatTheme {
    CheckupListScreen(
      state =
        CheckupListUiState(
          loading = false,
          upcoming = listOf(CheckupEntity(1, today.plusDays(21), "Poli Penyakit Dalam", null, "Bawa hasil laboratorium", Instant.EPOCH)),
          past = listOf(CheckupEntity(2, today.minusDays(7), "Poli Penyakit Dalam", "dr. Rina", null, Instant.EPOCH)),
        ),
      onAdd = {},
      onEdit = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CheckupListEmptyPreview() {
  TemanSehatTheme { CheckupListScreen(state = CheckupListUiState(loading = false), onAdd = {}, onEdit = {}) }
}
