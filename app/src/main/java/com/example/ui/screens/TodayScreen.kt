package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.DateUtils
import com.example.model.ActivityEntry
import com.example.ui.components.ActiveProgressRingCard
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.WaterHydrationCard
import com.example.ui.theme.CampusFitThemeDefaults
import com.example.viewmodel.CampusFitUiState

@Composable
fun TodayScreen(
  uiState: CampusFitUiState,
  onLogActivityClick: () -> Unit,
  onEditGoalClick: () -> Unit,
  onAddWater250Ml: () -> Unit,
  onUndoWater: () -> Unit,
  onDeleteActivity: (ActivityEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.today_label),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = DateUtils.formatFullDate(uiState.currentDateKey),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag("today_date_text"),
      )
    }

    ActiveProgressRingCard(
      activeMinutes = uiState.todayActiveMinutes,
      goalMinutes = uiState.dailyGoalMinutes,
      progressFraction = uiState.todayProgressFraction,
      progressPercent = uiState.todayProgressPercent,
      onEditGoalClick = onEditGoalClick,
    )

    Button(
      onClick = onLogActivityClick,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = ext.limeAccent,
        contentColor = MaterialTheme.colorScheme.primary,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .testTag("log_activity_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = null,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.today_log_activity),
        style = MaterialTheme.typography.titleMedium,
      )
    }

    WaterHydrationCard(
      waterMl = uiState.todayWaterMl,
      glassCount = uiState.todayWaterCount,
      canUndo = uiState.canUndoWaterToday,
      onAdd250Ml = onAddWater250Ml,
      onUndoWater = onUndoWater,
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.entries_section_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (uiState.todayActivities.isNotEmpty()) {
          Text(
            text = "${uiState.todayActivities.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (uiState.todayActivities.isEmpty()) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("today_empty_entries_card"),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, ext.cardBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier.size(44.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.SelfImprovement,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
              )
            }
            Text(
              text = stringResource(R.string.entries_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = stringResource(R.string.entries_empty_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          uiState.todayActivities.forEach { entry ->
            ActivityEntryRow(
              entry = entry,
              onDelete = { onDeleteActivity(entry) },
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
