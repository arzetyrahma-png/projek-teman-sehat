package id.temansehat.app.core

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class IdFormatTest {
  private val day = LocalDate.of(2026, 12, 3)

  @Test fun date() = assertEquals("3 Desember 2026", IdFormat.date(day))

  @Test fun dayDate() = assertEquals("Kamis, 3 Desember 2026", IdFormat.dayDate(day))

  @Test fun time() {
    assertEquals("07.00", IdFormat.time(LocalTime.of(7, 0)))
    assertEquals("19.05", IdFormat.time(LocalTime.of(19, 5)))
  }

  @Test fun shortMonth() {
    assertEquals("Des", IdFormat.shortMonth(day))
    assertEquals("Nov", IdFormat.shortMonth(LocalDate.of(2026, 11, 12)))
  }

  @Test fun pickerMillisRoundTrip() {
    val millis = IdFormat.dateToPickerMillis(day)
    assertEquals(day, IdFormat.dateFromPickerMillis(millis))
  }
}
