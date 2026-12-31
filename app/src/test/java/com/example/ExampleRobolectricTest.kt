package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CampusFitJsonCodec
import com.example.data.SharedPreferencesCampusFitStorage
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.WaterEntry
import com.example.ui.CampusFitApp
import com.example.ui.theme.CampusFitTheme
import com.example.viewmodel.CampusFitViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var storage: SharedPreferencesCampusFitStorage

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    storage = SharedPreferencesCampusFitStorage.create(context)
    storage.clear()
  }

  @Test
  fun `app name matches CampusFit`() {
    assertEquals("CampusFit", context.getString(R.string.app_name))
  }

  @Test
  fun `json codec round trips activities water and goal and ignores corrupt input`() {
    val original = CampusFitData(
      dailyGoalMinutes = 45,
      activities = listOf(
        ActivityEntry("a1", ActivityType.WALKING, 12, "2026-12-31", 1000L),
        ActivityEntry("a2", ActivityType.BADMINTON, 18, "2026-12-31", 2000L),
      ),
      waterEntries = listOf(
        WaterEntry("w1", 250, "2026-12-31", 3000L),
      ),
    )

    val encoded = CampusFitJsonCodec.encode(original)
    val decoded = CampusFitJsonCodec.decode(encoded)
    assertEquals(original, decoded)

    val corrupt = CampusFitJsonCodec.decode("{not-valid-json")
    assertEquals(30, corrupt.dailyGoalMinutes)
    assertTrue(corrupt.activities.isEmpty())
    assertTrue(corrupt.waterEntries.isEmpty())
  }

  @Test
  fun `shared preferences persists data across viewmodel relaunch`() {
    val firstVm = CampusFitViewModel(storage)
    firstVm.updateDailyGoal(40)
    firstVm.logActivity(ActivityType.WALKING, 12)
    firstVm.logActivity(ActivityType.BADMINTON, 18)
    firstVm.addWater250Ml()
    firstVm.addWater250Ml()

    // Simulate app relaunch with a brand new ViewModel instance
    val relaunchedVm = CampusFitViewModel(storage)
    assertEquals(40, relaunchedVm.uiState.value.dailyGoalMinutes)
    assertEquals(30, relaunchedVm.uiState.value.todayActiveMinutes)
    assertEquals(500, relaunchedVm.uiState.value.todayWaterMl)
    assertEquals(2, relaunchedVm.uiState.value.todayActivities.size)
  }

  @Test
  fun `end to end ui flow walking 12 plus badminton 18 delete walk and water taps undo`() {
    val vm = CampusFitViewModel(storage)
    composeTestRule.setContent {
      CampusFitTheme {
        CampusFitApp(viewModel = vm)
      }
    }
    composeTestRule.waitForIdle()

    // Starts empty with 0 minutes, 0 mL, goal 30
    composeTestRule.onNodeWithTag("today_active_minutes_text", useUnmergedTree = true).assertTextEquals("0")
    composeTestRule.onNodeWithTag("today_water_ml_text").performScrollTo().assertTextEquals("0 mL")

    // Log 12 min Walking
    composeTestRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Reject invalid input inline first
    composeTestRule.onNodeWithTag("minutes_input").performScrollTo().performTextInput("0")
    composeTestRule.onNodeWithTag("log_sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true)
      .performScrollTo()
      .assertTextEquals("Enter a whole number from 1 to 1440.")

    composeTestRule.onNodeWithTag("minutes_input").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("12")
    composeTestRule.onNodeWithTag("activity_type_walking").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("log_sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("today_active_minutes_text", useUnmergedTree = true).assertTextEquals("12")

    // Log 18 min Badminton -> reaches 30
    composeTestRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_badminton").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("minutes_input").performScrollTo().performTextInput("18")
    composeTestRule.onNodeWithTag("log_sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("today_active_minutes_text", useUnmergedTree = true).assertTextEquals("30")
    composeTestRule.onNodeWithText("Daily goal reached").performScrollTo().assertIsDisplayed()

    // Delete Walking entry -> leaves 18
    val walkId = vm.uiState.value.todayActivities.first { it.type == ActivityType.WALKING }.id
    composeTestRule.onNodeWithTag("delete_activity_$walkId").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_active_minutes_text", useUnmergedTree = true).assertTextEquals("18")

    // Two water taps then Undo -> leaves 250 mL
    composeTestRule.onNodeWithTag("add_water_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("add_water_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_water_ml_text").performScrollTo().assertTextEquals("500 mL")

    composeTestRule.onNodeWithTag("undo_water_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_water_ml_text").performScrollTo().assertTextEquals("250 mL")

    // Switch to Week tab and confirm weekly total matches derived 18 min and water 250 mL
    composeTestRule.onNodeWithTag("nav_week_tab").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("week_total_minutes_text").assertTextEquals("18 min")
    composeTestRule.onNodeWithTag("week_selected_day_water_text").performScrollTo().assertTextEquals("250 mL")
  }
}
