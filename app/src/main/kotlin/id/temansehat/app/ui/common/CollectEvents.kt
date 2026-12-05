package id.temansehat.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/** Mengumpulkan kejadian sekali jalan dari ViewModel selama layar terlihat. */
@Composable
fun <T> CollectEvents(events: Flow<T>, onEvent: (T) -> Unit) {
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentOnEvent by rememberUpdatedState(onEvent)
  LaunchedEffect(events, lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { events.collect { currentOnEvent(it) } }
  }
}
