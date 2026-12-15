package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ClockSnapshot(
  val epochMs: Long,
  val year: Int,
  val dayOfYear: Int,
  val hour: Int,
  val minute: Int,
  val second: Int,
  val formattedTimeWithSeconds: String,
  val formattedDateLabel: String,
)

object TimeUtils {

  fun snapshot(epochMs: Long = System.currentTimeMillis()): ClockSnapshot {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    val timeFormatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
    val dateFormatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    val date = Date(epochMs)
    return ClockSnapshot(
      epochMs = epochMs,
      year = cal.get(Calendar.YEAR),
      dayOfYear = cal.get(Calendar.DAY_OF_YEAR),
      hour = cal.get(Calendar.HOUR_OF_DAY),
      minute = cal.get(Calendar.MINUTE),
      second = cal.get(Calendar.SECOND),
      formattedTimeWithSeconds = timeFormatter.format(date),
      formattedDateLabel = dateFormatter.format(date),
    )
  }

  fun formatHourMinute(hour: Int, minute: Int): String {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
      }
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
  }

  fun formatEpochTime(epochMs: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochMs))
  }

  fun alarmSignatureForNow(nowMs: Long, targetHour: Int, targetMinute: Int): String {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
    val year = cal.get(Calendar.YEAR)
    val day = cal.get(Calendar.DAY_OF_YEAR)
    return String.format(Locale.US, "%04d-%03d|%02d:%02d", year, day, targetHour, targetMinute)
  }

  fun defaultNewTaskTime(nowMs: Long = System.currentTimeMillis()): Pair<Int, Int> {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMs
      add(Calendar.MINUTE, 15)
    }
    return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
  }

  fun addMinutesToNow(minutes: Int, nowMs: Long = System.currentTimeMillis()): Pair<Int, Int> {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMs
      add(Calendar.MINUTE, minutes)
    }
    return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
  }
}
