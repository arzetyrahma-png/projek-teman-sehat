package id.temansehat.app.data.repo

import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.dao.CheckupDao
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

data class CheckupInput(val date: LocalDate, val clinic: String, val doctorName: String?, val note: String?)

class CheckupRepository(private val dao: CheckupDao, private val clock: AppClock, private val listener: ScheduleChangeListener) {
  fun observeAll(): Flow<List<CheckupEntity>> = dao.observeAll()

  fun observe(id: Long): Flow<CheckupEntity?> = dao.observe(id)

  suspend fun get(id: Long): CheckupEntity? = dao.get(id)

  suspend fun getAll(): List<CheckupEntity> = dao.getAll()

  suspend fun add(input: CheckupInput): Long {
    val id = dao.insert(CheckupEntity(date = input.date, clinic = input.clinic.trim(), doctorName = input.doctorName.clean(), note = input.note.clean(), createdAt = clock.instant()))
    listener.onScheduleChanged()
    return id
  }

  suspend fun update(id: Long, input: CheckupInput) {
    val current = dao.get(id) ?: return
    dao.update(current.copy(date = input.date, clinic = input.clinic.trim(), doctorName = input.doctorName.clean(), note = input.note.clean()))
    listener.onScheduleChanged()
  }

  suspend fun delete(id: Long) {
    dao.delete(id)
    listener.onScheduleChanged()
  }
}

internal fun String?.clean(): String? = this?.trim()?.ifEmpty { null }
