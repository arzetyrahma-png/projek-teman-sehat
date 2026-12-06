package id.temansehat.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors =
  lightColorScheme(
    primary = Teal700,
    onPrimary = White,
    primaryContainer = Teal100,
    onPrimaryContainer = Slate900,
    secondary = Teal700,
    onSecondary = White,
    secondaryContainer = Teal100,
    onSecondaryContainer = Slate900,
    tertiary = Teal700,
    onTertiary = White,
    background = White,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    surfaceContainerLowest = White,
    surfaceContainerLow = Slate100,
    surfaceContainer = Slate100,
    surfaceContainerHigh = White,
    surfaceContainerHighest = Slate100,
    inverseSurface = Slate800,
    inverseOnSurface = White,
    inversePrimary = Teal300,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Red700,
    onError = White,
    errorContainer = Red50,
    onErrorContainer = Red700,
    scrim = Slate900,
  )

private val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Immutable
data class StatusColors(
  val successContent: Color,
  val successContainer: Color,
  val warningContent: Color,
  val warningContainer: Color,
)

private val DefaultStatusColors =
  StatusColors(
    successContent = Green800,
    successContainer = Green100,
    warningContent = Amber800,
    warningContainer = Amber100,
  )

val LocalStatusColors = staticCompositionLocalOf { DefaultStatusColors }

@Composable
fun TemanSehatTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalStatusColors provides DefaultStatusColors) {
    MaterialTheme(colorScheme = LightColors, typography = Typography, shapes = AppShapes, content = content)
  }
}
