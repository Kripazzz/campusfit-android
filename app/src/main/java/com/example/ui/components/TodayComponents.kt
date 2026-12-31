package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.model.ActivityEntry
import com.example.ui.theme.CampusFitThemeDefaults

@Composable
fun ActiveProgressRingCard(
  activeMinutes: Int,
  goalMinutes: Int,
  progressFraction: Float,
  progressPercent: Int,
  onEditGoalClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val ringCd = stringResource(
    R.string.today_ring_content_description,
    activeMinutes,
    goalMinutes,
    progressPercent,
  )
  val animatedSweepFraction by animateFloatAsState(
    targetValue = progressFraction.coerceIn(0f, 1f),
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "active_ring_progress",
  )

  val goalMet = activeMinutes >= goalMinutes
  val difference = activeMinutes - goalMinutes
  val statusText = when {
    difference > 0 -> stringResource(R.string.today_goal_exceeded, difference)
    difference == 0 -> stringResource(R.string.today_goal_reached)
    else -> stringResource(R.string.today_goal_remaining, -difference)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ext.cardBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(216.dp)
          .semantics(mergeDescendants = true) {
            contentDescription = ringCd
          },
        contentAlignment = Alignment.Center,
      ) {
        ProgressRingCanvas(
          progressFraction = animatedSweepFraction,
          trackColor = ext.track,
          progressColor = if (goalMet) ext.limeAccent else MaterialTheme.colorScheme.primary,
          strokeWidth = 18.dp,
          modifier = Modifier.fillMaxSize(),
        )
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.padding(24.dp),
        ) {
          Text(
            text = activeMinutes.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.testTag("today_active_minutes_text"),
          )
          Text(
            text = stringResource(R.string.today_active_min_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.today_of_goal, goalMinutes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("today_goal_subtitle"),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(100.dp),
          color = if (goalMet) ext.limeSoft else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (goalMet) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = statusText,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("today_goal_status"),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(100.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, ext.cardBorder),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(100.dp))
            .clickable(role = Role.Button, onClick = onEditGoalClick)
            .testTag("edit_goal_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.action_edit_goal),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProgressRingCanvas(
  progressFraction: Float,
  trackColor: androidx.compose.ui.graphics.Color,
  progressColor: androidx.compose.ui.graphics.Color,
  strokeWidth: Dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val strokePx = strokeWidth.toPx()
    val inset = strokePx / 2f
    val arcSize = Size(
      width = (size.width - strokePx).coerceAtLeast(0f),
      height = (size.height - strokePx).coerceAtLeast(0f),
    )
    val topLeft = Offset(inset, inset)

    drawArc(
      color = trackColor,
      startAngle = 0f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    if (progressFraction > 0f) {
      drawArc(
        color = progressColor,
        startAngle = -90f,
        sweepAngle = (progressFraction.coerceIn(0f, 1f)) * 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
  }
}

@Composable
fun WaterHydrationCard(
  waterMl: Int,
  glassCount: Int,
  canUndo: Boolean,
  onAdd250Ml: () -> Unit,
  onUndoWater: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val addCd = stringResource(R.string.water_add_250_cd)
  val undoCd = stringResource(R.string.water_undo_cd)
  val glassesLabel = when (glassCount) {
    0 -> stringResource(R.string.water_glasses_zero)
    1 -> stringResource(R.string.water_glasses_one)
    else -> stringResource(R.string.water_glasses_many, glassCount)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ext.waterBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(ext.waterSoft),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.WaterDrop,
              contentDescription = null,
              tint = ext.waterAccent,
              modifier = Modifier.size(22.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.water_section_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = glassesLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Text(
          text = stringResource(R.string.water_value_ml, waterMl),
          style = MaterialTheme.typography.headlineLarge,
          color = ext.waterInk,
          modifier = Modifier.testTag("today_water_ml_text"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onAdd250Ml,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = ext.waterSoft,
            contentColor = ext.waterInk,
          ),
          border = BorderStroke(1.dp, ext.waterBorder),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .semantics { contentDescription = addCd }
            .testTag("add_water_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.water_add_250),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = onUndoWater,
          enabled = canUndo,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(
            1.dp,
            if (canUndo) ext.cardBorder else ext.track,
          ),
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
          ),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = undoCd }
            .testTag("undo_water_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Undo,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_undo),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
fun ActivityEntryRow(
  entry: ActivityEntry,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val typeLabel = stringResource(entry.type.labelRes)
  val deleteCd = stringResource(R.string.entry_delete_cd, typeLabel, entry.minutes)
  val formattedTime = DateUtils.formatTime(entry.timestampMillis)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("activity_entry_${entry.id}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ext.cardBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(ext.limeSoft),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = entry.type.iconVector(),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = typeLabel,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = formattedTime,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Text(
          text = stringResource(R.string.entry_minutes_short, entry.minutes),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_activity_${entry.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = deleteCd,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
