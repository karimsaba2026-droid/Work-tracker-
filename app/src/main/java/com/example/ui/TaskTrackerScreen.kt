package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TaskEntity
import com.example.data.TaskFilter
import com.example.ui.components.AlarmAlertDialog
import com.example.ui.components.DashboardHeader
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TaskCard
import com.example.ui.components.TaskEditorSheet
import com.example.ui.theme.LocalTaskColors
import kotlinx.coroutines.launch

@Composable
fun TaskTrackerScreen(viewModel: TaskViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var isEditorOpen by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
  var showClearDoneConfirm by remember { mutableStateOf(false) }

  fun openNewTaskEditor() {
    editingTask = null
    isEditorOpen = true
  }

  fun openEditTaskEditor(task: TaskEntity) {
    editingTask = task
    isEditorOpen = true
  }

  fun handleDeleteTask(task: TaskEntity) {
    viewModel.deleteTask(task)
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result =
        snackbarHostState.showSnackbar(
          message = "Deleted \"${task.title}\"",
          actionLabel = "Undo",
          duration = SnackbarDuration.Short,
        )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.undoDelete()
      } else {
        viewModel.clearUndoTask()
      }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = ::openNewTaskEditor,
        icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
        text = { Text(text = stringResource(R.string.add_task)) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.testTag("add_task_fab"),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding)
    ) {
      val isWideLayout = maxWidth >= 720.dp

      if (isWideLayout) {
        // Two-pane tablet / foldable / desktop layout
        Row(
          modifier =
            Modifier.fillMaxSize()
              .padding(horizontal = 24.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier = Modifier.widthIn(min = 300.dp, max = 380.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            DashboardHeader(
              clock = state.clock,
              totalCount = state.totalCount,
              pendingCount = state.pendingCount,
              doneCount = state.doneCount,
              isSoundMuted = state.isSoundMuted,
              onToggleSoundMuted = viewModel::toggleSoundMuted,
              onClearDone = { showClearDoneConfirm = true },
            )
          }

          Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            FilterSegmentedBar(
              selectedFilter = state.selectedFilter,
              totalCount = state.totalCount,
              pendingCount = state.pendingCount,
              doneCount = state.doneCount,
              onSelectFilter = viewModel::selectFilter,
            )

            TaskListPane(
              tasks = state.filteredTasks,
              selectedFilter = state.selectedFilter,
              onAddTaskClick = ::openNewTaskEditor,
              onToggleDone = viewModel::toggleTaskDone,
              onToggleAlarm = viewModel::toggleTaskAlarm,
              onEdit = ::openEditTaskEditor,
              onDelete = ::handleDeleteTask,
              modifier = Modifier.weight(1f),
            )
          }
        }
      } else {
        // Compact mobile layout (centered max 600.dp for clean proportions)
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
            contentPadding =
              PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = "dashboard_header") {
              DashboardHeader(
                clock = state.clock,
                totalCount = state.totalCount,
                pendingCount = state.pendingCount,
                doneCount = state.doneCount,
                isSoundMuted = state.isSoundMuted,
                onToggleSoundMuted = viewModel::toggleSoundMuted,
                onClearDone = { showClearDoneConfirm = true },
              )
            }

            item(key = "filter_bar") {
              FilterSegmentedBar(
                selectedFilter = state.selectedFilter,
                totalCount = state.totalCount,
                pendingCount = state.pendingCount,
                doneCount = state.doneCount,
                onSelectFilter = viewModel::selectFilter,
              )
            }

            if (state.filteredTasks.isEmpty()) {
              item(key = "empty_state") {
                AnimatedVisibility(
                  visible = true,
                  enter = fadeIn(),
                  exit = fadeOut(),
                ) {
                  EmptyStateView(
                    filter = state.selectedFilter,
                    onAddTaskClick = ::openNewTaskEditor,
                  )
                }
              }
            } else {
              items(items = state.filteredTasks, key = { it.id }) { task ->
                TaskCard(
                  task = task,
                  onToggleDone = { viewModel.toggleTaskDone(task) },
                  onToggleAlarm = { viewModel.toggleTaskAlarm(task) },
                  onEdit = { openEditTaskEditor(task) },
                  onDelete = { handleDeleteTask(task) },
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }
  }

  if (isEditorOpen) {
    TaskEditorSheet(
      editingTask = editingTask,
      onDismiss = {
        isEditorOpen = false
        editingTask = null
      },
      onSave = { title, notes, category, hour, minute, alarmEnabled ->
        val current = editingTask
        if (current == null) {
          viewModel.addTask(title, notes, category, hour, minute, alarmEnabled)
        } else {
          viewModel.updateTask(current, title, notes, category, hour, minute, alarmEnabled)
        }
        isEditorOpen = false
        editingTask = null
      },
    )
  }

  if (showClearDoneConfirm) {
    AlertDialog(
      onDismissRequest = { showClearDoneConfirm = false },
      title = { Text("Clear completed tasks?") },
      text = {
        Text("This will permanently remove ${state.doneCount} completed task(s) from your list.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearCompletedTasks()
            showClearDoneConfirm = false
          },
          modifier = Modifier.testTag("confirm_clear_done_button"),
        ) {
          Text("Clear Done", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDoneConfirm = false }) { Text("Cancel") }
      },
    )
  }

  val ringingTask = state.ringingTask
  if (ringingTask != null) {
    AlarmAlertDialog(
      task = ringingTask,
      queuedCount = state.queuedAlarmCount,
      onSnooze = {
        viewModel.snoozeActiveAlarm(5)
        scope.launch {
          snackbarHostState.showSnackbar("Snoozed \"${ringingTask.title}\" for 5 minutes")
        }
      },
      onDismiss = { viewModel.dismissActiveAlarm() },
      onMarkDone = { viewModel.completeTaskFromAlarm() },
    )
  }
}

