package id.temansehat.app.domain

import id.temansehat.app.data.db.MeasurementType
import java.math.BigDecimal
import java.math.RoundingMode

/** Nilai pengukuran yang sudah dibaca dari teks. [second] hanya untuk tekanan darah (diastolik). */
data class MeasurementValue(val first: Double, val second: Double?)

/** Membaca dan menampilkan nilai pengukuran. Tidak memakai format bergantung locale. */
object MeasurementValues {
  private val bloodPressurePattern = Regex("""([0-9]+) *[/] *([0-9]+)""")

  /** Membaca teks isian Nilai. Hasil null jika teks tidak sah. */
  fun parse(type: MeasurementType, text: String): MeasurementValue? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return null
    return when (type) {
      MeasurementType.BLOOD_PRESSURE -> parseBloodPressure(trimmed)
      MeasurementType.BLOOD_SUGAR -> parseSingle(trimmed, maxValue = 2000.0)
      MeasurementType.WEIGHT -> parseSingle(trimmed, maxValue = 1000.0)
    }
  }

  /** Menampilkan nilai tanpa satuan, gaya Indonesia: "130/85", "110", "62,5". */
  fun format(type: MeasurementType, first: Double, second: Double?): String {
    val main = formatNumber(first)
    return if (type == MeasurementType.BLOOD_PRESSURE && second != null) "$main/${formatNumber(second)}" else main
  }

  /** Tekanan darah: dua angka bulat dipisah "/", masing-masing 1 sampai 400. */
  private fun parseBloodPressure(text: String): MeasurementValue? {
    val match = bloodPressurePattern.matchEntire(text) ?: return null
    val systolic = match.groupValues[1].toIntOrNull() ?: return null
    val diastolic = match.groupValues[2].toIntOrNull() ?: return null
    if (systolic !in 1..400 || diastolic !in 1..400) return null
    return MeasurementValue(systolic.toDouble(), diastolic.toDouble())
  }

  /** Satu angka dengan pemisah desimal "," atau ".". Harus lebih dari 0 dan tidak melebihi [maxValue]. */
  private fun parseSingle(text: String, maxValue: Double): MeasurementValue? {
    val normalized = text.replace(',', '.')
    // Hanya boleh ada satu pemisah desimal, dan selain itu hanya angka 0 sampai 9.
    if (normalized.count { it == '.' } > 1) return null
    if (!normalized.all { it == '.' || it in '0'..'9' }) return null
    val value = normalized.toDoubleOrNull() ?: return null
    return if (value > 0.0 && value <= maxValue) MeasurementValue(value, null) else null
  }

  /** Angka dengan satu desimal, dibulatkan setengah ke atas. Angka bulat tampil tanpa desimal. */
  private fun formatNumber(value: Double): String {
    // BigDecimal.valueOf memakai teks desimal dari Double, sehingga 62.45 tetap 62.45 dan tidak jadi 62.4499...
    val rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP)
    return rounded.toPlainString().removeSuffix(".0").replace('.', ',')
  }
}
