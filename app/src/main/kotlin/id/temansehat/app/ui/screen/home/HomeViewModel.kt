package id.temansehat.app.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.minuteTicks
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.repo.CheckupRepository
import id.temansehat.app.data.repo.DoseRepository
import id.temansehat.app.data.repo.ProfileRepository
import id.temansehat.app.domain.DayPart
import id.temansehat.app.domain.Greeting
import id.temansehat.app.domain.TodayDose
import id.temansehat.app.domain.TodayDoseState
import id.temansehat.app.reminder.DoseKey
import id.temansehat.app.reminder.ReminderEngine
import id.temansehat.app.reminder.ReminderSettings
import id.temansehat.app.ui.common.appViewModelFactory
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val loading: Boolean = true,
  val name: String = "",
  val dayPart: DayPart = DayPart.MORNING,
  val today: LocalDate = LocalDate.MIN,
  val doses: List<TodayDose> = emptyList(),
  val nextCheckup: CheckupEntity? = null,
  val showReminderWarning: Boolean = false,
) {
  val takenCount: Int
    get() = doses.count { it.state == TodayDoseState.TAKEN }

  val allTaken: Boolean
    get() = doses.isNotEmpty() && takenCount == doses.size
}

sealed interface HomeEvent {
  data class Confirmed(val dose: TodayDose) : HomeEvent
}

class HomeViewModel(
  private val doses: DoseRepository,
  profiles: ProfileRepository,
  checkups: CheckupRepository,
  private val reminderSettings: ReminderSettings,
  private val reminderEngine: ReminderEngine,
  clock: AppClock,
  private val appScope: CoroutineScope,
) : ViewModel() {
  private val warning = MutableStateFlow(false)

  private val _events = Channel<HomeEvent>(Channel.BUFFERED)
  val events: Flow<HomeEvent> = _events.receiveAsFlow()

  val uiState: StateFlow<HomeUiState> =
    combine(profiles.observe(), doses.observeToday(), checkups.observeAll(), clock.minuteTicks(), warning) { profile, today, allCheckups, now, warn ->
        val date = now.toLocalDate()
        HomeUiState(
          loading = false,
          name = profile?.name.orEmpty(),
          dayPart = Greeting.partOf(now.toLocalTime()),
          today = date,
          doses = today,
          nextCheckup = allCheckups.filter { !it.date.isBefore(date) }.minByOrNull { it.date },
          showReminderWarning = warn,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

  fun refreshReminderStatus() {
    warning.value = reminderSettings.read().showHomeWarning
  }

  fun confirm(dose: TodayDose) {
    if (dose.state != TodayDoseState.PENDING) return
    viewModelScope.launch {
      if (doses.markTaken(dose.medicineId, dose.date, dose.time)) {
        reminderEngine.onDoseTaken(DoseKey(dose.medicineId, dose.date, dose.time))
        _events.send(HomeEvent.Confirmed(dose))
      }
    }
  }

  fun undo(dose: TodayDose) {
    appScope.launch { doses.markPending(dose.medicineId, dose.date, dose.time) }
  }

  companion object {
    val Factory =
      appViewModelFactory {
        HomeViewModel(it.doseRepository, it.profileRepository, it.checkupRepository, it.reminderSettings, it.reminderEngine, it.clock, it.appScope)
      }
  }
}
