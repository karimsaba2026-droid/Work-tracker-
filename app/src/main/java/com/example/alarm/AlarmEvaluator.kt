package com.example.alarm

import com.example.data.TaskEntity
import com.example.util.ClockSnapshot
import com.example.util.TimeUtils

object AlarmEvaluator {

  fun shouldTriggerAlarm(task: TaskEntity, clock: ClockSnapshot): Boolean {
    if (task.isDone) return false
    if (!task.alarmEnabled) return false

    val snoozedUntil = task.snoozedUntilEpochMs
    if (snoozedUntil != null) {
      return clock.epochMs >= snoozedUntil
    }

    val currentSignature =
      TimeUtils.alarmSignatureForNow(clock.epochMs, task.targetHour, task.targetMinute)
    if (task.alarmDismissedSignature == currentSignature) {
      return false
    }

    return task.targetHour == clock.hour && task.targetMinute == clock.minute
  }
}
