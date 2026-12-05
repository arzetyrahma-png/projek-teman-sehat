package id.temansehat.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import id.temansehat.app.R

/**
 * Dosis dan aturan minum dalam satu baris, misalnya "1 tablet, sesudah makan".
 * Jika aturan minum kosong (null), hanya dosisnya yang ditampilkan.
 */
@Composable
fun doseDetail(dose: String, usageRule: String?): String =
  usageRule?.let { stringResource(R.string.dose_detail, dose, it) } ?: dose
