package com.example.data

import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.MAX_MINUTES
import com.example.model.MIN_MINUTES
import com.example.model.WaterEntry
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes and deserializes [CampusFitData] using Android's built-in org.json classes.
 */
object CampusFitJsonCodec {
  private const val KEY_GOAL = "dailyGoalMinutes"
  private const val KEY_ACTIVITIES = "activities"
  private const val KEY_WATER_ENTRIES = "waterEntries"

  private const val KEY_ID = "id"
  private const val KEY_TYPE = "type"
  private const val KEY_MINUTES = "minutes"
  private const val KEY_AMOUNT_ML = "amountMl"
  private const val KEY_DATE_KEY = "dateKey"
  private const val KEY_TIMESTAMP = "timestampMillis"

  fun encode(data: CampusFitData): String {
    val root = JSONObject()
    root.put(KEY_GOAL, data.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES))

    val activitiesJson = JSONArray()
    data.activities.forEach { entry ->
      activitiesJson.put(
        JSONObject().apply {
          put(KEY_ID, entry.id)
          put(KEY_TYPE, entry.type.name)
          put(KEY_MINUTES, entry.minutes)
          put(KEY_DATE_KEY, entry.dateKey)
          put(KEY_TIMESTAMP, entry.timestampMillis)
        }
      )
    }
    root.put(KEY_ACTIVITIES, activitiesJson)

    val waterJson = JSONArray()
    data.waterEntries.forEach { entry ->
      waterJson.put(
        JSONObject().apply {
          put(KEY_ID, entry.id)
          put(KEY_AMOUNT_ML, entry.amountMl)
          put(KEY_DATE_KEY, entry.dateKey)
          put(KEY_TIMESTAMP, entry.timestampMillis)
        }
      )
    }
    root.put(KEY_WATER_ENTRIES, waterJson)

    return root.toString()
  }

  fun decode(rawJson: String?): CampusFitData {
    if (rawJson.isNullOrBlank()) return CampusFitData()
    return try {
      val root = JSONObject(rawJson)
      val rawGoal = root.optInt(KEY_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
      val goal = if (rawGoal in MIN_MINUTES..MAX_MINUTES) rawGoal else DEFAULT_DAILY_GOAL_MINUTES

      val activities = mutableListOf<ActivityEntry>()
      val activitiesArray = root.optJSONArray(KEY_ACTIVITIES) ?: JSONArray()
      for (i in 0 until activitiesArray.length()) {
        val obj = activitiesArray.optJSONObject(i) ?: continue
        val id = obj.optString(KEY_ID).takeIf { it.isNotBlank() } ?: continue
        val minutes = obj.optInt(KEY_MINUTES, -1)
        val dateKey = obj.optString(KEY_DATE_KEY).takeIf { it.isNotBlank() } ?: continue
        if (minutes !in MIN_MINUTES..MAX_MINUTES) continue
        activities.add(
          ActivityEntry(
            id = id,
            type = ActivityType.fromStorageName(obj.optString(KEY_TYPE)),
            minutes = minutes,
            dateKey = dateKey,
            timestampMillis = obj.optLong(KEY_TIMESTAMP, 0L),
          )
        )
      }

      val waterEntries = mutableListOf<WaterEntry>()
      val waterArray = root.optJSONArray(KEY_WATER_ENTRIES) ?: JSONArray()
      for (i in 0 until waterArray.length()) {
        val obj = waterArray.optJSONObject(i) ?: continue
        val id = obj.optString(KEY_ID).takeIf { it.isNotBlank() } ?: continue
        val amountMl = obj.optInt(KEY_AMOUNT_ML, -1)
        val dateKey = obj.optString(KEY_DATE_KEY).takeIf { it.isNotBlank() } ?: continue
        if (amountMl <= 0) continue
        waterEntries.add(
          WaterEntry(
            id = id,
            amountMl = amountMl,
            dateKey = dateKey,
            timestampMillis = obj.optLong(KEY_TIMESTAMP, 0L),
          )
        )
      }

      CampusFitData(
        dailyGoalMinutes = goal,
        activities = activities,
        waterEntries = waterEntries,
      )
    } catch (_: Exception) {
      CampusFitData()
    }
  }
}
