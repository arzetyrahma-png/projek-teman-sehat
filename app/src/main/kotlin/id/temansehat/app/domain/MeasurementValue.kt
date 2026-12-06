package id.temansehat.app.domain

import id.temansehat.app.data.db.MeasurementType
import java.math.BigDecimal
import java.math.RoundingMode

data class MeasurementValue(val first: Double, val second: Double?)

object MeasurementValues {
  private val bloodPressurePattern = Regex("""([0-9]+) *[/] *([0-9]+)""")

  fun parse(type: MeasurementType, text: String): MeasurementValue? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return null
    return when (type) {
      MeasurementType.BLOOD_PRESSURE -> parseBloodPressure(trimmed)
      MeasurementType.BLOOD_SUGAR -> parseSingle(trimmed, maxValue = 2000.0)
      MeasurementType.WEIGHT -> parseSingle(trimmed, maxValue = 1000.0)
    }
  }

  fun format(type: MeasurementType, first: Double, second: Double?): String {
    val main = formatNumber(first)
    return if (type == MeasurementType.BLOOD_PRESSURE && second != null) "$main/${formatNumber(second)}" else main
  }

  private fun parseBloodPressure(text: String): MeasurementValue? {
    val match = bloodPressurePattern.matchEntire(text) ?: return null
    val systolic = match.groupValues[1].toIntOrNull() ?: return null
    val diastolic = match.groupValues[2].toIntOrNull() ?: return null
    if (systolic !in 1..400 || diastolic !in 1..400) return null
    return MeasurementValue(systolic.toDouble(), diastolic.toDouble())
  }

  private fun parseSingle(text: String, maxValue: Double): MeasurementValue? {
    val normalized = text.replace(',', '.')
    // Hanya boleh ada satu pemisah desimal, dan selain itu hanya angka 0 sampai 9.
    if (normalized.count { it == '.' } > 1) return null
    if (!normalized.all { it == '.' || it in '0'..'9' }) return null
    val value = normalized.toDoubleOrNull() ?: return null
    return if (value > 0.0 && value <= maxValue) MeasurementValue(value, null) else null
  }

  private fun formatNumber(value: Double): String {
    val rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP)
    return rounded.toPlainString().removeSuffix(".0").replace('.', ',')
  }
}
