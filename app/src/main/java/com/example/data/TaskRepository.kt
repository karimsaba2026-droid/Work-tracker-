package com.example.data

import com.example.util.TimeUtils
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

  fun observeAllTasks(): Flow<List<TaskEntity>> = taskDao.observeAllTasks()

  suspend fun addTask(
    title: String,
    notes: String,
    category: String,
    targetHour: Int,
    targetMinute: Int,
    alarmEnabled: Boolean,
  ): Long {
    val cleanTitle = title.trim()
    val cleanNotes = notes.trim()
    val entity =
      TaskEntity(
        title = cleanTitle,
        notes = cleanNotes,
        category = category,
        targetHour = targetHour.coerceIn(0, 23),
        targetMinute = targetMinute.coerceIn(0, 59),
        isDone = false,
        alarmEnabled = alarmEnabled,
        snoozedUntilEpochMs = null,
        alarmDismissedSignature = null,
        createdAtEpochMs = System.currentTimeMillis(),
      )
    return taskDao.insertTask(entity)
  }

  suspend fun updateTaskDetails(
    existing: TaskEntity,
    title: String,
    notes: String,
    category: String,
    targetHour: Int,
    targetMinute: Int,
    alarmEnabled: Boolean,
  ) {
    val timeChanged =
      existing.targetHour != targetHour || existing.targetMinute != targetMinute
    val reEnabledAlarm = !existing.alarmEnabled && alarmEnabled
    val resetAlarmState = timeChanged || reEnabledAlarm
    taskDao.updateTask(
      existing.copy(
        title = title.trim(),
        notes = notes.trim(),
        category = category,
        targetHour = targetHour.coerceIn(0, 23),
        targetMinute = targetMinute.coerceIn(0, 59),
        alarmEnabled = alarmEnabled,
        snoozedUntilEpochMs = if (resetAlarmState) null else existing.snoozedUntilEpochMs,
        alarmDismissedSignature =
          if (resetAlarmState) null else existing.alarmDismissedSignature,
      )
    )
  }

  suspend fun toggleTaskDone(task: TaskEntity) {
    val newDone = !task.isDone
    taskDao.updateTask(
      task.copy(
        isDone = newDone,
        snoozedUntilEpochMs = if (newDone) null else task.snoozedUntilEpochMs,
      )
    )
  }

  suspend fun toggleTaskAlarm(task: TaskEntity) {
    val newAlarmEnabled = !task.alarmEnabled
    taskDao.updateTask(
      task.copy(
        alarmEnabled = newAlarmEnabled,
        snoozedUntilEpochMs = null,
        // Clear dismissed signature when user explicitly re-enables alarm
        alarmDismissedSignature = if (newAlarmEnabled) null else task.alarmDismissedSignature,
      )
    )
  }

  suspend fun snoozeTaskAlarm(task: TaskEntity, nowMs: Long, snoozeMinutes: Int = 5) {
    val snoozeTargetMs = nowMs + snoozeMinutes * 60_000L
    taskDao.updateTask(
      task.copy(
        snoozedUntilEpochMs = snoozeTargetMs,
        alarmDismissedSignature = TimeUtils.alarmSignatureForNow(nowMs, task.targetHour, task.targetMinute),
      )
    )
  }

  suspend fun dismissTaskAlarm(task: TaskEntity, nowMs: Long) {
    taskDao.updateTask(
      task.copy(
        snoozedUntilEpochMs = null,
        alarmDismissedSignature = TimeUtils.alarmSignatureForNow(nowMs, task.targetHour, task.targetMinute),
      )
    )
  }

  suspend fun completeTaskFromAlarm(task: TaskEntity, nowMs: Long) {
    taskDao.updateTask(
      task.copy(
        isDone = true,
        snoozedUntilEpochMs = null,
        alarmDismissedSignature = TimeUtils.alarmSignatureForNow(nowMs, task.targetHour, task.targetMinute),
      )
    )
  }

  suspend fun deleteTask(id: Long) {
    taskDao.deleteTaskById(id)
  }

  suspend fun restoreTask(task: TaskEntity) {
    taskDao.insertTask(task)
  }

  suspend fun clearCompletedTasks() {
    taskDao.clearCompletedTasks()
  }
}
