package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * API 24+ safe local calendar date utilities using YYYY-MM-DD date keys.
 */
object DateUtils {
  private const val KEY_PATTERN = "yyyy-MM-dd"

  fun dateKeyFromMillis(
    millis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = SimpleDateFormat(KEY_PATTERN, Locale.US).apply {
      this.timeZone = timeZone
    }
    return formatter.format(Date(millis))
  }

  /**
   * Returns the last 7 local calendar date keys ordered oldest -> newest (ending with [todayKey]).
   */
  fun lastSevenDateKeys(
    todayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): List<String> {
    val calendar = parseDateKeyToCalendar(todayKey, timeZone)
    calendar.add(Calendar.DAY_OF_MONTH, -6)
    val formatter = SimpleDateFormat(KEY_PATTERN, Locale.US).apply {
      this.timeZone = timeZone
    }
    return List(7) {
      val key = formatter.format(calendar.time)
      calendar.add(Calendar.DAY_OF_MONTH, 1)
      key
    }
  }

  /**
   * Milliseconds remaining from [nowMillis] until the start of the next local calendar day,
   * with a tiny buffer so the rollover check lands cleanly after 00:00:00.
   */
  fun millisUntilNextMidnight(
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Long {
    val calendar = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_MONTH, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 100)
    }
    return (calendar.timeInMillis - nowMillis).coerceAtLeast(1_000L)
  }

  fun formatFullDate(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val date = parseDateKeyToCalendar(dateKey, timeZone).time
    return SimpleDateFormat("EEEE, MMM d", locale).apply {
      this.timeZone = timeZone
    }.format(date)
  }

  fun formatMediumDate(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val date = parseDateKeyToCalendar(dateKey, timeZone).time
    return SimpleDateFormat("EEE, MMM d", locale).apply {
      this.timeZone = timeZone
    }.format(date)
  }

  fun formatShortWeekday(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val date = parseDateKeyToCalendar(dateKey, timeZone).time
    return SimpleDateFormat("EEE", locale).apply {
      this.timeZone = timeZone
    }.format(date)
  }

  fun formatDayOfMonth(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val date = parseDateKeyToCalendar(dateKey, timeZone).time
    return SimpleDateFormat("d", locale).apply {
      this.timeZone = timeZone
    }.format(date)
  }

  fun formatDateRange(
    startKey: String,
    endKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val fmt = SimpleDateFormat("MMM d", locale).apply { this.timeZone = timeZone }
    val start = fmt.format(parseDateKeyToCalendar(startKey, timeZone).time)
    val end = fmt.format(parseDateKeyToCalendar(endKey, timeZone).time)
    return "$start – $end"
  }

  fun formatTime(
    timestampMillis: Long,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    return SimpleDateFormat("h:mm a", locale).apply {
      this.timeZone = timeZone
    }.format(Date(timestampMillis))
  }

  private fun parseDateKeyToCalendar(dateKey: String, timeZone: TimeZone): Calendar {
    val parts = dateKey.split("-")
    return Calendar.getInstance(timeZone).apply {
      clear()
      val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
      val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
      val day = parts.getOrNull(2)?.toIntOrNull() ?: 1
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, 12) // Noon avoids DST boundary shifts when stepping days
    }
  }
}
