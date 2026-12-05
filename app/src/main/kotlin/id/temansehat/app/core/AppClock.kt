package id.temansehat.app.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Sumber waktu aplikasi. Semua kode membaca waktu lewat antarmuka ini, bukan langsung dari sistem,
 * supaya bisa diuji dengan waktu buatan.
 */
interface AppClock {
  /** Zona waktu ponsel saat ini. Bisa berubah jika pengguna pindah zona waktu. */
  fun zone(): ZoneId

  fun instant(): Instant

  /** Tanggal dan jam setempat sekarang. */
  fun now(): LocalDateTime = LocalDateTime.ofInstant(instant(), zone())

  fun today(): LocalDate = now().toLocalDate()
}

/** Jam sistem ponsel. */
object SystemAppClock : AppClock {
  override fun zone(): ZoneId = ZoneId.systemDefault()

  override fun instant(): Instant = Instant.now()
}

/**
 * Mengeluarkan waktu sekarang segera, lalu setiap pergantian menit.
 * Dipakai layar yang harus berubah saat jadwal tiba, misalnya tombol "Tandai sudah diminum" di Beranda.
 */
fun AppClock.minuteTicks(): Flow<LocalDateTime> = flow {
  while (true) {
    val now = now()
    emit(now)
    val nextMinute = now.withSecond(0).withNano(0).plusMinutes(1)
    delay(Duration.between(now, nextMinute).toMillis().coerceAtLeast(1L))
  }
}
