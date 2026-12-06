package id.temansehat.app.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface AppClock {
  fun zone(): ZoneId

  fun instant(): Instant

  fun now(): LocalDateTime = LocalDateTime.ofInstant(instant(), zone())

  fun today(): LocalDate = now().toLocalDate()
}

object SystemAppClock : AppClock {
  override fun zone(): ZoneId = ZoneId.systemDefault()

  override fun instant(): Instant = Instant.now()
}

fun AppClock.minuteTicks(): Flow<LocalDateTime> = flow {
  while (true) {
    val now = now()
    emit(now)
    val nextMinute = now.withSecond(0).withNano(0).plusMinutes(1)
    delay(Duration.between(now, nextMinute).toMillis().coerceAtLeast(1L))
  }
}
