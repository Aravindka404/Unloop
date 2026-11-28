package com.scrollpill.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.scrollpill.app.data.local.ScrollCapDatabase
import com.scrollpill.app.data.local.UserPreferencesRepository
import com.scrollpill.app.domain.AppSource
import com.scrollpill.app.domain.SessionTracker
import com.scrollpill.app.overlay.PillOverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReelDetectorAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var lastScrollTimeMs: Long = 0L
    private var currentlyOnFeed = false
    private var currentSource: AppSource? = null
    private var debounceJob: Job? = null

    companion object {
        private const val SCROLL_DEBOUNCE_MS = 450L

        var tracker: SessionTracker? = null
            private set
        var isRunning: Boolean = false
            private set
    }

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                exitFeed()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true

        val db = ScrollCapDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesRepository(applicationContext)
        tracker = SessionTracker(db.dailyScrollStatsDao(), prefs)

        ContextCompat.registerReceiver(
            this,
            screenOffReceiver,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        // Start the overlay service
        scope.launch {
            prefs.preferencesFlow.collectLatest { userPrefs ->
                if (userPrefs.livePillEnabled) {
                    startOverlay()
                } else {
                    stopOverlay()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkgName = event.packageName?.toString() ?: return
        val source = FeedDetectionEngine.detectSource(pkgName) ?: run {
            // User switched to an app we don't track
            if (currentlyOnFeed) exitFeed()
            return
        }

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val root = try { rootInActiveWindow } catch (_: Exception) { null }
                val onFeed = FeedDetectionEngine.isShortFormFeed(root, pkgName)

                if (onFeed && !currentlyOnFeed) {
                    enterFeed(source)
                } else if (!onFeed && currentlyOnFeed) {
                    exitFeed()
                }
            }

            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                if (!currentlyOnFeed) {
                    val root = try { rootInActiveWindow } catch (_: Exception) { null }
                    val onFeed = FeedDetectionEngine.isShortFormFeed(root, pkgName)
                    if (onFeed) enterFeed(source)
                    if (!onFeed) return
                }

                if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
                    handleScroll(source)
                }
            }
        }
    }

    private fun handleScroll(source: AppSource) {
        val now = System.currentTimeMillis()
        if (now - lastScrollTimeMs < SCROLL_DEBOUNCE_MS) return

        // Additional debounce: wait to confirm scroll settles
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(SCROLL_DEBOUNCE_MS)
            lastScrollTimeMs = System.currentTimeMillis()
            tracker?.onScrollDetected(source)
        }
    }

    private fun enterFeed(source: AppSource) {
        currentlyOnFeed = true
        currentSource = source
        tracker?.onFeedEntered(source)
    }

    private fun exitFeed() {
        currentlyOnFeed = false
        currentSource = null
        tracker?.onFeedExited()
    }

    private fun startOverlay() {
        val intent = Intent(this, PillOverlayService::class.java)
        startService(intent)
    }

    private fun stopOverlay() {
        val intent = Intent(this, PillOverlayService::class.java)
        stopService(intent)
    }

    override fun onInterrupt() {
        exitFeed()
    }

    override fun onDestroy() {
        isRunning = false
        tracker = null
        try {
            unregisterReceiver(screenOffReceiver)
        } catch (_: Exception) {}
        scope.cancel()
        super.onDestroy()
    }
}
