package id.temansehat.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import id.temansehat.app.core.AppClock
import id.temansehat.app.data.db.AppDatabase
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.repo.DoseRepository
import id.temansehat.app.data.repo.MedicineInput
import id.temansehat.app.data.repo.MedicineRepository
import id.temansehat.app.data.repo.ScheduleChangeListener
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Jam buatan untuk pengujian. Zona waktu UTC supaya hasilnya sama di semua perangkat uji. */
private class FakeClock(var now: LocalDateTime) : AppClock {
  override fun zone(): ZoneId = ZoneOffset.UTC

  override fun instant(): Instant = now.toInstant(ZoneOffset.UTC)
}

/** Pengujian buku dosis dengan database Room di memori. */
@RunWith(AndroidJUnit4::class)
class DoseLedgerTest {
  private val today = LocalDate.of(2026, 11, 12)
  private val seven = LocalTime.of(7, 0)
  private val eight = LocalTime.of(8, 0)
  private val nineteen = LocalTime.of(19, 0)

  private lateinit var db: AppDatabase
  private lateinit var clock: FakeClock
  private lateinit var doses: DoseRepository
  private lateinit var medicines: MedicineRepository

  @Before
  fun setUp() {
    db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
    clock = FakeClock(today.atTime(10, 0))
    doses = DoseRepository(db, clock)
    medicines = MedicineRepository(db, doses, clock, ScheduleChangeListener {})
  }

  @After fun tearDown() = db.close()

  private fun input(times: List<LocalTime>, start: LocalDate = today) = MedicineInput("Metformin 500 mg", "1 tablet", null, times, start, null)

  private suspend fun rows() = db.doseLogDao().getAll().sortedWith(compareBy({ it.date }, { it.scheduledTime })).map { Triple(it.date, it.scheduledTime, it.status) }

  @Test
  fun newMedicineLogsTodaysPastDosesOnly() = runTest {
    medicines.add(input(listOf(seven, nineteen), start = today.minusDays(5)))
    doses.catchUpAll()
    assertEquals(listOf(Triple(today, seven, DoseStatus.PENDING)), rows())
  }

  @Test
  fun editKeepsHistoryAndDoesNotBackfillAddedTimes() = runTest {
    val id = medicines.add(input(listOf(seven, nineteen)))
    assertTrue(doses.markTaken(id, today, seven))
    // Jam 10.00: 07.00 diganti 08.00. Riwayat 07.00 tetap, 08.00 tidak diisi ke belakang.
    medicines.update(id, input(listOf(eight, nineteen)))
    doses.catchUpAll()
    assertEquals(listOf(Triple(today, seven, DoseStatus.TAKEN)), rows())
    // Besok pagi: jadwal baru yang dipakai.
    clock.now = today.plusDays(1).atTime(9, 0)
    doses.catchUpAll()
    assertEquals(
      listOf(Triple(today, seven, DoseStatus.TAKEN), Triple(today, nineteen, DoseStatus.PENDING), Triple(today.plusDays(1), eight, DoseStatus.PENDING)),
      rows(),
    )
  }

  @Test
  fun medicineNotStartedYetFollowsTheNewStartDate() = runTest {
    val id = medicines.add(input(listOf(seven), start = today.plusDays(3)))
    doses.catchUpAll()
    assertEquals(emptyList<Any>(), rows())
    medicines.update(id, input(listOf(seven), start = today))
    doses.catchUpAll()
    assertEquals(listOf(Triple(today, seven, DoseStatus.PENDING)), rows())
  }

  @Test
  fun clockMovedBackDoesNotHideDosesForever() = runTest {
    val id = medicines.add(input(listOf(seven, nineteen)))
    // Jam ponsel salah dimajukan ke tahun depan, lalu dibetulkan.
    clock.now = today.plusYears(1).atTime(10, 0)
    doses.catchUpAll()
    clock.now = today.atTime(10, 0)
    doses.catchUpAll()
    assertTrue(db.medicineDao().getWithTimes(id)!!.medicine.ledgerThrough <= clock.now)
    // Jadwal 19.00 hari ini tercatat saat jamnya tiba.
    clock.now = today.atTime(19, 30)
    doses.catchUpAll()
    assertTrue(Triple(today, nineteen, DoseStatus.PENDING) in rows())
  }

  @Test
  fun markTakenRejectsUnscheduledOrFutureDoses() = runTest {
    val id = medicines.add(input(listOf(seven, nineteen)))
    assertFalse("jam yang tidak ada di jadwal", doses.markTaken(id, today, eight))
    assertFalse("jadwal yang belum tiba", doses.markTaken(id, today, nineteen))
    assertFalse("obat yang tidak ada", doses.markTaken(999, today, seven))
    assertTrue(doses.markTaken(id, today, seven))
    doses.markPending(id, today, seven)
    assertEquals(listOf(Triple(today, seven, DoseStatus.PENDING)), rows())
  }

  @Test
  fun deletingMedicineDeletesItsHistory() = runTest {
    val id = medicines.add(input(listOf(seven)))
    doses.catchUpAll()
    medicines.delete(id)
    assertEquals(emptyList<Any>(), rows())
  }
}
