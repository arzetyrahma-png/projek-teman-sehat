package id.temansehat.app.data.repo

import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.data.db.MeasurementType
import id.temansehat.app.data.db.dao.ComplaintDao
import id.temansehat.app.data.db.dao.MeasurementDao
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Isian formulir catatan kesehatan. [value2] hanya untuk tekanan darah. */
data class MeasurementInput(val date: LocalDate, val type: MeasurementType, val value1: Double, val value2: Double?, val note: String?)

/** Catatan keluhan dan catatan kesehatan. */
class NotesRepository(private val complaints: ComplaintDao, private val measurements: MeasurementDao, private val clock: AppClock) {
  fun observeComplaints(): Flow<List<ComplaintEntity>> = complaints.observeAll()

  suspend fun getComplaint(id: Long): ComplaintEntity? = complaints.get(id)

  suspend fun addComplaint(date: LocalDate, description: String): Long =
    complaints.insert(ComplaintEntity(date = date, description = description.trim(), createdAt = clock.instant()))

  suspend fun updateComplaint(id: Long, date: LocalDate, description: String) {
    val current = complaints.get(id) ?: return
    complaints.update(current.copy(date = date, description = description.trim()))
  }

  suspend fun deleteComplaint(id: Long) = complaints.delete(id)

  fun observeMeasurements(): Flow<List<MeasurementEntity>> = measurements.observeAll()

  suspend fun getMeasurement(id: Long): MeasurementEntity? = measurements.get(id)

  suspend fun addMeasurement(input: MeasurementInput): Long =
    measurements.insert(
      MeasurementEntity(
        date = input.date,
        type = input.type,
        value1 = input.value1,
        value2 = if (input.type == MeasurementType.BLOOD_PRESSURE) input.value2 else null,
        unit = input.type.unit,
        note = input.note.clean(),
        createdAt = clock.instant(),
      )
    )

  suspend fun updateMeasurement(id: Long, input: MeasurementInput) {
    val current = measurements.get(id) ?: return
    measurements.update(
      current.copy(
        date = input.date,
        type = input.type,
        value1 = input.value1,
        value2 = if (input.type == MeasurementType.BLOOD_PRESSURE) input.value2 else null,
        unit = input.type.unit,
        note = input.note.clean(),
      )
    )
  }

  suspend fun deleteMeasurement(id: Long) = measurements.delete(id)
}
