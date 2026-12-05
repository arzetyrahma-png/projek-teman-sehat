package id.temansehat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Tampilan saat daftar masih kosong: ikon, satu atau dua kalimat, dan tombol tambah jika [onAction] diberikan.
 */
@Composable
fun EmptyState(
  icon: ImageVector,
  message: String,
  modifier: Modifier = Modifier,
  actionText: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier
          .size(88.dp)
          .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(40.dp),
      )
    }
    Spacer(Modifier.height(16.dp))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionText != null && onAction != null) {
      Spacer(Modifier.height(16.dp))
      Button(
        onClick = onAction,
        modifier = Modifier.heightIn(min = Dimens.ButtonHeight),
        shape = MaterialTheme.shapes.small,
      ) {
        Text(actionText)
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
  TemanSehatTheme {
    EmptyState(
      icon = Icons.Outlined.Info,
      message = "Belum ada obat di sini. Tambahkan obat pertama Anda supaya kami bisa mengingatkan.",
      actionText = "Tambah obat",
      onAction = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStateWithoutActionPreview() {
  TemanSehatTheme {
    EmptyState(
      icon = Icons.Outlined.Info,
      message = "Riwayat masih kosong. Catatan minum obat dan kontrol Anda akan muncul di sini.",
    )
  }
}
