package com.example.model

import androidx.annotation.StringRes
import com.example.R

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_SERVING_ML = 250

enum class ActivityType(@StringRes val labelRes: Int) {
  WALKING(R.string.activity_walking),
  CYCLING(R.string.activity_cycling),
  BADMINTON(R.string.activity_badminton),
  GYM(R.string.activity_gym),
  OTHER(R.string.activity_other);

  companion object {
    fun fromStorageName(name: String?): ActivityType =
      entries.firstOrNull { it.name == name } ?: OTHER
  }
}

data class ActivityEntry(
  val id: String,
  val type: ActivityType,
  val minutes: Int,
  val dateKey: String,
  val timestampMillis: Long,
)

data class WaterEntry(
  val id: String,
  val amountMl: Int,
  val dateKey: String,
  val timestampMillis: Long,
)

data class CampusFitData(
  val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
  val activities: List<ActivityEntry> = emptyList(),
  val waterEntries: List<WaterEntry> = emptyList(),
)

data class DaySummary(
  val dateKey: String,
  val activeMinutes: Int,
  val waterMl: Int,
  val activities: List<ActivityEntry>,
  val isToday: Boolean,
)

sealed interface MinutesValidationResult {
  data class Valid(val minutes: Int) : MinutesValidationResult
  data object Required : MinutesValidationResult
  data object Invalid : MinutesValidationResult
}

/**
 * Validates that [raw] represents a positive whole number in [MIN_MINUTES]..[MAX_MINUTES].
 * Rejects blanks, decimals, signs, letters, zero, and values above 1440.
 */
fun validateWholeMinutes(raw: String): MinutesValidationResult {
  val trimmed = raw.trim()
  if (trimmed.isEmpty()) return MinutesValidationResult.Required
  if (!trimmed.all { it in '0'..'9' }) return MinutesValidationResult.Invalid
  val parsed = trimmed.toIntOrNull() ?: return MinutesValidationResult.Invalid
  return if (parsed in MIN_MINUTES..MAX_MINUTES) {
    MinutesValidationResult.Valid(parsed)
  } else {
    MinutesValidationResult.Invalid
  }
}
