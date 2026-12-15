package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmEvaluator
import com.example.alarm.AlarmSoundPlayer
import com.example.data.TaskEntity
import com.example.data.TaskFilter
import com.example.data.TaskRepository
import com.example.util.ClockSnapshot
import com.example.util.TimeUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TaskUiState(
  val allTasks: List<TaskEntity> = emptyList(),
  val filteredTasks: List<TaskEntity> = emptyList(),
  val selectedFilter: TaskFilter = TaskFilter.ALL,
  val totalCount: Int = 0,
  val pendingCount: Int = 0,
  val doneCount: Int = 0,
  val clock: ClockSnapshot = TimeUtils.snapshot(),
  val ringingTask: TaskEntity? = null,
  val queuedAlarmCount: Int = 0,
  val isSoundMuted: Boolean = false,
  val lastDeletedTask: TaskEntity? = null,
)

class TaskViewModel(
  private val repository: TaskRepository,
  private val alarmSoundPlayer: AlarmSoundPlayer,
  private val timeProvider: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

  private val selectedFilter = MutableStateFlow(TaskFilter.ALL)
  private val clockSnapshot = MutableStateFlow(TimeUtils.snapshot(timeProvider()))
  private val ringingTaskId = MutableStateFlow<Long?>(null)
  private val isSoundMuted = MutableStateFlow(false)
  private val lastDeletedTask = MutableStateFlow<TaskEntity?>(null)

  private val latestTasks = MutableStateFlow<List<TaskEntity>>(emptyList())

  private data class AlarmMeta(
    val clock: ClockSnapshot,
    val ringingId: Long?,
    val isMuted: Boolean,
    val lastDeleted: TaskEntity?,
  )

  private val alarmMetaFlow =
    combine(clockSnapshot, ringingTaskId, isSoundMuted, lastDeletedTask) {
      clock,
      ringingId,
      muted,
      deleted ->
      AlarmMeta(clock = clock, ringingId = ringingId, isMuted = muted, lastDeleted = deleted)
    }

  val uiState: StateFlow<TaskUiState> =
    combine(repository.observeAllTasks(), selectedFilter, alarmMetaFlow) { tasks, filter, meta ->
        latestTasks.value = tasks
        val pendingCount = tasks.count { !it.isDone }
        val doneCount = tasks.count { it.isDone }
        val filtered =
          when (filter) {
            TaskFilter.ALL -> tasks
            TaskFilter.PENDING -> tasks.filter { !it.isDone }
            TaskFilter.DONE -> tasks.filter { it.isDone }
          }
        val activeRingingTask =
          meta.ringingId?.let { id -> tasks.firstOrNull { it.id == id && !it.isDone && it.alarmEnabled } }
        val dueAlarmsCount = tasks.count { AlarmEvaluator.shouldTriggerAlarm(it, meta.clock) }

        TaskUiState(
          allTasks = tasks,
          filteredTasks = filtered,
          selectedFilter = filter,
          totalCount = tasks.size,
          pendingCount = pendingCount,
          doneCount = doneCount,
          clock = meta.clock,
          ringingTask = activeRingingTask,
          queuedAlarmCount = (dueAlarmsCount - if (activeRingingTask != null) 1 else 0).coerceAtLeast(0),
          isSoundMuted = meta.isMuted,
          lastDeletedTask = meta.lastDeleted,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskUiState(clock = TimeUtils.snapshot(timeProvider())),
      )

  init {
    startClockMonitor()
  }

  private fun startClockMonitor() {
    viewModelScope.launch {
      while (isActive) {
        val nowMs = timeProvider()
        val snap = TimeUtils.snapshot(nowMs)
        clockSnapshot.value = snap
        evaluateAlarms(snap)
        delay(500L)
      }
    }
  }

  private fun evaluateAlarms(clock: ClockSnapshot) {
    val tasks = latestTasks.value
    val currentRingingId = ringingTaskId.value

    // If the currently ringing task was marked Done, deleted, or had alarm disabled, clear it
    if (currentRingingId != null) {
      val stillValid =
        tasks.any { it.id == currentRingingId && !it.isDone && it.alarmEnabled }
      if (!stillValid) {
        ringingTaskId.value = null
        alarmSoundPlayer.stop()
      } else {
        return
      }
    }

    val nextDue = tasks.firstOrNull { AlarmEvaluator.shouldTriggerAlarm(it, clock) }
    if (nextDue != null) {
      ringingTaskId.value = nextDue.id
      if (!isSoundMuted.value) {
        alarmSoundPlayer.startLoop()
      }
    }
  }

  fun selectFilter(filter: TaskFilter) {
    selectedFilter.value = filter
  }

  fun toggleSoundMuted() {
    val nextMuted = !isSoundMuted.value
    isSoundMuted.value = nextMuted
    if (nextMuted) {
      alarmSoundPlayer.stop()
    } else if (ringingTaskId.value != null) {
      alarmSoundPlayer.startLoop()
    }
  }

  fun addTask(
    title: String,
    notes: String,
    category: String,
    targetHour: Int,
    targetMinute: Int,
    alarmEnabled: Boolean,
  ) {
    if (title.isBlank()) return
    viewModelScope.launch {
      repository.addTask(
        title = title,
        notes = notes,
        category = category,
        targetHour = targetHour,
        targetMinute = targetMinute,
        alarmEnabled = alarmEnabled,
      )
    }
  }

  fun updateTask(
    existing: TaskEntity,
    title: String,
    notes: String,
    category: String,
    targetHour: Int,
    targetMinute: Int,
    alarmEnabled: Boolean,
  ) {
    if (title.isBlank()) return
    viewModelScope.launch {
      repository.updateTaskDetails(
        existing = existing,
        title = title,
        notes = notes,
        category = category,
        targetHour = targetHour,
        targetMinute = targetMinute,
        alarmEnabled = alarmEnabled,
      )
    }
  }

  fun toggleTaskDone(task: TaskEntity) {
    viewModelScope.launch {
      repository.toggleTaskDone(task)
      if (ringingTaskId.value == task.id && !task.isDone) {
        ringingTaskId.value = null
        alarmSoundPlayer.stop()
      }
    }
  }

  fun toggleTaskAlarm(task: TaskEntity) {
    viewModelScope.launch {
      repository.toggleTaskAlarm(task)
      if (ringingTaskId.value == task.id && task.alarmEnabled) {
        ringingTaskId.value = null
        alarmSoundPlayer.stop()
      }
    }
  }

  fun deleteTask(task: TaskEntity) {
    lastDeletedTask.value = task
    viewModelScope.launch {
      repository.deleteTask(task.id)
      if (ringingTaskId.value == task.id) {
        ringingTaskId.value = null
        alarmSoundPlayer.stop()
      }
    }
  }

  fun undoDelete() {
    val deleted = lastDeletedTask.value ?: return
    lastDeletedTask.value = null
    viewModelScope.launch { repository.restoreTask(deleted) }
  }

  fun clearUndoTask() {
    lastDeletedTask.value = null
  }

  fun clearCompletedTasks() {
    viewModelScope.launch { repository.clearCompletedTasks() }
  }

  fun snoozeActiveAlarm(minutes: Int = 5) {
    val task = uiState.value.ringingTask ?: return
    val nowMs = timeProvider()
    ringingTaskId.value = null
    alarmSoundPlayer.stop()
    viewModelScope.launch { repository.snoozeTaskAlarm(task, nowMs, minutes) }
  }

  fun dismissActiveAlarm() {
    val task = uiState.value.ringingTask ?: return
    val nowMs = timeProvider()
    ringingTaskId.value = null
    alarmSoundPlayer.stop()
    viewModelScope.launch { repository.dismissTaskAlarm(task, nowMs) }
  }

  fun completeTaskFromAlarm() {
    val task = uiState.value.ringingTask ?: return
    val nowMs = timeProvider()
    ringingTaskId.value = null
    alarmSoundPlayer.stop()
    viewModelScope.launch { repository.completeTaskFromAlarm(task, nowMs) }
  }

  override fun onCleared() {
    super.onCleared()
    alarmSoundPlayer.stop()
  }

  companion object {
    fun factory(
      repository: TaskRepository,
      alarmSoundPlayer: AlarmSoundPlayer,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return TaskViewModel(repository, alarmSoundPlayer) as T
        }
      }
  }
}
