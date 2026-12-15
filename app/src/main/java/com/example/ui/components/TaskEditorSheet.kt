package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTaskColors
import com.example.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
  editingTask: TaskEntity?,
  onDismiss: () -> Unit,
  onSave: (title: String, notes: String, category: String, hour: Int, minute: Int, alarmEnabled: Boolean) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val defaultTime = remember(editingTask) {
    if (editingTask != null) {
      editingTask.targetHour to editingTask.targetMinute
    } else {
      TimeUtils.defaultNewTaskTime()
    }
  }

  var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
  var notes by remember(editingTask) { mutableStateOf(editingTask?.notes ?: "") }
  var category by remember(editingTask) {
    mutableStateOf(editingTask?.category ?: TaskCategory.PERSONAL.label)
  }
  var selectedHour by remember(editingTask) { mutableIntStateOf(defaultTime.first) }
  var selectedMinute by remember(editingTask) { mutableIntStateOf(defaultTime.second) }
  var alarmEnabled by remember(editingTask) { mutableStateOf(editingTask?.alarmEnabled ?: true) }
  var showTitleError by remember { mutableStateOf(false) }
  var showTimePickerDialog by remember { mutableStateOf(false) }

  val taskColors = LocalTaskColors.current

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            if (editingTask == null) stringResource(R.string.add_task)
            else stringResource(R.string.edit_task),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_task_editor_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close editor",
          )
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          if (showTitleError && it.isNotBlank()) showTitleError = false
        },
        label = { Text("Task title *") },
        placeholder = { Text("e.g., Review Q4 roadmap, Morning run") },
        isError = showTitleError,
        supportingText =
          if (showTitleError) {
            { Text("Please enter a task title") }
          } else null,
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
      )

      // Category Selector
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Category",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TaskCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat.label,
              onClick = { category = cat.label },
              label = { Text(cat.label) },
              modifier = Modifier.testTag("category_chip_${cat.label.lowercase()}"),
            )
          }
        }
      }

      // Optional Notes
      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Notes (optional)") },
        placeholder = { Text("Add context, links, or sub-steps...") },
        minLines = 2,
        maxLines = 4,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        keyboardActions = KeyboardActions(onDone = {}),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_notes_input"),
      )

      // Target Completion Time Picker Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, taskColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Target completion time",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = TimeUtils.formatHourMinute(selectedHour, selectedMinute),
                style =
                  MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            OutlinedButton(
              onClick = { showTimePickerDialog = true },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp).testTag("pick_time_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Pick Time")
            }
          }

          // Quick relative time presets for fast scheduling & easy alarm testing
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(1 to "In 1m", 15 to "+15m", 30 to "+30m", 60 to "+1h").forEach { (mins, label) ->
              FilterChip(
                selected = false,
                onClick = {
                  val (h, m) = TimeUtils.addMinutesToNow(mins)
                  selectedHour = h
                  selectedMinute = m
                },
                label = {
                  Text(
                    text = label,
                    style =
                      MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                      ),
                  )
                },
                modifier = Modifier.testTag("quick_time_$mins"),
              )
            }
          }
        }
      }

      // Alarm Reminder Toggle
      Surface(
        shape = RoundedCornerShape(16.dp),
        color =
          if (alarmEnabled) taskColors.pendingContainer.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, taskColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
          ) {
            Icon(
              imageVector =
                if (alarmEnabled) Icons.Filled.NotificationsActive
                else Icons.Filled.NotificationsOff,
              contentDescription = null,
              tint =
                if (alarmEnabled) taskColors.pendingAccent
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Enable alarm reminder",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Plays chime & modal alert if still Pending",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Switch(
            checked = alarmEnabled,
            onCheckedChange = { alarmEnabled = it },
            modifier = Modifier.testTag("alarm_toggle_switch"),
          )
        }
      }

      Button(
        onClick = {
          if (title.isBlank()) {
            showTitleError = true
          } else {
            onSave(title, notes, category, selectedHour, selectedMinute, alarmEnabled)
          }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_task_button"),
      ) {
        Text(
          text = if (editingTask == null) "Add Daily Task" else "Save Changes",
          style = MaterialTheme.typography.titleMedium,
        )
      }
    }
  }

  if (showTimePickerDialog) {
    val pickerState =
      rememberTimePickerState(
        initialHour = selectedHour,
        initialMinute = selectedMinute,
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePickerDialog = false },
      confirmButton = {
        TextButton(
          onClick = {
            selectedHour = pickerState.hour
            selectedMinute = pickerState.minute
            showTimePickerDialog = false
          },
          modifier = Modifier.testTag("confirm_time_picker_button"),
        ) {
          Text("Set Time")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePickerDialog = false }) { Text("Cancel") }
      },
      title = { Text("Select target time") },
      text = { TimePicker(state = pickerState) },
    )
  }
}
