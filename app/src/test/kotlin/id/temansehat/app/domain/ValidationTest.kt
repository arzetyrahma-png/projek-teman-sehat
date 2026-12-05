package id.temansehat.app.domain

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {
  private val today = LocalDate.of(2026, 12, 1)
  private val seven = LocalTime.of(7, 0)
  private val nineteen = LocalTime.of(19, 0)

  @Test
  fun requiredRejectsEmptyAndBlankText() {
    assertEquals(FieldError.REQUIRED, Validation.required(""))
    assertEquals(FieldError.REQUIRED, Validation.required("  "))
    assertNull(Validation.required("Budi"))
    assertNull(Validation.required(" Budi "))
  }

  @Test
  fun requiredDateRejectsNull() {
    assertEquals(FieldError.REQUIRED, Validation.requiredDate(null))
    assertNull(Validation.requiredDate(today))
  }

  @Test
  fun endDateMustNotBeBeforeStart() {
    assertEquals(FieldError.END_BEFORE_START, Validation.endDate(today, today.minusDays(1)))
    // Tanggal selesai yang sama dengan tanggal mulai boleh.
    assertNull(Validation.endDate(today, today))
    assertNull(Validation.endDate(today, today.plusDays(7)))
  }

  @Test
  fun endDateIgnoredWhenStartOrEndMissing() {
    assertNull(Validation.endDate(null, today.minusDays(1)))
    assertNull(Validation.endDate(today, null))
  }

  @Test
  fun checkupDateRules() {
    assertEquals(FieldError.REQUIRED, Validation.checkupDate(null, today))
    assertEquals(FieldError.DATE_PAST, Validation.checkupDate(today.minusDays(1), today))
    // Hari ini boleh.
    assertNull(Validation.checkupDate(today, today))
    assertNull(Validation.checkupDate(today.plusDays(1), today))
  }

  @Test
  fun timesRequiresAtLeastOne() {
    assertEquals(FieldError.REQUIRED, Validation.times(emptyList()))
    assertNull(Validation.times(listOf(seven)))
  }

  @Test
  fun duplicateTimesMarkLaterOccurrencesOnly() {
    assertEquals(setOf(2), Validation.duplicateTimeIndexes(listOf(seven, nineteen, seven)))
    // Kemunculan pertama tidak ditandai, sedangkan kemunculan berikutnya ditandai semua.
    assertEquals(setOf(1, 2), Validation.duplicateTimeIndexes(listOf(seven, seven, seven)))
  }

  @Test
  fun noDuplicatesGivesEmptySet() {
    assertEquals(emptySet<Int>(), Validation.duplicateTimeIndexes(listOf(seven, nineteen)))
    assertEquals(emptySet<Int>(), Validation.duplicateTimeIndexes(emptyList()))
  }

  @Test
  fun optionalTextIsNullWhenBlankAndTrimmedOtherwise() {
    assertNull(Validation.optionalText(""))
    assertNull(Validation.optionalText("   "))
    assertEquals("Budi", Validation.optionalText("  Budi  "))
    assertEquals("Budi", Validation.optionalText("Budi"))
  }
}
