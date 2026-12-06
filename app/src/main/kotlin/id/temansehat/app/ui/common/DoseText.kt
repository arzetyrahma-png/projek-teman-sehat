package id.temansehat.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import id.temansehat.app.R

@Composable
fun doseDetail(dose: String, usageRule: String?): String =
  usageRule?.let { stringResource(R.string.dose_detail, dose, it) } ?: dose
