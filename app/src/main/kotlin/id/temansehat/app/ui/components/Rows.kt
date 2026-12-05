package id.temansehat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/**
 * Lingkaran berisi ikon sebagai hiasan. Ikon tidak dibacakan oleh pembaca layar.
 */
@Composable
fun IconCircle(
  icon: ImageVector,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.primary,
  size: Dp = Dimens.ListIconSize,
) {
  Box(
    modifier = modifier.size(size).background(containerColor, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(24.dp),
    )
  }
}

/**
 * Baris daftar dengan ikon, judul, dan keterangan opsional. Baris yang punya [onClick] menampilkan panah.
 * [muted] dipakai untuk baris riwayat yang sudah lewat. [below] adalah isi tambahan di bawah keterangan.
 */
@Composable
fun ListRow(
  icon: ImageVector,
  title: String,
  modifier: Modifier = Modifier,
  supporting: String? = null,
  onClick: (() -> Unit)? = null,
  muted: Boolean = false,
  below: @Composable (() -> Unit)? = null,
) {
  val scheme = MaterialTheme.colorScheme
  val clickModifier = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .then(clickModifier)
          .padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconCircle(
        icon = icon,
        containerColor = if (muted) scheme.surfaceVariant else scheme.primaryContainer,
        contentColor = if (muted) scheme.onSurfaceVariant else scheme.primary,
      )
      Spacer(Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = scheme.onSurface,
        )
        if (supporting != null) {
          Text(
            text = supporting,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
          )
        }
        below?.invoke()
      }
      if (onClick != null) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
          contentDescription = null,
          tint = scheme.primary,
        )
      }
    }
    HorizontalDivider(
      modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
      color = scheme.outlineVariant,
    )
  }
}

/**
 * Judul kecil di atas sekelompok baris, misalnya Akan datang. Dibacakan sebagai judul.
 */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier =
      modifier
        .padding(start = Dimens.ScreenPadding, top = 20.dp, end = Dimens.ScreenPadding, bottom = 4.dp)
        .semantics { heading() },
  )
}

@Preview(showBackground = true)
@Composable
private fun IconCirclePreview() {
  TemanSehatTheme {
    IconCircle(icon = Icons.Outlined.Info)
  }
}

@Preview(showBackground = true)
@Composable
private fun ListRowClickablePreview() {
  TemanSehatTheme {
    ListRow(
      icon = Icons.Outlined.Info,
      title = "Amlodipin 5 mg",
      supporting = "1 tablet, sesudah makan · 07.00",
      onClick = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun ListRowMutedPreview() {
  TemanSehatTheme {
    ListRow(
      icon = Icons.Outlined.Info,
      title = "Keluhan",
      supporting = "Pusing sejak pagi, terutama saat berdiri.",
      muted = true,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun SectionHeaderPreview() {
  TemanSehatTheme {
    SectionHeader(text = "Akan datang")
  }
}
