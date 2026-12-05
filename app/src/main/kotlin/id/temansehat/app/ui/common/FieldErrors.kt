package id.temansehat.app.ui.common

import androidx.annotation.StringRes
import id.temansehat.app.R
import id.temansehat.app.domain.FieldError

/** Teks galat untuk setiap [FieldError]. VALUE_INVALID memakai format dengan contoh nilai. */
@StringRes
fun FieldError.messageRes(): Int =
  when (this) {
    FieldError.REQUIRED -> R.string.error_required
    FieldError.END_BEFORE_START -> R.string.error_end_before_start
    FieldError.DATE_PAST -> R.string.error_date_past
    FieldError.TIME_DUPLICATE -> R.string.error_time_duplicate
    FieldError.VALUE_INVALID -> R.string.error_value_invalid
  }
