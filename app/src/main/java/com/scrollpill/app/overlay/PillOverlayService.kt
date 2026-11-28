package com.scrollpill.app.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.scrollpill.app.accessibility.ReelDetectorAccessibilityService
import com.scrollpill.app.data.local.UserPreferences
import com.scrollpill.app.data.local.UserPreferencesRepository
import com.scrollpill.app.ui.theme.ScrollCapTheme

class PillOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val appViewModelStore = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = appViewModelStore

    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private lateinit var prefsRepo: UserPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        prefsRepo = UserPreferencesRepository(applicationContext)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlayView != null) return START_STICKY
        showOverlay()
        return START_STICKY
    }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 0 // Aligned to top — DisplayCutout safe area handled by composable padding
        }

        overlayView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PillOverlayService)
            setViewTreeSavedStateRegistryOwner(this@PillOverlayService)
            setViewTreeViewModelStoreOwner(this@PillOverlayService)
            setContent {
                ScrollCapTheme {
                    PillOverlayContent()
                }
            }
        }

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        windowManager?.addView(overlayView, params)
    }

    @Composable
    private fun PillOverlayContent() {
        val tracker = ReelDetectorAccessibilityService.tracker
        val prefs by prefsRepo.preferencesFlow.collectAsState(initial = UserPreferences())

        if (tracker != null) {
            val sessionState by tracker.state.collectAsState()
            DynamicIslandPill(
                reelCount = sessionState.sessionReels,
                totalReelsToday = sessionState.totalReelsToday,
                watchTimeMinutes = sessionState.totalWatchTimeMinutes,
                milestoneInterval = sessionState.milestoneInterval,
                lastMilestoneHit = sessionState.lastMilestoneHit,
                isOnFeed = sessionState.isOnFeed,
                showTimeWasted = prefs.showTimeWasted,
                autoCollapseDurationMs = prefs.autoCollapseDelayMs,
            )
        }
    }

    private fun removeOverlay() {
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
        overlayView = null
    }

    override fun onDestroy() {
        removeOverlay()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        appViewModelStore.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
