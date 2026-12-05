package id.temansehat.app.ui.screen.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.temansehat.app.R
import id.temansehat.app.reminder.ReminderStatus
import id.temansehat.app.reminder.startActivityOrFallback
import id.temansehat.app.ui.components.SettingRow
import id.temansehat.app.ui.components.StatusBanner
import id.temansehat.app.ui.components.TsTopBar
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/** Pengaturan pengingat: status tiga pengaturan ponsel dan tombol untuk membukanya. */
@Composable
fun RemindersRoute(onBack: () -> Unit, viewModel: RemindersViewModel = viewModel(factory = RemindersViewModel.Factory)) {
  val status by viewModel.status.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val settings = viewModel.settings
  // Setelah kembali dari pengaturan ponsel, statusnya dibaca ulang.
  LifecycleResumeEffect(Unit) {
    viewModel.refresh()
    onPauseOrDispose {}
  }
  RemindersScreen(
    status = status,
    onBack = onBack,
    onOpenNotifications = { context.startActivityOrFallback(settings.notificationSettingsIntent(), settings.appDetailsIntent()) },
    onOpenExactAlarm = { context.startActivityOrFallback(settings.exactAlarmSettingsIntent(), settings.appDetailsIntent()) },
    onOpenBattery = { context.startActivityOrFallback(settings.batterySettingsIntent(), settings.appDetailsIntent()) },
  )
}

@Composable
fun RemindersScreen(
  status: ReminderStatus,
  onBack: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenExactAlarm: () -> Unit,
  onOpenBattery: () -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    TsTopBar(title = stringResource(R.string.reminders_title), onBack = onBack)
    Column(
      modifier =
        Modifier.weight(1f)
          .verticalScroll(rememberScrollState())
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(Dimens.SectionGap),
    ) {
      if (status.allGood) {
        StatusBanner(title = stringResource(R.string.reminders_ready_title), body = stringResource(R.string.reminders_ready_body), positive = true)
      } else {
        StatusBanner(title = stringResource(R.string.reminders_action_title), body = stringResource(R.string.reminders_action_body), positive = false)
      }
      SettingRow(
        icon = Icons.Outlined.Notifications,
        title = stringResource(R.string.reminders_notification_title),
        body = stringResource(R.string.reminders_notification_body),
        statusText = stringResource(if (status.notificationsEnabled) R.string.reminders_status_allowed else R.string.reminders_status_not_allowed),
        ok = status.notificationsEnabled,
        actionText = if (status.notificationsEnabled) null else stringResource(R.string.action_open_settings),
        onAction = onOpenNotifications,
      )
      SettingRow(
        icon = Icons.Outlined.Alarm,
        title = stringResource(R.string.reminders_exact_title),
        body = stringResource(R.string.reminders_exact_body),
        statusText = stringResource(if (status.exactAlarmsAllowed) R.string.reminders_status_allowed else R.string.reminders_status_not_allowed),
        ok = status.exactAlarmsAllowed,
        actionText = if (status.exactAlarmsAllowed) null else stringResource(R.string.action_open_settings),
        onAction = onOpenExactAlarm,
      )
      SettingRow(
        icon = Icons.Outlined.BatteryChargingFull,
        title = stringResource(R.string.reminders_battery_title),
        body = stringResource(R.string.reminders_battery_body),
        statusText = stringResource(if (status.batteryUnrestricted) R.string.reminders_status_unrestricted else R.string.reminders_status_restricted),
        ok = status.batteryUnrestricted,
        actionText = if (status.batteryUnrestricted) null else stringResource(R.string.action_open_settings),
        onAction = onOpenBattery,
      )
    }
  }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RemindersPreview() {
  TemanSehatTheme {
    RemindersScreen(ReminderStatus(notificationsEnabled = true, exactAlarmsAllowed = false, batteryUnrestricted = false), {}, {}, {}, {})
  }
}
