package id.temansehat.app.ui.screen.hospital

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import id.temansehat.app.R
import id.temansehat.app.reminder.startActivityOrFallback
import id.temansehat.app.ui.common.LocalAppSnackbar
import id.temansehat.app.ui.components.IconCircle
import id.temansehat.app.ui.components.InfoBox
import id.temansehat.app.ui.components.SecondaryButton
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Layar Informasi rumah sakit. Tidak butuh ViewModel karena isinya tetap.
 * Tautan jadwal dokter dicek dulu: jika tidak ada internet, muncul pesan dan tautan tidak dibuka.
 */
@Composable
fun HospitalRoute(onBack: () -> Unit) {
  val context = LocalContext.current
  val snackbar = LocalAppSnackbar.current
  val url = stringResource(R.string.hospital_url)
  val offlineMessage = stringResource(R.string.hospital_offline)
  val noBrowserMessage = stringResource(R.string.hospital_no_browser)
  HospitalScreen(
    onBack = onBack,
    onOpenSchedule = {
      if (!context.hasInternet()) {
        snackbar.show(offlineMessage)
      } else if (!context.startActivityOrFallback(Intent(Intent.ACTION_VIEW, url.toUri()), null)) {
        snackbar.show(noBrowserMessage)
      }
    },
  )
}

/** Isinya rumah sakit: nama, catatan, tombol jadwal dokter, lalu alamat, telepon, dan layanan. */
@Composable
fun HospitalScreen(onBack: () -> Unit, onOpenSchedule: () -> Unit) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.hospital_title), onBack = onBack)
    Column(
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = Dimens.ScreenPadding)
        .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconCircle(icon = Icons.Outlined.LocalHospital, size = 72.dp)
        Spacer(Modifier.width(16.dp))
        Text(
          text = stringResource(R.string.hospital_name),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(Modifier.height(Dimens.SectionGap))
      InfoBox(text = stringResource(R.string.hospital_note))
      Spacer(Modifier.height(Dimens.SectionGap))
      SecondaryButton(text = stringResource(R.string.hospital_schedule_link), onClick = onOpenSchedule)
      Spacer(Modifier.height(Dimens.SectionGap))
      HospitalInfo(
        title = stringResource(R.string.hospital_address_title),
        value = stringResource(R.string.hospital_address_value),
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      HospitalInfo(
        title = stringResource(R.string.hospital_phone_title),
        value = stringResource(R.string.hospital_phone_value),
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      HospitalInfo(
        title = stringResource(R.string.hospital_services_title),
        value = stringResource(R.string.hospital_services_value),
      )
    }
  }
}

/** Satu butir informasi: judul, isi, dan sumber beserta tanggal pembaruannya. */
@Composable
private fun HospitalInfo(title: String, value: String) {
  val footer =
    stringResource(
      R.string.hospital_source,
      stringResource(R.string.hospital_source_name),
      stringResource(R.string.hospital_updated_placeholder),
    )
  Column(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
    Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(4.dp))
    Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(8.dp))
    Text(text = footer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

/** Ada jaringan aktif yang punya akses internet. Tidak mengecek apakah situs itu bisa dibuka. */
private fun Context.hasInternet(): Boolean {
  val manager = getSystemService(ConnectivityManager::class.java) ?: return false
  val network = manager.activeNetwork ?: return false
  return manager.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HospitalPreview() {
  TemanSehatTheme {
    HospitalScreen(onBack = {}, onOpenSchedule = {})
  }
}
