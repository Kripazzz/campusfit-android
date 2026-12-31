package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.CampusFitStorage
import com.example.data.DateUtils
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.DaySummary
import com.example.model.MAX_MINUTES
import com.example.model.MIN_MINUTES
import com.example.model.WATER_SERVING_ML
import com.example.model.WaterEntry
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CampusFitUiState(
  val currentDateKey: String,
  val selectedWeekDateKey: String,
  val dailyGoalMinutes: Int,
  val todayActiveMinutes: Int,
  val todayWaterMl: Int,
  val todayWaterCount: Int,
  val todayActivities: List<ActivityEntry>,
  val weekDays: List<DaySummary>,
  val weeklyTotalMinutes: Int,
  val activeDaysCount: Int,
  val selectedDaySummary: DaySummary,
  val isWeekEmpty: Boolean,
) {
  /** Progress fraction capped at 1.0f for the ring; actual minutes remain uncapped. */
  val todayProgressFraction: Float
    get() = if (dailyGoalMinutes <= 0) 0f else (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

  val todayProgressPercent: Int
    get() = (todayProgressFraction * 100f).toInt()

  val canUndoWaterToday: Boolean
    get() = todayWaterCount > 0
}

class CampusFitViewModel(
  private val storage: CampusFitStorage,
  private val nowMillisProvider: () -> Long = { System.currentTimeMillis() },
  private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {

  private var storedData: CampusFitData = storage.load()
  private var currentDateKey: String = DateUtils.dateKeyFromMillis(nowMillisProvider())
  private var selectedWeekDateKey: String = currentDateKey

  private val _uiState = MutableStateFlow(deriveState())
  val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

  fun nowMillis(): Long = nowMillisProvider()

  fun refreshDate() {
    val latestDateKey = DateUtils.dateKeyFromMillis(nowMillisProvider())
    if (latestDateKey != currentDateKey) {
      val wasViewingOldToday = selectedWeekDateKey == currentDateKey
      currentDateKey = latestDateKey
      val validWindow = DateUtils.lastSevenDateKeys(currentDateKey)
      if (wasViewingOldToday || selectedWeekDateKey !in validWindow) {
        selectedWeekDateKey = currentDateKey
      }
      _uiState.value = deriveState()
    }
  }

  fun logActivity(type: ActivityType, minutes: Int): Boolean {
    if (minutes !in MIN_MINUTES..MAX_MINUTES) return false
    refreshDate()
    val entry = ActivityEntry(
      id = idGenerator(),
      type = type,
      minutes = minutes,
      dateKey = currentDateKey,
      timestampMillis = nowMillisProvider(),
    )
    storedData = storedData.copy(activities = storedData.activities + entry)
    persistAndEmit()
    return true
  }

  fun deleteActivity(entryId: String): ActivityEntry? {
    val target = storedData.activities.firstOrNull { it.id == entryId } ?: return null
    storedData = storedData.copy(
      activities = storedData.activities.filterNot { it.id == entryId }
    )
    persistAndEmit()
    return target
  }

  fun restoreActivity(entry: ActivityEntry) {
    if (storedData.activities.any { it.id == entry.id }) return
    storedData = storedData.copy(activities = storedData.activities + entry)
    persistAndEmit()
  }

  fun addWater250Ml() {
    refreshDate()
    val entry = WaterEntry(
      id = idGenerator(),
      amountMl = WATER_SERVING_ML,
      dateKey = currentDateKey,
      timestampMillis = nowMillisProvider(),
    )
    storedData = storedData.copy(waterEntries = storedData.waterEntries + entry)
    persistAndEmit()
  }

  fun undoLastWaterToday(): Boolean {
    refreshDate()
    val lastIndex = storedData.waterEntries.indexOfLast { it.dateKey == currentDateKey }
    if (lastIndex < 0) return false
    val updated = storedData.waterEntries.toMutableList().apply { removeAt(lastIndex) }
    storedData = storedData.copy(waterEntries = updated)
    persistAndEmit()
    return true
  }

  fun updateDailyGoal(minutes: Int): Boolean {
    if (minutes !in MIN_MINUTES..MAX_MINUTES) return false
    storedData = storedData.copy(dailyGoalMinutes = minutes)
    persistAndEmit()
    return true
  }

  fun selectWeekDay(dateKey: String) {
    val window = DateUtils.lastSevenDateKeys(currentDateKey)
    if (dateKey !in window) return
    selectedWeekDateKey = dateKey
    _uiState.value = deriveState()
  }

  fun clearAllData() {
    storage.clear()
    storedData = CampusFitData(dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES)
    currentDateKey = DateUtils.dateKeyFromMillis(nowMillisProvider())
    selectedWeekDateKey = currentDateKey
    _uiState.value = deriveState()
  }

  private fun persistAndEmit() {
    storage.save(storedData)
    _uiState.value = deriveState()
  }

  private fun deriveState(): CampusFitUiState {
    val activitiesByDate = storedData.activities.groupBy { it.dateKey }
    val waterByDate = storedData.waterEntries.groupBy { it.dateKey }

    val todayEntries = (activitiesByDate[currentDateKey] ?: emptyList())
      .sortedByDescending { it.timestampMillis }
    val todayWaterEntries = waterByDate[currentDateKey] ?: emptyList()

    val weekKeys = DateUtils.lastSevenDateKeys(currentDateKey)
    val effectiveSelectedKey = if (selectedWeekDateKey in weekKeys) selectedWeekDateKey else currentDateKey
    selectedWeekDateKey = effectiveSelectedKey

    val weekDays = weekKeys.map { key ->
      val dayActivities = (activitiesByDate[key] ?: emptyList())
        .sortedByDescending { it.timestampMillis }
      val dayWater = waterByDate[key] ?: emptyList()
      DaySummary(
        dateKey = key,
        activeMinutes = dayActivities.sumOf { it.minutes },
        waterMl = dayWater.sumOf { it.amountMl },
        activities = dayActivities,
        isToday = key == currentDateKey,
      )
    }

    val weeklyTotal = weekDays.sumOf { it.activeMinutes }
    val activeDaysCount = weekDays.count { it.activeMinutes > 0 }
    val isWeekEmpty = weekDays.all { it.activeMinutes == 0 && it.waterMl == 0 }
    val selectedDay = weekDays.firstOrNull { it.dateKey == effectiveSelectedKey } ?: weekDays.last()

    return CampusFitUiState(
      currentDateKey = currentDateKey,
      selectedWeekDateKey = effectiveSelectedKey,
      dailyGoalMinutes = storedData.dailyGoalMinutes,
      todayActiveMinutes = todayEntries.sumOf { it.minutes },
      todayWaterMl = todayWaterEntries.sumOf { it.amountMl },
      todayWaterCount = todayWaterEntries.size,
      todayActivities = todayEntries,
      weekDays = weekDays,
      weeklyTotalMinutes = weeklyTotal,
      activeDaysCount = activeDaysCount,
      selectedDaySummary = selectedDay,
      isWeekEmpty = isWeekEmpty,
    )
  }

  class Factory(
    private val storage: CampusFitStorage,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CampusFitViewModel(storage = storage) as T
    }
  }
}
