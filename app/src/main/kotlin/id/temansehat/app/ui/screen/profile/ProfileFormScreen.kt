package id.temansehat.app.ui.screen.profile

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.data.db.PatientType
import id.temansehat.app.domain.FieldError
import id.temansehat.app.ui.common.CollectEvents
import id.temansehat.app.ui.common.FormEvent
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.common.messageRes
import id.temansehat.app.ui.components.ChoiceField
import id.temansehat.app.ui.components.LabeledTextField
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Formulir profil pasien. [onboarding] true saat profil dibuat pertama kali setelah Selamat datang,
 * false saat profil diubah dari menu Lainnya.
 */
@Composable
fun ProfileFormRoute(
  onboarding: Boolean,
  onDone: () -> Unit,
  viewModel: ProfileFormViewModel = viewModel(factory = ProfileFormViewModel.factory(onboarding)),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbar = LocalAppSnackbar.current
  // Teks diambil di sini, bukan lewat LocalContext di dalam lambda, karena lint melarang cara itu.
  val savedText = stringResource(R.string.msg_profile_saved)
  val saveFailedText = stringResource(R.string.msg_save_failed)
  CollectEvents(viewModel.events) { event ->
    when (event) {
      is FormEvent.Done -> {
        // Satu-satunya pesan formulir ini adalah profil tersimpan. Saat perkenalan tidak ada pesan.
        if (!onboarding) snackbar.show(savedText)
        onDone()
      }
      FormEvent.SaveFailed -> snackbar.show(saveFailedText)
    }
  }
  ProfileFormScreen(
    state = state,
    onboarding = onboarding,
    onBack = if (onboarding) null else onDone,
    onNameChange = viewModel::onNameChange,
    onTypeChange = viewModel::onTypeChange,
    onPhoneChange = viewModel::onPhoneChange,
    onSave = viewModel::onSave,
  )
}

/**
 * Tampilan formulir profil. Saat perkenalan judulnya Buat profil dan tanpa tombol kembali.
 * Isian tidak tampil selama data profil masih dimuat.
 */
@Composable
fun ProfileFormScreen(
  state: ProfileFormUiState,
  onboarding: Boolean,
  onBack: (() -> Unit)?,
  onNameChange: (String) -> Unit,
  onTypeChange: (PatientType) -> Unit,
  onPhoneChange: (String) -> Unit,
  onSave: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(if (onboarding) R.string.profile_create_title else R.string.profile_title), onBack = onBack)
    if (state.loading) return@Column
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap),
    ) {
      if (onboarding) {
        Text(
          text = stringResource(R.string.profile_create_body),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      LabeledTextField(
        label = stringResource(R.string.profile_name_label),
        value = state.name,
        onValueChange = onNameChange,
        placeholder = stringResource(R.string.profile_name_placeholder),
        helper = stringResource(R.string.profile_name_helper),
        error = state.nameError?.let { stringResource(it.messageRes()) },
      )
      ChoiceField(
        label = stringResource(R.string.profile_type_label),
        options =
          listOf(
            PatientType.BPJS to stringResource(R.string.patient_type_bpjs),
            PatientType.UMUM to stringResource(R.string.patient_type_umum),
          ),
        selected = state.patientType,
        onSelect = onTypeChange,
        error = state.typeError?.let { stringResource(it.messageRes()) },
      )
      LabeledTextField(
        label = stringResource(R.string.profile_phone_label),
        value = state.phone,
        onValueChange = onPhoneChange,
        placeholder = stringResource(R.string.profile_phone_placeholder),
        helper = stringResource(R.string.profile_phone_helper),
        optional = true,
        keyboardType = KeyboardType.Phone,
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
      PrimaryButton(text = stringResource(R.string.profile_save), onClick = onSave, enabled = !state.saving)
    }
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ProfileFormCreatePreview() {
  TemanSehatTheme {
    ProfileFormScreen(
      state = ProfileFormUiState(nameError = FieldError.REQUIRED, typeError = FieldError.REQUIRED),
      onboarding = true,
      onBack = null,
      onNameChange = {},
      onTypeChange = {},
      onPhoneChange = {},
      onSave = {},
    )
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun ProfileFormEditPreview() {
  TemanSehatTheme {
    ProfileFormScreen(
      state = ProfileFormUiState(name = "Maria Tambunan", patientType = PatientType.BPJS, phone = "081234567890"),
      onboarding = false,
      onBack = {},
      onNameChange = {},
      onTypeChange = {},
      onPhoneChange = {},
      onSave = {},
    )
  }
}
