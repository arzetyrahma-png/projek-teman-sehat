package id.temansehat.app.ui.screen.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.data.db.PatientEntity
import id.temansehat.app.data.db.PatientType
import id.temansehat.app.ui.components.ListRow
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.Instant

/** Layar Lainnya: mengambil profil dari ViewModel lalu menampilkan [MoreScreen]. */
@Composable
fun MoreRoute(
  onOpenHistory: () -> Unit,
  onOpenHospital: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenReminders: () -> Unit,
  onOpenBackup: () -> Unit,
  viewModel: MoreViewModel = viewModel(factory = MoreViewModel.Factory),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  MoreScreen(
    state = state,
    onOpenHistory = onOpenHistory,
    onOpenHospital = onOpenHospital,
    onOpenProfile = onOpenProfile,
    onOpenReminders = onOpenReminders,
    onOpenBackup = onOpenBackup,
  )
}

/**
 * Menu Lainnya. Kartu profil di atas hanya tampil jika profil sudah ada, lalu lima baris menu.
 * Layar ini adalah tab, jadi bagian bawahnya sudah diatur oleh bilah navigasi.
 */
@Composable
fun MoreScreen(
  state: MoreUiState,
  onOpenHistory: () -> Unit,
  onOpenHospital: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenReminders: () -> Unit,
  onOpenBackup: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.more_title))
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
      state.profile?.let { profile ->
        ProfileCard(
          profile = profile,
          onClick = onOpenProfile,
          modifier = Modifier.padding(start = Dimens.ScreenPadding, top = Dimens.SmallGap, end = Dimens.ScreenPadding),
        )
        Spacer(Modifier.height(Dimens.SectionGap))
      }
      ListRow(
        icon = Icons.Outlined.History,
        title = stringResource(R.string.more_history),
        supporting = stringResource(R.string.more_history_sub),
        onClick = onOpenHistory,
      )
      ListRow(
        icon = Icons.Outlined.LocalHospital,
        title = stringResource(R.string.more_hospital),
        supporting = stringResource(R.string.more_hospital_sub),
        onClick = onOpenHospital,
      )
      ListRow(
        icon = Icons.Outlined.Person,
        title = stringResource(R.string.more_profile),
        supporting = stringResource(R.string.more_profile_sub),
        onClick = onOpenProfile,
      )
      ListRow(
        icon = Icons.Outlined.Notifications,
        title = stringResource(R.string.more_reminders),
        supporting = stringResource(R.string.more_reminders_sub),
        onClick = onOpenReminders,
      )
      ListRow(
        icon = Icons.Outlined.Backup,
        title = stringResource(R.string.more_backup),
        supporting = stringResource(R.string.more_backup_sub),
        onClick = onOpenBackup,
      )
    }
  }
}

/** Kartu profil: inisial nama, nama, dan jenis pasien. Diketuk untuk membuka Profil. */
@Composable
private fun ProfileCard(profile: PatientEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .background(scheme.primaryContainer)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(20.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(56.dp).background(scheme.primary, CircleShape).clearAndSetSemantics {},
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = profile.name.take(1).uppercase(),
        style = MaterialTheme.typography.titleLarge,
        color = scheme.onPrimary,
      )
    }
    Spacer(Modifier.width(16.dp))
    Column {
      Text(text = profile.name, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
      Text(
        text = stringResource(patientTypeLabel(profile.patientType)),
        style = MaterialTheme.typography.bodyMedium,
        color = scheme.onSurfaceVariant,
      )
    }
  }
}

/** Label jenis pasien di kartu profil. */
private fun patientTypeLabel(type: PatientType): Int =
  when (type) {
    PatientType.BPJS -> R.string.patient_type_bpjs
    PatientType.UMUM -> R.string.patient_type_umum
  }

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MorePreview() {
  TemanSehatTheme {
    MoreScreen(
      state = MoreUiState(profile = PatientEntity(name = "Maria Tambunan", phone = null, patientType = PatientType.BPJS, registeredAt = Instant.EPOCH)),
      onOpenHistory = {},
      onOpenHospital = {},
      onOpenProfile = {},
      onOpenReminders = {},
      onOpenBackup = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun MoreWithoutProfilePreview() {
  TemanSehatTheme {
    MoreScreen(
      state = MoreUiState(profile = null),
      onOpenHistory = {},
      onOpenHospital = {},
      onOpenProfile = {},
      onOpenReminders = {},
      onOpenBackup = {},
    )
  }
}
