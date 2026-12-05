package id.temansehat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Kotak keterangan dengan ikon dan teks, misalnya catatan bahwa aplikasi tidak menggantikan saran dokter.
 */
@Composable
fun InfoBox(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Outlined.Info) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
        .padding(20.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(28.dp),
    )
    Spacer(Modifier.width(16.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun InfoBoxPreview() {
  TemanSehatTheme {
    InfoBox(
      text = "Catatan di aplikasi ini milik Anda sendiri. Aplikasi ini tidak menggantikan saran dokter, resep, atau rekam medis rumah sakit.",
    )
  }
}
