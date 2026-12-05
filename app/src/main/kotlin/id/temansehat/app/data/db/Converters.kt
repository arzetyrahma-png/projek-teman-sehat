package id.temansehat.app.data.db

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/** Mengubah tipe waktu Java ke angka untuk disimpan di SQLite, dan sebaliknya. */
class Converters {
  @TypeConverter fun localDateToLong(value: LocalDate?): Long? = value?.toEpochDay()

  @TypeConverter fun longToLocalDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

  @TypeConverter fun localTimeToInt(value: LocalTime?): Int? = value?.toSecondOfDay()

  @TypeConverter fun intToLocalTime(value: Int?): LocalTime? = value?.let { LocalTime.ofSecondOfDay(it.toLong()) }

  @TypeConverter fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()

  @TypeConverter fun longToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

  /**
   * Waktu setempat disimpan sebagai detik tanpa zona waktu.
   * UTC di sini hanya cara menghitung angka, bukan zona waktu sebenarnya.
   */
  @TypeConverter fun localDateTimeToLong(value: LocalDateTime?): Long? = value?.toEpochSecond(ZoneOffset.UTC)

  @TypeConverter
  fun longToLocalDateTime(value: Long?): LocalDateTime? = value?.let { LocalDateTime.ofEpochSecond(it, 0, ZoneOffset.UTC) }
}
