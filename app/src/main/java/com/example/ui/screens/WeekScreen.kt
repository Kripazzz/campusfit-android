package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.model.ActivityEntry
import com.example.model.DaySummary
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusFitThemeDefaults
import com.example.viewmodel.CampusFitUiState

@Composable
fun WeekScreen(
  uiState: CampusFitUiState,
  onSelectDay: (String) -> Unit,
  onDeleteActivity: (ActivityEntry) -> Unit,
  onGoToToday: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val scrollState = rememberScrollState()
  val startKey = uiState.weekDays.firstOrNull()?.dateKey ?: uiState.currentDateKey
  val endKey = uiState.weekDays.lastOrNull()?.dateKey ?: uiState.currentDateKey
  val activeDaysLabel = when (uiState.activeDaysCount) {
    0 -> stringResource(R.string.week_active_days_zero)
    1 -> stringResource(R.string.week_active_days_one)
    else -> stringResource(R.string.week_active_days_many, uiState.activeDaysCount)
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = stringResource(R.string.week_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = DateUtils.formatDateRange(startKey, endKey),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // Weekly Total Summary Card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.primary,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.week_total_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
          )
          Text(
            text = stringResource(R.string.week_total_minutes, uiState.weeklyTotalMinutes),
            style = MaterialTheme.typography.displayMedium,
            color = ext.limeAccent,
            modifier = Modifier.testTag("week_total_minutes_text"),
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondary,
        ) {
          Text(
            text = activeDaysLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }

    if (uiState.isWeekEmpty) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("week_empty_banner"),
        shape = RoundedCornerShape(18.dp),
        color = ext.limeSoft,
        border = BorderStroke(1.dp, ext.limeBorder.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = stringResource(R.string.week_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = stringResource(R.string.week_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onGoToToday,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("week_empty_go_today_button"),
          ) {
            Text(
              text = stringResource(R.string.week_empty_cta),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }

    // 7-Day Bar Chart Card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, ext.cardBorder),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.week_chart_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.week_goal_marker, uiState.dailyGoalMinutes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        val maxValue = maxOf(
          uiState.dailyGoalMinutes,
          uiState.weekDays.maxOfOrNull { it.activeMinutes } ?: 0,
          1,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          uiState.weekDays.forEach { day ->
            DayBarColumn(
              day = day,
              isSelected = day.dateKey == uiState.selectedWeekDateKey,
              maxValue = maxValue,
              goalMinutes = uiState.dailyGoalMinutes,
              onClick = { onSelectDay(day.dateKey) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Selected Day Details Card
    SelectedDayDetailSection(
      day = uiState.selectedDaySummary,
      onDeleteActivity = onDeleteActivity,
    )

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun DayBarColumn(
  day: DaySummary,
  isSelected: Boolean,
  maxValue: Int,
  goalMinutes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val weekday = DateUtils.formatShortWeekday(day.dateKey)
  val dayNum = DateUtils.formatDayOfMonth(day.dateKey)
  val fullDate = DateUtils.formatMediumDate(day.dateKey)
  val selectedSuffix = if (isSelected) stringResource(R.string.week_day_selected_suffix) else ""
  val barCd = stringResource(R.string.week_day_bar_cd, fullDate, day.activeMinutes, selectedSuffix)

  val maxBarHeight = 112.dp
  val barHeight = if (day.activeMinutes == 0) {
    6.dp
  } else {
    val ratio = (day.activeMinutes.toFloat() / maxValue.toFloat()).coerceIn(0.08f, 1f)
    (maxBarHeight * ratio).coerceAtLeast(10.dp)
  }

  val barColor = when {
    day.activeMinutes == 0 -> ext.track
    day.isToday || day.activeMinutes >= goalMinutes -> ext.limeAccent
    else -> MaterialTheme.colorScheme.primary
  }

  val containerColor = if (isSelected) ext.limeSoft else androidx.compose.ui.graphics.Color.Transparent
  val containerBorder = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = containerBorder,
    modifier = modifier
      .padding(horizontal = 2.dp)
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(role = Role.Tab, onClick = onClick)
      .semantics(mergeDescendants = true) { contentDescription = barCd }
      .testTag("week_day_bar_${day.dateKey}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Explicit minutes label (shows 0 for missing days)
      Text(
        text = day.activeMinutes.toString(),
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (day.activeMinutes > 0) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Box(
        modifier = Modifier
          .height(maxBarHeight)
          .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Box(
          modifier = Modifier
            .width(22.dp)
            .height(barHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(barColor),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = weekday.take(3),
        style = MaterialTheme.typography.labelSmall,
        color = if (isSelected || day.isToday) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
      )

      Text(
        text = dayNum,
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Normal,
        ),
        color = if (isSelected || day.isToday) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SelectedDayDetailSection(
  day: DaySummary,
  onDeleteActivity: (ActivityEntry) -> Unit,
) {
  val ext = CampusFitThemeDefaults.extendedColors

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("week_selected_day_card"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ext.cardBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = DateUtils.formatFullDate(day.dateKey),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (day.isToday) {
          Surface(
            shape = RoundedCornerShape(100.dp),
            color = ext.limeSoft,
          ) {
            Text(
              text = stringResource(R.string.week_today_badge),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.DirectionsRun,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.week_day_active_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = stringResource(R.string.entry_minutes_short, day.activeMinutes),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("week_selected_day_active_text"),
            )
          }
        }

        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          color = ext.waterSoft,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = null,
                tint = ext.waterAccent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.week_day_water_label),
                style = MaterialTheme.typography.labelSmall,
                color = ext.waterInk,
              )
            }
            Text(
              text = stringResource(R.string.water_value_ml, day.waterMl),
              style = MaterialTheme.typography.headlineMedium,
              color = ext.waterInk,
              modifier = Modifier.testTag("week_selected_day_water_text"),
            )
          }
        }
      }

      HorizontalDivider(color = ext.track)

      if (day.activities.isEmpty()) {
        Text(
          text = stringResource(R.string.week_day_empty_entries),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          day.activities.forEach { entry ->
            ActivityEntryRow(
              entry = entry,
              onDelete = { onDeleteActivity(entry) },
            )
          }
        }
      }
    }
  }
}
