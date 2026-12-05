package id.temansehat.app.ui.screen.medicine

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTimesTest {
  /** Pengganti string resource list_and, dengan teks yang sama bentuknya. */
  private val and: (String, String) -> String = { first, last -> "$first dan $last" }

  @Test fun empty() = assertEquals("", formatTimes(emptyList(), and))

  @Test fun one() = assertEquals("07.00", formatTimes(listOf("07.00"), and))

  @Test fun two() = assertEquals("07.00 dan 19.00", formatTimes(listOf("07.00", "19.00"), and))

  @Test fun threeOrMoreCommaThenAnd() = assertEquals("07.00, 13.00 dan 19.00", formatTimes(listOf("07.00", "13.00", "19.00"), and))

  @Test fun fourUsesSameRule() = assertEquals("06.00, 07.00, 13.00 dan 19.00", formatTimes(listOf("06.00", "07.00", "13.00", "19.00"), and))
}
