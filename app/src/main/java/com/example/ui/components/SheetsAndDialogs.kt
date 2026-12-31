package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityType
import com.example.model.MinutesValidationResult
import com.example.model.validateWholeMinutes
import com.example.ui.theme.CampusFitThemeDefaults

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivityBottomSheet(
  onDismiss: () -> Unit,
  onSave: (ActivityType, Int) -> Unit,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedType by remember { mutableStateOf(ActivityType.WALKING) }
  var minutesText by remember { mutableStateOf("") }
  var errorRes by remember { mutableStateOf<Int?>(null) }
  var saveSubmitted by remember { mutableStateOf(false) }

  fun attemptSave() {
    if (saveSubmitted) return
    when (val result = validateWholeMinutes(minutesText)) {
      is MinutesValidationResult.Required -> errorRes = R.string.error_minutes_required
      is MinutesValidationResult.Invalid -> errorRes = R.string.error_minutes_invalid
      is MinutesValidationResult.Valid -> {
        saveSubmitted = true
        onSave(selectedType, result.minutes)
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Text(
        text = stringResource(R.string.log_sheet_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.log_sheet_type_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ActivityType.entries.forEach { type ->
            val isSelected = selectedType == type
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) ext.limeSoft else MaterialTheme.colorScheme.surface,
              border = BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else ext.cardBorder,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.RadioButton) { selectedType = type }
                .semantics { selected = isSelected }
                .testTag("activity_type_${type.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = type.iconVector(),
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(type.labelRes),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = minutesText,
        onValueChange = { next ->
          minutesText = next
          if (errorRes != null) errorRes = null
        },
        label = { Text(stringResource(R.string.log_sheet_minutes_label)) },
        placeholder = { Text(stringResource(R.string.log_sheet_minutes_placeholder)) },
        supportingText = {
          val err = errorRes
          if (err != null) {
            Text(
              text = stringResource(err),
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("minutes_error_text"),
            )
          } else {
            Text(text = stringResource(R.string.log_sheet_minutes_hint))
          }
        },
        isError = errorRes != null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { attemptSave() }),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = ext.cardBorder,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("minutes_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .heightIn(min = 50.dp)
            .testTag("log_sheet_cancel_button"),
        ) {
          Text(
            text = stringResource(R.string.action_cancel),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Button(
          onClick = { attemptSave() },
          enabled = !saveSubmitted,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = ext.limeAccent,
            contentColor = MaterialTheme.colorScheme.primary,
          ),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 50.dp)
            .testTag("log_sheet_save_button"),
        ) {
          Text(
            text = stringResource(R.string.action_save),
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}

@Composable
fun EditGoalDialog(
  currentGoalMinutes: Int,
  onDismiss: () -> Unit,
  onSaveGoal: (Int) -> Unit,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  var goalText by remember(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
  var errorRes by remember { mutableStateOf<Int?>(null) }

  fun attemptSave() {
    when (val result = validateWholeMinutes(goalText)) {
      is MinutesValidationResult.Required -> errorRes = R.string.error_goal_required
      is MinutesValidationResult.Invalid -> errorRes = R.string.error_goal_invalid
      is MinutesValidationResult.Valid -> onSaveGoal(result.minutes)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = stringResource(R.string.goal_dialog_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = goalText,
          onValueChange = { next ->
            goalText = next
            if (errorRes != null) errorRes = null
          },
          label = { Text(stringResource(R.string.goal_dialog_label)) },
          supportingText = {
            val err = errorRes
            if (err != null) {
              Text(
                text = stringResource(err),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("goal_error_text"),
              )
            } else {
              Text(stringResource(R.string.goal_dialog_hint))
            }
          },
          isError = errorRes != null,
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { attemptSave() }),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = ext.cardBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_input"),
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_cancel_button"),
      ) {
        Text(text = stringResource(R.string.action_cancel))
      }
    },
    confirmButton = {
      Button(
        onClick = { attemptSave() },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_save_button"),
      ) {
        Text(text = stringResource(R.string.action_save))
      }
    },
  )
}

@Composable
fun ClearAllConfirmDialog(
  onDismiss: () -> Unit,
  onConfirmClear: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = stringResource(R.string.clear_dialog_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.clear_dialog_message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("clear_cancel_button"),
      ) {
        Text(text = stringResource(R.string.action_cancel))
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmClear,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("clear_confirm_button"),
      ) {
        Text(text = stringResource(R.string.action_clear_confirm))
      }
    },
  )
}
