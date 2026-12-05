package id.temansehat.app.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import id.temansehat.app.ui.theme.Blue100
import id.temansehat.app.ui.theme.Teal200

/**
 * Cahaya lembut di pojok kanan atas, seperti di desain. Digambar di belakang isi.
 * Hanya hiasan, tidak membawa informasi.
 */
fun Modifier.cornerGlow(): Modifier =
  drawBehind {
    val radius = size.width * 0.75f
    val corner = Offset(size.width, 0f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Teal200.copy(alpha = 0.55f), Blue100.copy(alpha = 0.45f), Color.Transparent),
          center = corner,
          radius = radius,
        ),
      radius = radius,
      center = corner,
    )
  }
