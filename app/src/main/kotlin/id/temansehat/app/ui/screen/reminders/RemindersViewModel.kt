package id.temansehat.app.ui.screen.reminders

import androidx.lifecycle.ViewModel
import id.temansehat.app.reminder.ReminderSettings
import id.temansehat.app.reminder.ReminderStatus
import id.temansehat.app.ui.common.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Status pengaturan pengingat. Dibaca ulang setiap kali layar tampil. */
class RemindersViewModel(val settings: ReminderSettings) : ViewModel() {
  private val _status = MutableStateFlow(settings.read())
  val status: StateFlow<ReminderStatus> = _status.asStateFlow()

  fun refresh() {
    _status.value = settings.read()
  }

  companion object {
    val Factory = appViewModelFactory { RemindersViewModel(it.reminderSettings) }
  }
}
