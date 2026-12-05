package id.temansehat.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.R
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.LocalStatusColors
import id.temansehat.app.ui.theme.TemanSehatTheme

/** Status satu dosis obat di layar: sudah diminum atau belum dikonfirmasi. */
enum class DoseStatusUi { Taken, Pending }

/**
 * Label status dosis berupa ikon dan teks di atas latar berwarna. Tidak bisa diketuk.
 */
@Composable
fun StatusLabel(status: DoseStatusUi, modifier: Modifier = Modifier) {
  val colors = LocalStatusColors.current
  val taken = status == DoseStatusUi.Taken
  val contentColor = if (taken) colors.successContent else colors.warningContent
  val containerColor = if (taken) colors.successContainer else colors.warningContainer

  Row(
    modifier =
      modifier
        .background(containerColor, RoundedCornerShape(8.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (taken) Icons.Outlined.Check else Icons.Outlined.Alarm,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = stringResource(if (taken) R.string.dose_status_taken else R.string.dose_status_pending),
      style = MaterialTheme.typography.labelMedium,
      color = contentColor,
    )
  }
}

/**
 * Kotak pemberitahuan status pengingat. [positive] memakai warna hijau, selain itu kuning.
 * [actionText] dan [onAction] menampilkan tombol di bawah isi.
 */
@Composable
fun StatusBanner(
  title: String,
  body: String,
  positive: Boolean,
  modifier: Modifier = Modifier,
  icon: ImageVector = if (positive) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
  actionText: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val colors = LocalStatusColors.current
  val contentColor = if (positive) colors.successContent else colors.warningContent
  val containerColor = if (positive) colors.successContainer else colors.warningContainer

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(containerColor, MaterialTheme.shapes.medium)
        .padding(20.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(32.dp),
      )
      Spacer(Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = contentColor,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
    if (actionText != null && onAction != null) {
      TsTextButton(text = actionText, onClick = onAction)
    }
  }
}

/**
 * Baris pengaturan dengan ikon, judul, keterangan, dan status. Status ditampilkan dengan ikon dan teks.
 * Isi [actionText] dan [onAction] untuk tombol yang membuka pengaturan ponsel.
 */
@Composable
fun SettingRow(
  icon: ImageVector,
  title: String,
  body: String,
  statusText: String,
  ok: Boolean,
  modifier: Modifier = Modifier,
  actionText: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val colors = LocalStatusColors.current
  val statusColor = if (ok) colors.successContent else colors.warningContent
  val scheme = MaterialTheme.colorScheme

  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
    verticalAlignment = Alignment.Top,
  ) {
    IconCircle(
      icon = icon,
      containerColor = scheme.surfaceVariant,
      contentColor = scheme.onSurfaceVariant,
      size = 48.dp,
    )
    Spacer(Modifier.width(16.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = scheme.onSurface,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = scheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
          contentDescription = null,
          tint = statusColor,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelMedium,
          color = statusColor,
        )
      }
      if (actionText != null && onAction != null) {
        OutlinedButton(
          onClick = onAction,
          modifier = Modifier.padding(top = 8.dp).heightIn(min = Dimens.MinTouchTarget),
          shape = MaterialTheme.shapes.small,
          border = BorderStroke(1.dp, scheme.outline),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.primary),
        ) {
          Text(actionText)
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun StatusLabelTakenPreview() {
  TemanSehatTheme {
    StatusLabel(status = DoseStatusUi.Taken)
  }
}

@Preview(showBackground = true)
@Composable
private fun StatusLabelPendingPreview() {
  TemanSehatTheme {
    StatusLabel(status = DoseStatusUi.Pending)
  }
}

@Preview(showBackground = true)
@Composable
private fun StatusBannerPositivePreview() {
  TemanSehatTheme {
    StatusBanner(
      title = "Notifikasi aktif",
      body = "Pengingat obat dan kontrol akan berbunyi tepat waktu di ponsel ini.",
      positive = true,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun StatusBannerWarningPreview() {
  TemanSehatTheme {
    StatusBanner(
      title = "Ada pengaturan yang perlu diubah",
      body = "Pengingat bisa terlambat atau tidak berbunyi sampai pengaturan di bawah diubah.",
      positive = false,
      actionText = "Periksa pengaturan",
      onAction = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun SettingRowOkPreview() {
  TemanSehatTheme {
    SettingRow(
      icon = Icons.Outlined.NotificationsActive,
      title = "Notifikasi",
      body = "Supaya pengingat bisa muncul.",
      statusText = "Diizinkan",
      ok = true,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun SettingRowOffPreview() {
  TemanSehatTheme {
    SettingRow(
      icon = Icons.Outlined.Alarm,
      title = "Hemat baterai",
      body = "Supaya ponsel tidak menunda pengingat.",
      statusText = "Dibatasi",
      ok = false,
      actionText = "Buka pengaturan",
      onAction = {},
    )
  }
}
