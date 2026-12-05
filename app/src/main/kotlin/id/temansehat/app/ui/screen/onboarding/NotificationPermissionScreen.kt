package id.temansehat.app.ui.screen.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import id.temansehat.app.R
import id.temansehat.app.ui.components.cornerGlow
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.components.SecondaryButton
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Layar izin notifikasi. Di Android 13 ke atas, tombol Izinkan meminta izin dari sistem.
 * Di versi lebih lama, izin sudah diberikan sejak awal, jadi langsung lanjut.
 */
@Composable
fun NotificationPermissionRoute(onDone: () -> Unit) {
  val context = LocalContext.current
  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
      // Diizinkan atau tidak, aplikasi tetap lanjut. Pengingat hanya tidak tampil jika ditolak.
      onDone()
    }
  NotificationPermissionScreen(
    onAllow = {
      val needsRequest =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
      if (needsRequest) {
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        onDone()
      }
    },
    onSkip = onDone,
  )
}

/** Tampilan layar izin notifikasi dengan contoh notifikasi dan dua tombol di bagian bawah. */
@Composable
fun NotificationPermissionScreen(onAllow: () -> Unit, onSkip: () -> Unit) {
  Column(Modifier.fillMaxSize().cornerGlow().windowInsetsPadding(WindowInsets.statusBars)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
    ) {
      Box(
        modifier = Modifier.size(88.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.NotificationsActive,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(40.dp),
        )
      }
      Spacer(Modifier.height(Dimens.SectionGap))
      Text(
        text = stringResource(R.string.permission_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { heading() },
      )
      Spacer(Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.permission_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(Dimens.SectionGap))
      SampleNotificationCard()
    }
    Column(
      modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
    ) {
      PrimaryButton(text = stringResource(R.string.permission_allow), onClick = onAllow)
      Spacer(Modifier.height(12.dp))
      SecondaryButton(text = stringResource(R.string.permission_skip), onClick = onSkip)
    }
  }
}

/** Contoh kartu notifikasi pengingat obat, supaya pengguna tahu seperti apa pengingatnya nanti. */
@Composable
private fun SampleNotificationCard() {
  OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
    Column(Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.MonitorHeart,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.separator_dot, stringResource(R.string.app_name), stringResource(R.string.permission_preview_time)),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.notif_dose_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.notif_dose_body, stringResource(R.string.permission_preview_dose)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun NotificationPermissionScreenPreview() {
  TemanSehatTheme {
    NotificationPermissionScreen(onAllow = {}, onSkip = {})
  }
}
