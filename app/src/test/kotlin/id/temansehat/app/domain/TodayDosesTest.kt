package id.temansehat.app.domain

import id.temansehat.app.data.db.DoseLogEntity
import id.temansehat.app.data.db.DoseStatus
import id.temansehat.app.data.db.MedicineEntity
import id.temansehat.app.data.db.MedicineTimeEntity
import id.temansehat.app.data.db.dao.MedicineWithTimes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayDosesTest {
  private val today = LocalDate.of(2026, 11, 12)
  private val seven = LocalTime.of(7, 0)
  private val nineteen = LocalTime.of(19, 0)

  private fun medicine(id: Long, name: String, times: List<LocalTime>, ledgerThrough: LocalDateTime, start: LocalDate = today.minusDays(5), end: LocalDate? = null) =
    MedicineWithTimes(
      MedicineEntity(id, name, "1 tablet", "sesudah makan", start, end, Instant.EPOCH, Instant.EPOCH, ledgerThrough),
      times.mapIndexed { i, t -> MedicineTimeEntity(id * 10 + i, id, t) },
    )

  private fun log(medicineId: Long, name: String, time: LocalTime, status: DoseStatus) =
    DoseLogEntity(0, medicineId, today, time, name, "1 tablet", "sesudah makan", status, null)

  @Test
  fun mergesLedgerAndScheduleLikeTheDesign() {
    val now = today.atTime(9, 41)
    val meds =
      listOf(
        medicine(1, "Amlodipin 5 mg", listOf(seven), ledgerThrough = now),
        medicine(2, "Metformin 500 mg", listOf(seven, nineteen), ledgerThrough = now),
      )
    val logs = listOf(log(1, "Amlodipin 5 mg", seven, DoseStatus.TAKEN), log(2, "Metformin 500 mg", seven, DoseStatus.PENDING))
    val result = TodayDoses.build(meds, logs, now)
    assertEquals(
      listOf(
        Triple("Amlodipin 5 mg", seven, TodayDoseState.TAKEN),
        Triple("Metformin 500 mg", seven, TodayDoseState.PENDING),
        Triple("Metformin 500 mg", nineteen, TodayDoseState.NOT_DUE),
      ),
      result.map { Triple(it.name, it.time, it.state) },
    )
  }

  @Test
  fun dueDoseWithoutRowIsPendingOnlyInsideLedgerWindow() {
    val now = today.atTime(9, 0)
    // Buku dosis belum diisi sejak awal hari ini: 07.00 tampil sebagai belum dikonfirmasi.
    val notCaughtUp = medicine(1, "A", listOf(seven), ledgerThrough = today.atStartOfDay().minusSeconds(1))
    assertEquals(TodayDoseState.PENDING, TodayDoses.build(listOf(notCaughtUp), emptyList(), now).single().state)
    // Obat yang dicatat mulai 08.00 tidak menampilkan 07.00.
    val addedLater = medicine(1, "A", listOf(seven), ledgerThrough = today.atTime(8, 0))
    assertEquals(emptyList<TodayDose>(), TodayDoses.build(listOf(addedLater), emptyList(), now))
  }

  @Test
  fun skipsInactiveMedicinesButKeepsTheirLoggedRows() {
    val now = today.atTime(20, 0)
    val ended = medicine(1, "A", listOf(seven), ledgerThrough = now, end = today.minusDays(1))
    val future = medicine(2, "B", listOf(seven), ledgerThrough = now, start = today.plusDays(1))
    assertEquals(emptyList<TodayDose>(), TodayDoses.build(listOf(ended, future), emptyList(), now))
    val result = TodayDoses.build(listOf(ended), listOf(log(1, "A", seven, DoseStatus.PENDING)), now)
    assertEquals(TodayDoseState.PENDING, result.single().state)
  }

  @Test
  fun snapshotNameFromLedgerWinsOverRenamedMedicine() {
    val now = today.atTime(9, 0)
    val renamed = medicine(1, "Nama baru", listOf(seven), ledgerThrough = now)
    val result = TodayDoses.build(listOf(renamed), listOf(log(1, "Nama lama", seven, DoseStatus.TAKEN)), now)
    assertEquals("Nama lama", result.single().name)
  }
}
