package id.temansehat.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import id.temansehat.app.R
import id.temansehat.app.data.db.MeasurementType

/** Ikon untuk setiap jenis pengukuran, dipakai di daftar dan di Riwayat. */
internal fun MeasurementType.icon(): ImageVector =
  when (this) {
    MeasurementType.BLOOD_PRESSURE -> Icons.Outlined.MonitorHeart
    MeasurementType.BLOOD_SUGAR -> Icons.Outlined.WaterDrop
    MeasurementType.WEIGHT -> Icons.Outlined.Scale
  }

/** Teks label untuk setiap jenis pengukuran, dipakai di daftar dan di formulir. */
@StringRes
internal fun MeasurementType.labelRes(): Int =
  when (this) {
    MeasurementType.BLOOD_PRESSURE -> R.string.measurement_type_blood_pressure
    MeasurementType.BLOOD_SUGAR -> R.string.measurement_type_blood_sugar
    MeasurementType.WEIGHT -> R.string.measurement_type_weight
  }

/** Satuan dari resource, supaya teks satuan tetap lewat stringResource. */
@StringRes
internal fun MeasurementType.unitRes(): Int =
  when (this) {
    MeasurementType.BLOOD_PRESSURE -> R.string.unit_mmhg
    MeasurementType.BLOOD_SUGAR -> R.string.unit_mgdl
    MeasurementType.WEIGHT -> R.string.unit_kg
  }
