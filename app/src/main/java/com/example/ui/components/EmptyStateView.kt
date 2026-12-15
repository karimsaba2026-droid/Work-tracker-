package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskFilter
import com.example.ui.theme.LocalTaskColors

@Composable
fun EmptyStateView(
  filter: TaskFilter,
  onAddTaskClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val taskColors = LocalTaskColors.current
  val (icon, titleRes, subtitleRes) =
    when (filter) {
      TaskFilter.ALL ->
        Triple(Icons.Filled.WbSunny, R.string.empty_all_title, R.string.empty_all_subtitle)
      TaskFilter.PENDING ->
        Triple(
          Icons.Filled.TaskAlt,
          R.string.empty_pending_title,
          R.string.empty_pending_subtitle,
        )
      TaskFilter.DONE ->
        Triple(
          Icons.Filled.CheckCircleOutline,
          R.string.empty_done_title,
          R.string.empty_done_subtitle,
        )
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, taskColors.cardBorder),
    modifier = modifier.fillMaxWidth().testTag("empty_state_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(60.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(15.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(subtitleRes),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      if (filter == TaskFilter.ALL) {
        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = onAddTaskClick,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp).testTag("empty_add_task_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.add_task))
        }
      }
    }
  }
}
