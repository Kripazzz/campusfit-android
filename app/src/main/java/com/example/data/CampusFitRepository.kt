package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CampusFitData

interface CampusFitStorage {
  fun load(): CampusFitData
  fun save(data: CampusFitData)
  fun clear()
}

class SharedPreferencesCampusFitStorage(
  private val prefs: SharedPreferences,
) : CampusFitStorage {

  override fun load(): CampusFitData {
    val raw = prefs.getString(KEY_DATA_JSON, null)
    return CampusFitJsonCodec.decode(raw)
  }

  override fun save(data: CampusFitData) {
    val encoded = CampusFitJsonCodec.encode(data)
    prefs.edit().putString(KEY_DATA_JSON, encoded).commit()
  }

  override fun clear() {
    prefs.edit().remove(KEY_DATA_JSON).commit()
  }

  companion object {
    const val PREFS_NAME = "campusfit_prefs"
    private const val KEY_DATA_JSON = "campusfit_data_json"

    fun create(context: Context): SharedPreferencesCampusFitStorage {
      val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      return SharedPreferencesCampusFitStorage(prefs)
    }
  }
}
