package id.temansehat.app.domain

import id.temansehat.app.data.db.MeasurementType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeasurementValueTest {
  @Test
  fun parseBloodPressureAcceptsTwoWholeNumbers() {
    assertEquals(MeasurementValue(130.0, 85.0), MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130/85"))
    assertEquals(MeasurementValue(130.0, 85.0), MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130 / 85"))
    assertEquals(MeasurementValue(130.0, 85.0), MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "  130/85  "))
    // Batas 1 dan 400 termasuk.
    assertEquals(MeasurementValue(1.0, 1.0), MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "1/1"))
    assertEquals(MeasurementValue(400.0, 400.0), MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "400/400"))
  }

  @Test
  fun parseBloodPressureRejectsInvalidText() {
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, ""))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "   "))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "abc"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130/"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "/85"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130/85/90"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "401/85"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130/0"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "0/85"))
    // Desimal tidak boleh untuk tekanan darah.
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130,5/85"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_PRESSURE, "130.5/85"))
  }

  @Test
  fun parseSingleValueAcceptsCommaOrDotDecimal() {
    assertEquals(MeasurementValue(110.0, null), MeasurementValues.parse(MeasurementType.BLOOD_SUGAR, "110"))
    assertEquals(MeasurementValue(62.5, null), MeasurementValues.parse(MeasurementType.WEIGHT, "62,5"))
    assertEquals(MeasurementValue(62.5, null), MeasurementValues.parse(MeasurementType.WEIGHT, "62.5"))
    assertEquals(MeasurementValue(62.5, null), MeasurementValues.parse(MeasurementType.BLOOD_SUGAR, "62,5"))
  }

  @Test
  fun parseSingleValueRespectsMaximumPerType() {
    // Batas gula darah 2000 dan berat badan 1000, keduanya termasuk.
    assertEquals(MeasurementValue(2000.0, null), MeasurementValues.parse(MeasurementType.BLOOD_SUGAR, "2000"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_SUGAR, "2000,1"))
    assertEquals(MeasurementValue(1000.0, null), MeasurementValues.parse(MeasurementType.WEIGHT, "1000"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "1000,1"))
  }

  @Test
  fun parseSingleValueRejectsZeroNegativeAndGarbage() {
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, ""))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "0"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "0,0"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "-5"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "abc"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "12a"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "1,2,3"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "1.2.3"))
    assertNull(MeasurementValues.parse(MeasurementType.WEIGHT, "130/85"))
    assertNull(MeasurementValues.parse(MeasurementType.BLOOD_SUGAR, "1e3"))
  }

  @Test
  fun formatShowsWholeNumbersWithoutDecimals() {
    assertEquals("130/85", MeasurementValues.format(MeasurementType.BLOOD_PRESSURE, 130.0, 85.0))
    assertEquals("110", MeasurementValues.format(MeasurementType.BLOOD_SUGAR, 110.0, null))
    assertEquals("62", MeasurementValues.format(MeasurementType.WEIGHT, 62.0, null))
    assertEquals("63", MeasurementValues.format(MeasurementType.WEIGHT, 62.96, null))
  }

  @Test
  fun formatShowsOneDecimalWithComma() {
    assertEquals("62,5", MeasurementValues.format(MeasurementType.WEIGHT, 62.5, null))
    // 62.45 dibulatkan setengah ke atas menjadi 62,5.
    assertEquals("62,5", MeasurementValues.format(MeasurementType.WEIGHT, 62.45, null))
  }

  @Test
  fun parseThenFormatRoundTrips() {
    val parsed = MeasurementValues.parse(MeasurementType.WEIGHT, "62,5")!!
    assertEquals("62,5", MeasurementValues.format(MeasurementType.WEIGHT, parsed.first, parsed.second))
  }
}
