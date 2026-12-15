package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTaskColors
import com.example.util.ClockSnapshot

@Composable
fun DashboardHeader(
  clock: ClockSnapshot,
  totalCount: Int,
  pendingCount: Int,
  doneCount: Int,
  isSoundMuted: Boolean,
  onToggleSoundMuted: () -> Unit,
  onClearDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val taskColors = LocalTaskColors.current
  val gridColor = taskColors.subtleGridTint
  val pulseTransition = rememberInfiniteTransition(label = "live_dot")
  val dotAlpha by
    pulseTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "dot_alpha",
    )

  val progressTarget = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
  val animatedProgress by
    animateFloatAsState(
      targetValue = progressTarget,
      animationSpec = tween(durationMillis = 300),
      label = "progress_bar",
    )

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Hero Clock & Branding Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, taskColors.cardBorder),
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .drawBehind {
              val step = 22.dp.toPx()
              var x = step
              while (x < size.width) {
                var y = step
                while (y < size.height) {
                  drawCircle(color = gridColor, radius = 1.6.dp.toPx(), center = Offset(x, y))
                  y += step
                }
                x += step
              }
            }
            .padding(18.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier.size(8.dp)
                      .alpha(dotAlpha)
                      .clip(CircleShape)
                      .background(taskColors.doneAccent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${clock.formattedDateLabel} • ${stringResource(R.string.subtitle_alarm_monitor)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // Mute/Unmute Alarm Sound Toggle
            IconButton(
              onClick = onToggleSoundMuted,
              modifier = Modifier.size(48.dp).testTag("sound_mute_toggle"),
            ) {
              Icon(
                imageVector =
                  if (isSoundMuted) Icons.AutoMirrored.Filled.VolumeOff
                  else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription =
                  if (isSoundMuted) "Alarm sound muted, tap to unmute"
                  else "Alarm sound enabled, tap to mute",
                tint =
                  if (isSoundMuted) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.primary,
              )
            }
          }

          // Live Ticking Clock + Clear Done Action
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = clock.formattedTimeWithSeconds,
                style =
                  MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }

            if (doneCount > 0) {
              TextButton(
                onClick = onClearDone,
                modifier = Modifier.height(48.dp).testTag("clear_done_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.CleaningServices,
                  contentDescription = null,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.clear_completed))
              }
            }
          }

          // Daily Completion Progress
          if (totalCount > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Daily Progress",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "${(progressTarget * 100).toInt()}% ($doneCount/$totalCount)",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = JetBrainsMonoFontFamily
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              LinearProgressIndicator(
                progress = { animatedProgress },
                color = taskColors.doneAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
              )
            }
          }
        }
      }
    }

    // Quick Summary Counter Strip (Total, Pending, Done)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      SummaryStatCard(
        label = "Total",
        count = totalCount,
        containerColor = MaterialTheme.colorScheme.surface,
        accentColor = MaterialTheme.colorScheme.primary,
        borderColor = taskColors.cardBorder,
        modifier = Modifier.weight(1f).testTag("summary_total_card"),
      )
      SummaryStatCard(
        label = stringResource(R.string.filter_pending),
        count = pendingCount,
        containerColor = taskColors.pendingContainer,
        accentColor = taskColors.onPendingContainer,
        borderColor = taskColors.pendingAccent.copy(alpha = 0.25f),
        modifier = Modifier.weight(1f).testTag("summary_pending_card"),
      )
      SummaryStatCard(
        label = stringResource(R.string.filter_done),
        count = doneCount,
        containerColor = taskColors.doneContainer,
        accentColor = taskColors.onDoneContainer,
        borderColor = taskColors.doneAccent.copy(alpha = 0.25f),
        modifier = Modifier.weight(1f).testTag("summary_done_card"),
      )
    }
  }
}

@Composable
private fun SummaryStatCard(
  label: String,
  count: Int,
  containerColor: Color,
  accentColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = count.toString(),
        style =
          MaterialTheme.typography.headlineSmall.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = accentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = accentColor.copy(alpha = 0.85f),
      )
    }
  }
}
