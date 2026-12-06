package id.temansehat.app.reminder

import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.dao.CheckupDao
import id.temansehat.app.data.db.dao.MedicineDao
import id.temansehat.app.data.prefs.AppPreferences
import id.temansehat.app.data.repo.DoseRepository
import id.temansehat.app.domain.ReminderPlan
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ReminderEngine(
  private val clock: AppClock,
  private val prefs: AppPreferences,
  private val doses: DoseRepository,
  private val medicineDao: MedicineDao,
  private val checkupDao: CheckupDao,
  private val notifications: Notifications,
  private val alarms: AlarmScheduler,
) {
  private val mutex = Mutex()

  suspend fun tick() =
    withContext(NonCancellable) { mutex.withLock { tickLocked() } }

  private suspend fun tickLocked() {
    val now = clock.now()
    doses.catchUpAll(now)
    val checkups = checkupDao.getAll()

    val window = ReminderPlan.notifyWindow(prefs.lastNotifiedThrough(), now)
    if (window != null) {
      val pending = doses.pendingBetween(window.start.toLocalDate(), window.end.toLocalDate())
      ReminderPlan.dosesToNotify(pending, window).forEach(notifications::showDose)
      ReminderPlan.checkupsToNotify(checkups, window).forEach(notifications::showCheckup)
    }
    prefs.setLastNotifiedThrough(now)

    val next = ReminderPlan.nextTrigger(medicineDao.getAllWithTimes(), checkups, now)
    if (next != null) alarms.schedule(next, clock.zone()) else alarms.cancel()
  }

  fun onDoseTaken(key: DoseKey) = notifications.cancelDose(key)
}
