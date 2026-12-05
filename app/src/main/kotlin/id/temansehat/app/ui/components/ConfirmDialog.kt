package id.temansehat.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.R
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Dialog konfirmasi dengan judul, penjelasan apa yang hilang, tombol aksi, dan tombol Batal.
 * [destructive] membuat tombol aksi berwarna merah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
  title: String,
  body: String,
  confirmText: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  destructive: Boolean = true,
) {
  BasicAlertDialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = Modifier.widthIn(min = 280.dp, max = 560.dp),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.padding(24.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        Text(
          text = body,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(text = confirmText, onClick = onConfirm, destructive = destructive)
        Spacer(Modifier.height(8.dp))
        TsTextButton(
          text = stringResource(R.string.action_cancel),
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmDialogPreview() {
  TemanSehatTheme {
    ConfirmDialog(
      title = "Hapus obat ini?",
      body = "Pengingat untuk obat ini akan berhenti. Riwayatnya ikut terhapus dan tidak bisa dikembalikan.",
      confirmText = "Hapus obat",
      onConfirm = {},
      onDismiss = {},
    )
  }
}
