package id.temansehat.app

import android.app.Application
import id.temansehat.app.di.AppContainer
import kotlinx.coroutines.launch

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
    lateinit var instance: TemanSehatApp
      private set
  }
}
