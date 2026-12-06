package id.temansehat.app.data.repo

fun interface ScheduleChangeListener {
  suspend fun onScheduleChanged()
}
