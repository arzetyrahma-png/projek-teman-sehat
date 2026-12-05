package id.temansehat.app

import android.app.Application
import id.temansehat.app.di.AppContainer
import kotlinx.coroutines.launch

/** Kelas aplikasi. Membuat [AppContainer], kanal notifikasi, dan menjalankan mesin pengingat saat dibuka. */
class TemanSehatApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    instance = this
    container = AppContainer(this)
    container.notifications.createChannels()
    container.appScope.launch { container.reminderEngine.tick() }
  }

  companion object {
    /**
     * Objek aplikasi yang sedang berjalan. Dipakai factory ViewModel, karena penyimpan ViewModel
     * per layar dari Navigation 3 tidak membawa APPLICATION_KEY.
     */
    lateinit var instance: TemanSehatApp
      private set
  }
}
