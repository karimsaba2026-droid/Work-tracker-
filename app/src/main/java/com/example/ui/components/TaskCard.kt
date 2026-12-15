package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTaskColors
import com.example.util.TimeUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
  task: TaskEntity,
  onToggleDone: () -> Unit,
  onToggleAlarm: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val taskColors = LocalTaskColors.current
  val statusAccent by
    animateColorAsState(
      targetValue = if (task.isDone) taskColors.doneAccent else taskColors.pendingAccent,
      label = "status_accent",
    )
  val statusContainer by
    animateColorAsState(
      targetValue = if (task.isDone) taskColors.doneContainer else taskColors.pendingContainer,
      label = "status_container",
    )
  val statusOnContainer by
    animateColorAsState(
      targetValue =
        if (task.isDone) taskColors.onDoneContainer else taskColors.onPendingContainer,
      label = "status_on_container",
    )
  val checkScale by
    animateFloatAsState(
      targetValue = if (task.isDone) 1f else 0.92f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "check_scale",
    )

  Surface(
    shape = RoundedCornerShape(18.dp),
    color =
      if (task.isDone) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (task.isDone) taskColors.cardBorder.copy(alpha = 0.65f) else taskColors.cardBorder,
      ),
    shadowElevation = if (task.isDone) 0.dp else 2.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onEdit)
        .testTag("task_item_card_${task.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      // Interactive completion checkbox with 48dp touch target
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleDone)
            .testTag("task_toggle_done_${task.id}"),
      ) {
        Surface(
          shape = CircleShape,
          color = if (task.isDone) taskColors.doneAccent else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = 2.dp,
              color = if (task.isDone) taskColors.doneAccent else taskColors.pendingAccent,
            ),
          modifier = Modifier.size(26.dp).scale(checkScale),
        ) {
          if (task.isDone) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = stringResource(R.string.status_done),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      // Main Task Body
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Status Badge ("Pending" vs "Done") + Category Pill
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = statusContainer,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(6.dp).clip(CircleShape).background(statusAccent)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text =
                    if (task.isDone) stringResource(R.string.status_done)
                    else stringResource(R.string.status_pending),
                  style = MaterialTheme.typography.labelSmall,
                  color = statusOnContainer,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = task.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              )
            }
          }

          // Edit & Delete quick actions
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onEdit,
              modifier = Modifier.size(40.dp).testTag("task_edit_button_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit task",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
            IconButton(
              onClick = onDelete,
              modifier = Modifier.size(40.dp).testTag("task_delete_button_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete task",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = task.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.alpha(if (task.isDone) 0.58f else 1f),
        )

        if (task.notes.isNotBlank()) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = task.notes,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(if (task.isDone) 0.55f else 0.9f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Time + Alarm Toggle Row
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          // Target Completion Time Pill
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (task.isDone) 0.45f else 0.85f),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = "Target time",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = TimeUtils.formatHourMinute(task.targetHour, task.targetMinute),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily
                  ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          // Interactive Alarm Toggle Pill
          val alarmActive = task.alarmEnabled && !task.isDone
          Surface(
            shape = RoundedCornerShape(10.dp),
            color =
              when {
                task.isDone -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                task.alarmEnabled -> taskColors.pendingContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
              },
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggleAlarm)
                .testTag("task_toggle_alarm_${task.id}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector =
                  if (task.alarmEnabled) Icons.Filled.NotificationsActive
                  else Icons.Filled.NotificationsOff,
                contentDescription =
                  if (task.alarmEnabled) "Alarm enabled, tap to disable"
                  else "Alarm disabled, tap to enable",
                tint =
                  when {
                    task.isDone -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    task.alarmEnabled -> taskColors.pendingAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text =
                  when {
                    task.isDone && task.alarmEnabled -> "Alarm muted (Done)"
                    alarmActive -> "Alarm On"
                    else -> "Alarm Off"
                  },
                style = MaterialTheme.typography.labelMedium,
                color =
                  when {
                    task.isDone -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    task.alarmEnabled -> taskColors.onPendingContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
              )
            }
          }

          // Snoozed Indicator
          if (!task.isDone && task.alarmEnabled && task.snoozedUntilEpochMs != null) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = taskColors.alarmContainer,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Snooze,
                  contentDescription = "Snoozed",
                  tint = taskColors.alarmAccent,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Snoozed to ${TimeUtils.formatEpochTime(task.snoozedUntilEpochMs)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = taskColors.onAlarmContainer,
                )
              }
            }
          }
        }
      }
    }
  }
}
