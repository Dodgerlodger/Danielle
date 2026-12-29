package com.example.data.local

import android.content.Context
import com.example.data.model.LearningMethod
import com.example.data.model.LearningPace
import com.example.data.model.SkillLevel
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("apex_engine_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadFromDisk())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun loadFromDisk(): UserPreferences {
        return UserPreferences(
            darkMode = prefs.getBoolean("dark_mode", true),
            accentName = prefs.getString("accent_name", "AMBER") ?: "AMBER",
            scaleName = prefs.getString("scale_name", "STANDARD") ?: "STANDARD",
            notificationsEnabled = prefs.getBoolean("notifications_enabled", true),
            customSyncBaseUrl = prefs.getString("sync_base_url", "") ?: "",
            learnerName = prefs.getString("learner_name", "Alex Rivera") ?: "Alex Rivera",
            skillLevel = SkillLevel.entries.firstOrNull {
                it.name == prefs.getString("skill_level", SkillLevel.BEGINNER.name)
            } ?: SkillLevel.BEGINNER,
            pace = LearningPace.entries.firstOrNull {
                it.name == prefs.getString("learning_pace", LearningPace.STANDARD.name)
            } ?: LearningPace.STANDARD,
            method = LearningMethod.entries.firstOrNull {
                it.name == prefs.getString("learning_method", LearningMethod.HANDS_ON.name)
            } ?: LearningMethod.HANDS_ON
        )
    }

    fun update(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(_preferences.value)
        _preferences.value = next
        prefs.edit()
            .putBoolean("dark_mode", next.darkMode)
            .putString("accent_name", next.accentName)
            .putString("scale_name", next.scaleName)
            .putBoolean("notifications_enabled", next.notificationsEnabled)
            .putString("sync_base_url", next.customSyncBaseUrl.trim())
            .putString("learner_name", next.learnerName.trim())
            .putString("skill_level", next.skillLevel.name)
            .putString("learning_pace", next.pace.name)
            .putString("learning_method", next.method.name)
            .apply()
    }

    fun getLastSyncTimestamp(): Long = prefs.getLong("last_sync_ts", 0L)

    fun setLastSyncTimestamp(ts: Long) {
        prefs.edit().putLong("last_sync_ts", ts).apply()
    }
}
