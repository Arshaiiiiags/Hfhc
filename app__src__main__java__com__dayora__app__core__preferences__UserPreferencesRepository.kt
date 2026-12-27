package com.dayora.app.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dayora_prefs")

data class UserPreferences(
    val userName: String = "Friend",
    val onboardingCompleted: Boolean = false,
    val selectedThemeId: String = "midnight_dark",
    val customPrimaryColor: Long = 0xFFA855F7,
    val customSecondaryColor: Long = 0xFF38BDF8,
    val customBackgroundColor: Long = 0xFF0A0A14,
    val customSurfaceColor: Long = 0xFF16162A,
    val useCustomTheme: Boolean = false,
    val visualStyleId: String = "minimal",
    val languageCode: String = "en",
    val usePersianCalendar: Boolean = true,
    val startWeekOnSaturday: Boolean = true,
    val use24HourFormat: Boolean = true,
    val animationsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val focusWorkMinutes: Int = 25,
    val focusShortBreakMinutes: Int = 5,
    val focusLongBreakMinutes: Int = 15
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_ID = stringPreferencesKey("theme_id")
        val CUSTOM_PRIMARY = longPreferencesKey("custom_primary")
        val CUSTOM_SECONDARY = longPreferencesKey("custom_secondary")
        val CUSTOM_BG = longPreferencesKey("custom_bg")
        val CUSTOM_SURFACE = longPreferencesKey("custom_surface")
        val USE_CUSTOM_THEME = booleanPreferencesKey("use_custom_theme")
        val VISUAL_STYLE = stringPreferencesKey("visual_style")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val USE_PERSIAN_CAL = booleanPreferencesKey("use_persian_calendar")
        val START_SAT = booleanPreferencesKey("start_week_saturday")
        val USE_24H = booleanPreferencesKey("use_24_hour")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val FOCUS_WORK = intPreferencesKey("focus_work_min")
        val FOCUS_SHORT = intPreferencesKey("focus_short_min")
        val FOCUS_LONG = intPreferencesKey("focus_long_min")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Friend",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            selectedThemeId = prefs[Keys.THEME_ID] ?: "midnight_dark",
            customPrimaryColor = prefs[Keys.CUSTOM_PRIMARY] ?: 0xFFA855F7,
            customSecondaryColor = prefs[Keys.CUSTOM_SECONDARY] ?: 0xFF38BDF8,
            customBackgroundColor = prefs[Keys.CUSTOM_BG] ?: 0xFF0A0A14,
            customSurfaceColor = prefs[Keys.CUSTOM_SURFACE] ?: 0xFF16162A,
            useCustomTheme = prefs[Keys.USE_CUSTOM_THEME] ?: false,
            visualStyleId = prefs[Keys.VISUAL_STYLE] ?: "minimal",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            usePersianCalendar = prefs[Keys.USE_PERSIAN_CAL] ?: true,
            startWeekOnSaturday = prefs[Keys.START_SAT] ?: true,
            use24HourFormat = prefs[Keys.USE_24H] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            focusWorkMinutes = prefs[Keys.FOCUS_WORK] ?: 25,
            focusShortBreakMinutes = prefs[Keys.FOCUS_SHORT] ?: 5,
            focusLongBreakMinutes = prefs[Keys.FOCUS_LONG] ?: 15
        )
    }

    suspend fun completeOnboarding(name: String, styleId: String, lang: String, persianCal: Boolean) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name.ifBlank { "Friend" }
            it[Keys.VISUAL_STYLE] = styleId
            it[Keys.LANGUAGE_CODE] = lang
            it[Keys.USE_PERSIAN_CAL] = persianCal
            it[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateUserName(name: String) = context.dataStore.edit { it[Keys.USER_NAME] = name }
    suspend fun selectTheme(themeId: String) = context.dataStore.edit {
        it[Keys.THEME_ID] = themeId
        it[Keys.USE_CUSTOM_THEME] = false
    }
    suspend fun saveCustomTheme(primary: Long, secondary: Long, bg: Long, surface: Long) {
        context.dataStore.edit {
            it[Keys.CUSTOM_PRIMARY] = primary
            it[Keys.CUSTOM_SECONDARY] = secondary
            it[Keys.CUSTOM_BG] = bg
            it[Keys.CUSTOM_SURFACE] = surface
            it[Keys.USE_CUSTOM_THEME] = true
        }
    }
    suspend fun setVisualStyle(styleId: String) = context.dataStore.edit { it[Keys.VISUAL_STYLE] = styleId }
    suspend fun setLanguage(code: String) = context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    suspend fun setPersianCalendar(enabled: Boolean) = context.dataStore.edit { it[Keys.USE_PERSIAN_CAL] = enabled }
    suspend fun setStartWeekOnSaturday(enabled: Boolean) = context.dataStore.edit { it[Keys.START_SAT] = enabled }
    suspend fun setUse24Hour(enabled: Boolean) = context.dataStore.edit { it[Keys.USE_24H] = enabled }
    suspend fun setAnimationsEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.ANIMATIONS] = enabled }
    suspend fun setNotificationsEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    suspend fun setFocusDurations(work: Int, shortBreak: Int, longBreak: Int) = context.dataStore.edit {
        it[Keys.FOCUS_WORK] = work.coerceIn(5, 120)
        it[Keys.FOCUS_SHORT] = shortBreak.coerceIn(1, 30)
        it[Keys.FOCUS_LONG] = longBreak.coerceIn(5, 60)
    }
}
