package com.scrollpill.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.scrollpill.app.accessibility.ReelDetectorAccessibilityService
import com.scrollpill.app.data.local.ScrollCapDatabase
import com.scrollpill.app.data.local.UserPreferences
import com.scrollpill.app.data.local.UserPreferencesRepository
import com.scrollpill.app.ui.components.MilestoneRulesSheet
import com.scrollpill.app.ui.screens.DashboardScreen
import com.scrollpill.app.ui.screens.HistoryScreen
import com.scrollpill.app.ui.screens.OnboardingScreen
import com.scrollpill.app.ui.theme.OnSurface
import com.scrollpill.app.ui.theme.OnSurfaceVariant
import com.scrollpill.app.ui.theme.Primary
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.ScrollCapTheme
import com.scrollpill.app.ui.theme.SurfaceContainerLowest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {

    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var database: ScrollCapDatabase

    // Live permission states refreshed in onResume
    private val _hasOverlay = mutableStateOf(false)
    private val _hasAccessibility = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        prefsRepo = UserPreferencesRepository(applicationContext)
        database = ScrollCapDatabase.getInstance(applicationContext)

        setContent {
            ScrollCapTheme {
                MainContent()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        _hasOverlay.value = Settings.canDrawOverlays(this)
        _hasAccessibility.value = isAccessibilityServiceEnabled()
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
        val enabledServices = am.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_GENERIC
        )
        val expectedServiceName = ReelDetectorAccessibilityService::class.java.name
        return enabledServices.any { service ->
            service.resolveInfo?.serviceInfo?.name == expectedServiceName
        }
    }

    @Composable
    private fun MainContent() {
        val prefs by prefsRepo.preferencesFlow.collectAsState(initial = UserPreferences())
        val hasOverlay by _hasOverlay
        val hasAccessibility by _hasAccessibility
        val scope = rememberCoroutineScope()

        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val todayStats by database.dailyScrollStatsDao().getByDate(today)
            .collectAsState(initial = null)
        val recentStats by database.dailyScrollStatsDao().getRecent(30)
            .collectAsState(initial = emptyList())

        var showMilestoneSheet by remember { mutableStateOf(false) }

        // Route: If permissions not granted or user hasn't finished onboarding, show OnboardingScreen
        if (!prefs.hasCompletedOnboarding || !hasOverlay || !hasAccessibility) {
            OnboardingScreen(
                hasOverlayPermission = hasOverlay,
                hasAccessibilityPermission = hasAccessibility,
                onStartTracking = {
                    scope.launch { prefsRepo.setOnboardingCompleted() }
                },
            )
        } else {
            var selectedTab by remember { mutableIntStateOf(0) }

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = SurfaceContainerLowest,
                        contentColor = OnSurface,
                    ) {
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 0) Icons.Filled.Today else Icons.Outlined.Today,
                                    contentDescription = "Today",
                                )
                            },
                            label = { Text("Today", style = SCType.LabelSm) },
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                unselectedIconColor = OnSurfaceVariant,
                                unselectedTextColor = OnSurfaceVariant,
                                indicatorColor = SurfaceContainerLowest,
                            ),
                        )
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 1) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                                    contentDescription = "History",
                                )
                            },
                            label = { Text("History", style = SCType.LabelSm) },
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                unselectedIconColor = OnSurfaceVariant,
                                unselectedTextColor = OnSurfaceVariant,
                                indicatorColor = SurfaceContainerLowest,
                            ),
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(innerPadding),
                ) {
                    when (selectedTab) {
                        0 -> DashboardScreen(
                            todayStats = todayStats,
                            dailyCap = prefs.dailyReelCap,
                            milestoneInterval = prefs.milestoneInterval,
                            livePillEnabled = prefs.livePillEnabled,
                            onLivePillToggle = { enabled ->
                                scope.launch { prefsRepo.updateLivePillEnabled(enabled) }
                            },
                            onMilestoneClick = { showMilestoneSheet = true },
                            onTrackedFeedsClick = { /* Instagram Reels & YouTube Shorts are actively monitored */ },
                        )
                        1 -> HistoryScreen(
                            recentStats = recentStats,
                            dailyCap = prefs.dailyReelCap,
                        )
                    }
                }
            }

            if (showMilestoneSheet) {
                MilestoneRulesSheet(
                    currentPrefs = prefs,
                    onDismiss = { showMilestoneSheet = false },
                    onSave = { interval, cap, showTime, autoHide ->
                        scope.launch {
                            prefsRepo.updateMilestoneInterval(interval)
                            prefsRepo.updateDailyReelCap(cap)
                            prefsRepo.updateShowTimeWasted(showTime)
                            prefsRepo.updateAutoCollapse(autoHide)
                        }
                        showMilestoneSheet = false
                    },
                )
            }
        }
    }
}
