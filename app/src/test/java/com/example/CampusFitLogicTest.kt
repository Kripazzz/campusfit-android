package com.example

import com.example.data.CampusFitStorage
import com.example.data.DateUtils
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.MinutesValidationResult
import com.example.model.validateWholeMinutes
import com.example.viewmodel.CampusFitViewModel
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class InMemoryStorage(var saved: CampusFitData = CampusFitData()) : CampusFitStorage {
  override fun load(): CampusFitData = saved
  override fun save(data: CampusFitData) {
    saved = data
  }
  override fun clear() {
    saved = CampusFitData()
  }
}

class CampusFitLogicTest {

  @Test
  fun `walking 12 plus badminton 18 reaches 30, deleting walk leaves 18`() {
    val storage = InMemoryStorage()
    var clock = fixedMillis(2026, 12, 31, 10, 0)
    val vm = CampusFitViewModel(storage, nowMillisProvider = { clock })

    assertEquals(30, vm.uiState.value.dailyGoalMinutes)
    assertEquals(0, vm.uiState.value.todayActiveMinutes)

    assertTrue(vm.logActivity(ActivityType.WALKING, 12))
    clock += 60_000L
    assertTrue(vm.logActivity(ActivityType.BADMINTON, 18))

    assertEquals(30, vm.uiState.value.todayActiveMinutes)
    assertEquals(1f, vm.uiState.value.todayProgressFraction, 0.0001f)
    assertEquals(100, vm.uiState.value.todayProgressPercent)

    val walkEntry = vm.uiState.value.todayActivities.first { it.type == ActivityType.WALKING }
    val deleted = vm.deleteActivity(walkEntry.id)
    assertEquals(walkEntry.id, deleted?.id)

    assertEquals(18, vm.uiState.value.todayActiveMinutes)
    assertEquals(0.6f, vm.uiState.value.todayProgressFraction, 0.0001f)
    assertEquals(18, vm.uiState.value.weeklyTotalMinutes)

    // Undo restores walk back to 30
    vm.restoreActivity(deleted!!)
    assertEquals(30, vm.uiState.value.todayActiveMinutes)
  }

  @Test
  fun `two water taps then undo leaves 250 mL`() {
    val storage = InMemoryStorage()
    val vm = CampusFitViewModel(storage, nowMillisProvider = { fixedMillis(2026, 12, 31, 12, 0) })

    assertEquals(0, vm.uiState.value.todayWaterMl)
    assertFalse(vm.uiState.value.canUndoWaterToday)
    assertFalse(vm.undoLastWaterToday())

    vm.addWater250Ml()
    vm.addWater250Ml()
    assertEquals(500, vm.uiState.value.todayWaterMl)
    assertEquals(2, vm.uiState.value.todayWaterCount)
    assertTrue(vm.uiState.value.canUndoWaterToday)

    assertTrue(vm.undoLastWaterToday())
    assertEquals(250, vm.uiState.value.todayWaterMl)
    assertEquals(1, vm.uiState.value.todayWaterCount)
  }

  @Test
  fun `actual total stays uncapped above goal while ring progress caps at 100 percent`() {
    val storage = InMemoryStorage()
    val vm = CampusFitViewModel(storage, nowMillisProvider = { fixedMillis(2026, 12, 31, 14, 0) })

    vm.logActivity(ActivityType.GYM, 45)

    assertEquals(45, vm.uiState.value.todayActiveMinutes)
    assertEquals(1f, vm.uiState.value.todayProgressFraction, 0.0001f)
    assertEquals(100, vm.uiState.value.todayProgressPercent)
  }

  @Test
  fun `minute validation accepts 1 to 1440 whole numbers and rejects invalid input`() {
    assertEquals(MinutesValidationResult.Valid(1), validateWholeMinutes("1"))
    assertEquals(MinutesValidationResult.Valid(30), validateWholeMinutes(" 30 "))
    assertEquals(MinutesValidationResult.Valid(1440), validateWholeMinutes("1440"))

    assertEquals(MinutesValidationResult.Required, validateWholeMinutes(""))
    assertEquals(MinutesValidationResult.Required, validateWholeMinutes("   "))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("0"))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("-5"))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("12.5"))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("1441"))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("abc"))
    assertEquals(MinutesValidationResult.Invalid, validateWholeMinutes("+10"))
  }

  @Test
  fun `midnight rollover moves yesterday entries into week history and resets today to zero`() {
    val storage = InMemoryStorage()
    var clock = fixedMillis(2026, 12, 30, 23, 55)
    val vm = CampusFitViewModel(storage, nowMillisProvider = { clock })

    vm.logActivity(ActivityType.CYCLING, 25)
    vm.addWater250Ml()
    assertEquals(25, vm.uiState.value.todayActiveMinutes)
    assertEquals(250, vm.uiState.value.todayWaterMl)

    val day1Key = vm.uiState.value.currentDateKey

    // Advance past midnight into Dec 31
    clock = fixedMillis(2026, 12, 31, 0, 5)
    vm.refreshDate()

    assertEquals("2026-12-31", vm.uiState.value.currentDateKey)
    assertEquals(0, vm.uiState.value.todayActiveMinutes)
    assertEquals(0, vm.uiState.value.todayWaterMl)
    assertFalse(vm.uiState.value.canUndoWaterToday)
    assertEquals(25, vm.uiState.value.weeklyTotalMinutes)
    assertEquals(7, vm.uiState.value.weekDays.size)

    // Selecting yesterday shows its entries and water
    vm.selectWeekDay(day1Key)
    assertEquals(25, vm.uiState.value.selectedDaySummary.activeMinutes)
    assertEquals(250, vm.uiState.value.selectedDaySummary.waterMl)
  }

  @Test
  fun `clearAllData resets entries and goal to 30`() {
    val storage = InMemoryStorage()
    val vm = CampusFitViewModel(storage, nowMillisProvider = { fixedMillis(2026, 12, 31, 10, 0) })
    vm.updateDailyGoal(60)
    vm.logActivity(ActivityType.GYM, 40)
    vm.addWater250Ml()

    vm.clearAllData()

    assertEquals(DEFAULT_DAILY_GOAL_MINUTES, vm.uiState.value.dailyGoalMinutes)
    assertEquals(0, vm.uiState.value.todayActiveMinutes)
    assertEquals(0, vm.uiState.value.todayWaterMl)
    assertTrue(vm.uiState.value.isWeekEmpty)
  }

  @Test
  fun `lastSevenDateKeys returns 7 ordered days ending with today`() {
    val keys = DateUtils.lastSevenDateKeys("2026-12-31", TimeZone.getDefault())
    assertEquals(
      listOf("2026-12-25", "2026-12-26", "2026-12-27", "2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31"),
      keys,
    )
  }

  private fun fixedMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
    return Calendar.getInstance(TimeZone.getDefault()).apply {
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }
}
