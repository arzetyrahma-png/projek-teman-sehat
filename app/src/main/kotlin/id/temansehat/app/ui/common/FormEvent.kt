package id.temansehat.app.ui.common

import androidx.annotation.StringRes

sealed interface FormEvent {
  data class Done(@StringRes val messageRes: Int) : FormEvent

  data object SaveFailed : FormEvent
}
