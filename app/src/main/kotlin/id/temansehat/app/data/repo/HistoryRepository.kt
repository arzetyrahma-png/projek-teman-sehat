package id.temansehat.app.data.repo

import id.temansehat.app.core.AppClock
import id.temansehat.app.core.minuteTicks
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.db.CheckupEntity
import id.temansehat.app.data.db.ComplaintEntity
import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.MeasurementEntity
import id.temansehat.app.domain.History
import id.temansehat.app.domain.HistoryDay
import id.temansehat.app.domain.HistoryFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Riwayat pengobatan: gabungan buku dosis, kontrol yang sudah lewat, dan catatan. */
class HistoryRepository(private val db: AppDatabase, private val clock: AppClock) {
  fun observe(filter: Flow<HistoryFilter>): Flow<List<HistoryDay>> {
    val today = clock.minuteTicks().map { it.toLocalDate() }.distinctUntilChanged()
    val sources =
      combine(db.doseLogDao().observeAll(), db.checkupDao().observeAll(), db.complaintDao().observeAll(), db.measurementDao().observeAll()) {
        doses,
        checkups,
        complaints,
        measurements ->
        Sources(doses, checkups, complaints, measurements)
      }
    return combine(sources, today, filter) { s, day, f -> History.build(s.doses, s.checkups, s.complaints, s.measurements, day, f) }
  }

  private data class Sources(
    val doses: List<DoseLogEntity>,
    val checkups: List<CheckupEntity>,
    val complaints: List<ComplaintEntity>,
    val measurements: List<MeasurementEntity>,
  )
}
