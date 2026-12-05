package id.temansehat.app.di

import android.content.Context
import id.temansehat.app.core.AppClock
import id.temansehat.app.core.SystemAppClock
import id.temansehat.app.data.backup.BackupManager
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.prefs.AppPreferences
import id.temansehat.app.data.repo.CheckupRepository
import id.temansehat.app.data.repo.DoseRepository
import id.temansehat.app.data.repo.HistoryRepository
import id.temansehat.app.data.repo.MedicineRepository
import id.temansehat.app.data.repo.NotesRepository
import id.temansehat.app.data.repo.ProfileRepository
import id.temansehat.app.data.repo.ScheduleChangeListener
import id.temansehat.app.reminder.AlarmScheduler
import id.temansehat.app.reminder.Notifications
import id.temansehat.app.reminder.ReminderEngine
import id.temansehat.app.reminder.ReminderSettings
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Tempat semua objek bersama dibuat, satu kali untuk seluruh aplikasi.
 * ViewModel dan penerima siaran mengambil objek dari sini.
 */
class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  /**
   * Lingkup coroutine yang hidup selama proses aplikasi, untuk pekerjaan latar seperti penerima siaran.
   * Galat dicatat ke log, bukan menghentikan aplikasi.
   */
  val appScope =
    CoroutineScope(
      SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, e -> Log.e("TemanSehat", "Pekerjaan latar gagal", e) }
    )

  val clock: AppClock = SystemAppClock
  val database: AppDatabase = AppDatabase.create(appContext)
  val preferences = AppPreferences(appContext)
  val notifications = Notifications(appContext)
  val alarmScheduler = AlarmScheduler(appContext)
  val reminderSettings = ReminderSettings(appContext, notifications, alarmScheduler)

  val doseRepository = DoseRepository(database, clock)

  val reminderEngine =
    ReminderEngine(
      clock = clock,
      prefs = preferences,
      doses = doseRepository,
      medicineDao = database.medicineDao(),
      checkupDao = database.checkupDao(),
      notifications = notifications,
      alarms = alarmScheduler,
    )

  /**
   * Menjadwalkan ulang pengingat di [appScope], supaya tidak ikut batal jika layar ditutup saat menyimpan,
   * dan galat pengingat tidak dianggap gagal menyimpan.
   */
  private val scheduleChanged = ScheduleChangeListener { appScope.launch { reminderEngine.tick() } }

  val profileRepository = ProfileRepository(database.patientDao(), clock)
  val medicineRepository = MedicineRepository(database, doseRepository, clock, scheduleChanged)
  val checkupRepository = CheckupRepository(database.checkupDao(), clock, scheduleChanged)
  val notesRepository = NotesRepository(database.complaintDao(), database.measurementDao(), clock)
  val historyRepository = HistoryRepository(database, clock)
  val backupManager = BackupManager(appContext, database, clock, preferences, reminderEngine, notifications)
}
