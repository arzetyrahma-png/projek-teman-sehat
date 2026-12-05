package id.temansehat.app.domain

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {
  private fun partAt(hour: Int, minute: Int) = Greeting.partOf(LocalTime.of(hour, minute))

  @Test
  fun morningStartsAtFourAndEndsAtTenFiftyNine() {
    assertEquals(DayPart.EVENING, partAt(3, 59))
    assertEquals(DayPart.MORNING, partAt(4, 0))
    assertEquals(DayPart.MORNING, partAt(10, 59))
  }

  @Test
  fun noonAndAfternoonBoundaries() {
    assertEquals(DayPart.NOON, partAt(11, 0))
    assertEquals(DayPart.NOON, partAt(14, 59))
    assertEquals(DayPart.AFTERNOON, partAt(15, 0))
    assertEquals(DayPart.AFTERNOON, partAt(17, 59))
  }

  @Test
  fun eveningWrapsAroundMidnight() {
    assertEquals(DayPart.EVENING, partAt(18, 0))
    assertEquals(DayPart.EVENING, partAt(23, 59))
    assertEquals(DayPart.EVENING, partAt(0, 0))
  }
}
