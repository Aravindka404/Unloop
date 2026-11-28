package com.scrollpill.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scrollcap_prefs")

data class UserPreferences(
    val milestoneInterval: Int = 15,
    val dailyReelCap: Int = 60,
    val livePillEnabled: Boolean = true,
    val showTimeWasted: Boolean = true,
    val autoCollapseEnabled: Boolean = false,
    val autoCollapseDelayMs: Long = 4000L,
    val hasCompletedOnboarding: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val MILESTONE_INTERVAL = intPreferencesKey("milestone_interval")
        val DAILY_REEL_CAP = intPreferencesKey("daily_reel_cap")
        val LIVE_PILL_ENABLED = booleanPreferencesKey("live_pill_enabled")
        val SHOW_TIME_WASTED = booleanPreferencesKey("show_time_wasted")
        val AUTO_COLLAPSE_ENABLED = booleanPreferencesKey("auto_collapse_enabled")
        val AUTO_COLLAPSE_DELAY_MS = longPreferencesKey("auto_collapse_delay_ms")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            milestoneInterval = prefs[Keys.MILESTONE_INTERVAL] ?: 15,
            dailyReelCap = prefs[Keys.DAILY_REEL_CAP] ?: 60,
            livePillEnabled = prefs[Keys.LIVE_PILL_ENABLED] ?: true,
            showTimeWasted = prefs[Keys.SHOW_TIME_WASTED] ?: true,
            autoCollapseEnabled = prefs[Keys.AUTO_COLLAPSE_ENABLED] ?: false,
            autoCollapseDelayMs = prefs[Keys.AUTO_COLLAPSE_DELAY_MS] ?: 4000L,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }

    suspend fun updateMilestoneInterval(value: Int) {
        context.dataStore.edit { it[Keys.MILESTONE_INTERVAL] = value }
    }

    suspend fun updateDailyReelCap(value: Int) {
        context.dataStore.edit { it[Keys.DAILY_REEL_CAP] = value }
    }

    suspend fun updateLivePillEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.LIVE_PILL_ENABLED] = value }
    }

    suspend fun updateShowTimeWasted(value: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TIME_WASTED] = value }
    }

    suspend fun updateAutoCollapse(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_COLLAPSE_ENABLED] = enabled }
    }

    suspend fun updateAutoCollapseDelay(delayMs: Long) {
        context.dataStore.edit { it[Keys.AUTO_COLLAPSE_DELAY_MS] = delayMs }
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }
}
