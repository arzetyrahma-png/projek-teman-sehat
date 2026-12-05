package id.temansehat.app.ui.screen.backup

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.R
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.IdFormat
import id.temansehat.app.data.backup.BackupManager
import id.temansehat.app.data.prefs.AppPreferences
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Isi layar Cadangkan data. */
data class BackupUiState(
  val lastBackup: LocalDate? = null,
  val busy: Boolean = false,
  /** File yang dipilih untuk dipulihkan, menunggu konfirmasi di dialog. */
  val pendingRestore: Uri? = null,
)

class BackupViewModel(private val manager: BackupManager, prefs: AppPreferences, private val clock: AppClock) : ViewModel() {
  private val busy = MutableStateFlow(false)
  private val pendingRestore = MutableStateFlow<Uri?>(null)

  val uiState: StateFlow<BackupUiState> =
    combine(prefs.lastBackupDate, busy, pendingRestore) { last, isBusy, pending -> BackupUiState(last, isBusy, pending) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BackupUiState())

  private val _messages = Channel<Int>(Channel.BUFFERED)

  /** Pesan untuk ditampilkan di snackbar (id string). */
  val messages: Flow<Int> = _messages.receiveAsFlow()

  /** Nama file yang disarankan, misalnya "teman-sehat-salinan-2026-12-01.json". */
  fun suggestedFileName(format: (String) -> String): String = format(IdFormat.isoDate(clock.today()))

  fun export(uri: Uri) = run(R.string.backup_saved, R.string.msg_save_failed) { manager.export(uri) }

  fun requestRestore(uri: Uri) {
    pendingRestore.value = uri
  }

  fun dismissRestore() {
    pendingRestore.value = null
  }

  fun confirmRestore() {
    val uri = pendingRestore.value ?: return
    pendingRestore.value = null
    viewModelScope.launch {
      busy.value = true
      val message =
        try {
          when (manager.restore(uri)) {
            BackupManager.RestoreResult.RESTORED -> R.string.backup_restored
            BackupManager.RestoreResult.INVALID_FILE -> R.string.backup_invalid
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          R.string.backup_invalid
        }
      busy.value = false
      _messages.send(message)
    }
  }

  private fun run(@StringRes success: Int, @StringRes failure: Int, block: suspend () -> Unit) {
    viewModelScope.launch {
      busy.value = true
      val message =
        try {
          block()
          success
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          failure
        }
      busy.value = false
      _messages.send(message)
    }
  }

  companion object {
    val Factory = appViewModelFactory { BackupViewModel(it.backupManager, it.preferences, it.clock) }
  }
}
