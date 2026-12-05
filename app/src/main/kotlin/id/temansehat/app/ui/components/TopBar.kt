package id.temansehat.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Bilah judul layar, bukan TopAppBar Material. Isi [onBack] untuk menampilkan tombol kembali.
 */
@Composable
fun TsTopBar(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(start = Dimens.ScreenPadding, top = 16.dp, end = Dimens.ScreenPadding, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (onBack != null) {
      IconButton(onClick = onBack, modifier = Modifier.size(Dimens.MinTouchTarget)) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
          contentDescription = stringResource(R.string.action_back),
        )
      }
      Spacer(Modifier.width(8.dp))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.semantics { heading() },
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun TsTopBarPreview() {
  TemanSehatTheme {
    TsTopBar(title = "Tambah obat", onBack = {})
  }
}

@Preview(showBackground = true)
@Composable
private fun TsTopBarWithoutBackPreview() {
  TemanSehatTheme {
    TsTopBar(title = "Obat")
  }
}
