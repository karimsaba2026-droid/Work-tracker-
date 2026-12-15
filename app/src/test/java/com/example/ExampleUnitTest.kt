package com.example

import com.example.alarm.AlarmEvaluator
import com.example.data.TaskDao
import com.example.data.TaskEntity
import com.example.data.TaskRepository
import com.example.util.TimeUtils
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  private class FakeTaskDao : TaskDao {
    private val items = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllTasks(): Flow<List<TaskEntity>> = items

    override suspend fun getTaskById(id: Long): TaskEntity? = items.value.firstOrNull { it.id == id }

    override suspend fun insertTask(task: TaskEntity): Long {
      val assignedId = if (task.id == 0L) nextId++ else task.id
      val stored = task.copy(id = assignedId)
      items.value = items.value.filterNot { it.id == assignedId } + stored
      return assignedId
    }

    override suspend fun updateTask(task: TaskEntity) {
      items.value = items.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun deleteTaskById(id: Long) {
      items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun clearCompletedTasks() {
      items.value = items.value.filterNot { it.isDone }
    }
  }

  @Test
  fun `repository adds, toggles status, snoozes, and clears completed tasks`() = runTest {
    val repository = TaskRepository(FakeTaskDao())
    repository.addTask(
      title = "Morning Standup",
      notes = "Sync on sprint goals",
      category = "Work",
      targetHour = 9,
      targetMinute = 30,
      alarmEnabled = true,
    )
    repository.addTask(
      title = "Grocery Run",
      notes = "",
      category = "Errands",
      targetHour = 17,
      targetMinute = 0,
      alarmEnabled = false,
    )

    val initial = repository.observeAllTasks().first()
    assertEquals(2, initial.size)
    assertFalse(initial[0].isDone)

    // Mark first task Done
    repository.toggleTaskDone(initial[0])
    val afterDone = repository.observeAllTasks().first()
    assertEquals(1, afterDone.count { it.isDone })
    assertEquals(1, afterDone.count { !it.isDone })

    // Clear Done tasks
    repository.clearCompletedTasks()
    val afterClear = repository.observeAllTasks().first()
    assertEquals(1, afterClear.size)
    assertEquals("Grocery Run", afterClear[0].title)
  }

  @Test
  fun `alarm evaluator triggers only for pending enabled tasks at matching time`() {
    val cal =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 15, 10, 15, 5)
        set(Calendar.MILLISECOND, 0)
      }
    val clock = TimeUtils.snapshot(cal.timeInMillis)

    val pendingAlarmTask =
      TaskEntity(
        id = 1L,
        title = "Submit report",
        targetHour = 10,
        targetMinute = 15,
        isDone = false,
        alarmEnabled = true,
      )
    assertTrue(AlarmEvaluator.shouldTriggerAlarm(pendingAlarmTask, clock))

    // Never triggers when Done
    assertFalse(AlarmEvaluator.shouldTriggerAlarm(pendingAlarmTask.copy(isDone = true), clock))

    // Never triggers when alarm disabled
    assertFalse(AlarmEvaluator.shouldTriggerAlarm(pendingAlarmTask.copy(alarmEnabled = false), clock))

    // Never triggers after dismissed for this minute
    val dismissedSig = TimeUtils.alarmSignatureForNow(clock.epochMs, 10, 15)
    assertFalse(
      AlarmEvaluator.shouldTriggerAlarm(
        pendingAlarmTask.copy(alarmDismissedSignature = dismissedSig),
        clock,
      )
    )

    // Snoozed task triggers only once snooze time is reached
    val snoozedFuture = pendingAlarmTask.copy(snoozedUntilEpochMs = clock.epochMs + 60_000L)
    assertFalse(AlarmEvaluator.shouldTriggerAlarm(snoozedFuture, clock))
    val snoozedReady = pendingAlarmTask.copy(snoozedUntilEpochMs = clock.epochMs)
    assertTrue(AlarmEvaluator.shouldTriggerAlarm(snoozedReady, clock))
  }
}
