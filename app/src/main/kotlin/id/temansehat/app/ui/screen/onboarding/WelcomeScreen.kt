package id.temansehat.app.ui.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.R
import id.temansehat.app.ui.components.cornerGlow
import id.temansehat.app.ui.components.InfoBox
import id.temansehat.app.ui.components.PrimaryButton
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/** Layar pembuka: perkenalan singkat dan catatan bahwa aplikasi tidak menggantikan dokter. */
@Composable
fun WelcomeRoute(onStart: () -> Unit) {
  WelcomeScreen(onStart = onStart)
}

/** Tampilan layar pembuka. Tombol Mulai selalu terlihat di bagian bawah. */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
  Column(Modifier.fillMaxSize().cornerGlow().windowInsetsPadding(WindowInsets.statusBars)) {
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
    ) {
      Box(
        modifier = Modifier.size(72.dp).background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.MonitorHeart,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(40.dp),
        )
      }
      Spacer(Modifier.height(Dimens.SectionGap))
      Text(
        text = stringResource(R.string.welcome_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { heading() },
      )
      Spacer(Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.welcome_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(Dimens.SectionGap))
      InfoBox(text = stringResource(R.string.disclaimer))
    }
    Column(
      modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
    ) {
      PrimaryButton(text = stringResource(R.string.welcome_start), onClick = onStart)
    }
  }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun WelcomeScreenPreview() {
  TemanSehatTheme {
    WelcomeScreen(onStart = {})
  }
}
