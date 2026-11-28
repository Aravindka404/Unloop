package com.scrollpill.app.domain

import com.scrollpill.app.data.local.DailyScrollStats
import com.scrollpill.app.data.local.DailyScrollStatsDao
import com.scrollpill.app.data.local.UserPreferences
import com.scrollpill.app.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class AppSource { INSTAGRAM, YOUTUBE }

data class SessionState(
    val sessionReels: Int = 0,
    val totalReelsToday: Int = 0,
    val totalWatchTimeMinutes: Int = 0,
    val activeApp: AppSource? = null,
    val isOnFeed: Boolean = false,
    val lastMilestoneHit: Int = 0,
    val dailyCap: Int = 60,
    val milestoneInterval: Int = 15,
)

class SessionTracker(
    private val dao: DailyScrollStatsDao,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private var feedEnteredTimeMs: Long = 0L
    private var currentPrefs = UserPreferences()

    init {
        scope.launch {
            prefsRepo.preferencesFlow.collectLatest { prefs ->
                currentPrefs = prefs
                _state.update {
                    it.copy(
                        dailyCap = prefs.dailyReelCap,
                        milestoneInterval = prefs.milestoneInterval,
                    )
                }
            }
        }
        scope.launch {
            val today = todayString()
            dao.getByDate(today).collectLatest { stats ->
                val s = stats ?: DailyScrollStats(date = today)
                _state.update {
                    it.copy(
                        totalReelsToday = s.totalReels,
                        totalWatchTimeMinutes = s.totalWatchTimeMinutes,
                    )
                }
            }
        }
    }

    fun onFeedEntered(source: AppSource) {
        feedEnteredTimeMs = System.currentTimeMillis()
        _state.update { it.copy(activeApp = source, isOnFeed = true) }
    }

    fun onFeedExited() {
        flushWatchTime()
        _state.update { it.copy(activeApp = null, isOnFeed = false, sessionReels = 0) }
    }

    fun onScrollDetected(source: AppSource) {
        scope.launch {
            val today = todayString()
            ensureTodayRow(today)
            when (source) {
                AppSource.INSTAGRAM -> dao.incrementInstagramReels(today)
                AppSource.YOUTUBE -> dao.incrementYoutubeShorts(today)
            }
        }
        _state.update { current ->
            val newSession = current.sessionReels + 1
            val newTotal = current.totalReelsToday + 1
            val milestoneHit = if (currentPrefs.milestoneInterval > 0 &&
                newSession % currentPrefs.milestoneInterval == 0
            ) newSession else current.lastMilestoneHit
            current.copy(
                sessionReels = newSession,
                totalReelsToday = newTotal,
                lastMilestoneHit = milestoneHit,
            )
        }
    }

    fun flushWatchTime() {
        if (feedEnteredTimeMs <= 0L) return
        val duration = System.currentTimeMillis() - feedEnteredTimeMs
        feedEnteredTimeMs = System.currentTimeMillis()
        val source = _state.value.activeApp ?: return
        scope.launch {
            val today = todayString()
            ensureTodayRow(today)
            when (source) {
                AppSource.INSTAGRAM -> dao.addInstagramWatchTime(today, duration)
                AppSource.YOUTUBE -> dao.addYoutubeWatchTime(today, duration)
            }
        }
    }

    private suspend fun ensureTodayRow(today: String) {
        dao.insertIfNotExists(DailyScrollStats(date = today))
    }

    private fun todayString(): String =
        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
}
