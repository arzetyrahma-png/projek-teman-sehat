package id.temansehat.app.ui.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Pesan singkat di bagian bawah layar, misalnya "Obat sudah disimpan."
 * Pesan tetap tampil walaupun layar yang mengirimnya sudah ditutup (misalnya formulir setelah disimpan).
 */
class AppSnackbar(private val hostState: SnackbarHostState, private val scope: CoroutineScope) {
  /** Menampilkan [message]. Jika [actionLabel] diisi, [onAction] dipanggil saat tombolnya diketuk. */
  fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    scope.launch {
      hostState.currentSnackbarData?.dismiss()
      val result =
        hostState.showSnackbar(
          message = message,
          actionLabel = actionLabel,
          duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
      if (result == SnackbarResult.ActionPerformed) onAction?.invoke()
    }
  }
}

/** Akses [AppSnackbar] dari layar mana pun. Disediakan oleh AppNavigation. */
val LocalAppSnackbar = staticCompositionLocalOf<AppSnackbar> { error("AppSnackbar belum disediakan") }