@Composable
private fun TaskListPane(
  tasks: List<TaskEntity>,
  selectedFilter: TaskFilter,
  onAddTaskClick: () -> Unit,
  onToggleDone: (TaskEntity) -> Unit,
  onToggleAlarm: (TaskEntity) -> Unit,
  onEdit: (TaskEntity) -> Unit,
  onDelete: (TaskEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (tasks.isEmpty()) {
    EmptyStateView(
      filter = selectedFilter,
      onAddTaskClick = onAddTaskClick,
      modifier = modifier,
    )
  } else {
    LazyColumn(
      modifier = modifier.fillMaxWidth(),
      contentPadding = PaddingValues(bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(items = tasks, key = { it.id }) { task ->
        TaskCard(
          task = task,
          onToggleDone = { onToggleDone(task) },
          onToggleAlarm = { onToggleAlarm(task) },
          onEdit = { onEdit(task) },
          onDelete = { onDelete(task) },
          modifier = Modifier.animateItem(),
        )
      }
    }
  }
}

@Composable
private fun FilterSegmentedBar(
  selectedFilter: TaskFilter,
  totalCount: Int,
  pendingCount: Int,
  doneCount: Int,
  onSelectFilter: (TaskFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  val taskColors = LocalTaskColors.current
  val items =
    listOf(
      Triple(TaskFilter.ALL, "${stringResource(R.string.filter_all)} ($totalCount)", "filter_tab_all"),
      Triple(
        TaskFilter.PENDING,
        "${stringResource(R.string.filter_pending)} ($pendingCount)",
        "filter_tab_pending",
      ),
      Triple(TaskFilter.DONE, "${stringResource(R.string.filter_done)} ($doneCount)", "filter_tab_done"),
    )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, taskColors.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items.forEach { (filter, label, tag) ->
        val selected = selectedFilter == filter
        Surface(
          shape = RoundedCornerShape(12.dp),
          color =
            if (selected) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f),
          shadowElevation = if (selected) 2.dp else 0.dp,
          onClick = { onSelectFilter(filter) },
          modifier =
            Modifier.weight(1f)
              .height(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .testTag(tag),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
