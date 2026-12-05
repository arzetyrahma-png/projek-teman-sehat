package id.temansehat.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.R
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Kartu satu dosis: jam, nama obat, dan aturan pakai. Tombol konfirmasi hanya muncul
 * saat [status] belum dikonfirmasi dan [onConfirm] diberikan.
 */
@Composable
fun DoseCard(
  time: String,
  name: String,
  detail: String,
  modifier: Modifier = Modifier,
  status: DoseStatusUi? = null,
  onConfirm: (() -> Unit)? = null,
) {
  val scheme = MaterialTheme.colorScheme
  val typography = MaterialTheme.typography
  // Nama obat dibuat lebih besar dari titleMedium, dengan ukuran dari headlineSmall agar tetap dari skala teks.
  val nameStyle =
    typography.titleMedium.copy(
      fontSize = typography.headlineSmall.fontSize,
      lineHeight = typography.headlineSmall.lineHeight,
    )

  OutlinedCard(
    modifier = modifier.fillMaxWidth(),
    border = BorderStroke(1.dp, scheme.outline),
    colors = CardDefaults.outlinedCardColors(containerColor = scheme.surface),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = time,
          style = typography.displaySmall,
          color = if (status == DoseStatusUi.Taken) scheme.onSurfaceVariant else scheme.primary,
        )
        if (status != null) {
          StatusLabel(status = status)
        }
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = name,
        style = nameStyle,
        color = scheme.onSurface,
      )
      Text(
        text = detail,
        style = typography.bodyLarge,
        color = scheme.onSurfaceVariant,
      )
      if (status == DoseStatusUi.Pending && onConfirm != null) {
        Spacer(Modifier.height(16.dp))
        PrimaryButton(text = stringResource(R.string.dose_confirm), onClick = onConfirm)
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun DoseCardPendingPreview() {
  TemanSehatTheme {
    DoseCard(
      time = "07.00",
      name = "Metformin 500 mg",
      detail = "1 tablet, sesudah makan",
      status = DoseStatusUi.Pending,
      onConfirm = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun DoseCardTakenPreview() {
  TemanSehatTheme {
    DoseCard(
      time = "07.00",
      name = "Amlodipin 5 mg",
      detail = "1 tablet, sesudah makan",
      status = DoseStatusUi.Taken,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun DoseCardUpcomingPreview() {
  TemanSehatTheme {
    DoseCard(
      time = "19.00",
      name = "Metformin 500 mg",
      detail = "1 tablet, sesudah makan",
    )
  }
}
