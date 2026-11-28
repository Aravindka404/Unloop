# ScrollCap ⏱️💊

A quiet, Dynamic Island-style floating pill overlay Android app that counts Instagram Reels and YouTube Shorts scrolls locally in real-time, displaying session milestones and active wasted time.

Designed with strict visual fidelity from the **Stitch Design System** (Warm Parchment Palette, Plus Jakarta Sans, JetBrains Mono, and tabular figures).

---

## Features

- **Real-Time Feed Detection (`AccessibilityService`):**
  - Monitors `com.instagram.android` and `com.google.android.youtube`.
  - Resilient layout structure detection using vertical-pager containers and feed markers (`FeedDetectionEngine`).
  - `>= 450ms` scroll debouncing to avoid double-counting inertial fling gestures.
  - Active watch time measurement that starts when entering a short-form video feed and pauses automatically upon switching apps, leaving the feed, or locking the screen (`ACTION_SCREEN_OFF`).

- **Dynamic Island Floating Pill (`WindowManager` + Jetpack Compose):**
  - Positioned top-center aligned with the front camera cutout / status bar insets using `FLAG_NOT_FOCUSABLE | FLAG_LAYOUT_IN_SCREEN | FLAG_LAYOUT_NO_LIMITS`.
  - **Resting State:** Compact matte espresso capsule (`#16130F`), camera cutout aperture dot, pulsing amber indicator, and tabular numeral live reel counter.
  - **Milestone Hit State:** Smoothly expands (`animateContentSize`) when `sessionReels % milestoneInterval == 0` (or on tap) to display `"{count} REELS"` and `"{minutes}m WASTED"`.
  - Auto-collapses back after 4s (or custom configured delay) with manual dismiss button.

- **Local-Only Privacy:**
  - 100% on-device processing. No data, analytics, or network payloads ever leave the device.
  - Room Database (`DailyScrollStats`) persists daily reels count and watch time across Instagram Reels and YouTube Shorts.
  - Jetpack DataStore Preferences stores user settings (daily reel cap, milestone interval, live pill toggle, auto-collapse).

- **Permissions & Android 13+ Compliance:**
  - Clean deep-linking to `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` and `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
  - Auto-refreshes permission state upon returning in `onResume`.
  - Clear local privacy disclosure and Android 13+ "Allow restricted settings" helper note.

---

## Architecture & Tech Stack

```
com.scrollpill.app
├── ScrollCapApp.kt                    # Application class
├── MainActivity.kt                    # Permission gating, Navigation Compose, Bottom Bar
├── ui/
│   ├── theme/
│   │   ├── Color.kt                   # Stitch Warm Parchment palette tokens
│   │   ├── Type.kt                    # Display, Headline, Title, Body, Mono (tabular figures)
│   │   ├── Theme.kt                   # MaterialTheme configuration & shapes
│   │   └── Spacing.kt                 # Consistent spacing tokens (Gutter, CardPad, PageMargin)
│   ├── screens/
│   │   ├── OnboardingScreen.kt        # Permissions setup & privacy disclosure
│   │   ├── DashboardScreen.kt         # Today hero card, daily cap progress, milestone links
│   │   └── HistoryScreen.kt           # 7d / 30d bar chart with cap line & app breakdown
│   └── components/
│       └── MilestoneRulesSheet.kt     # Modal bottom sheet for interval, cap slider, and toggles
├── overlay/
│   ├── PillOverlayService.kt          # WindowManager service hosting ComposeView with Lifecycle
│   └── DynamicIslandPill.kt           # Floating capsule composable with resting & milestone states
├── accessibility/
│   ├── ReelDetectorAccessibilityService.kt # Accessibility event listener & scroll debouncer
│   └── FeedDetectionEngine.kt         # Resilient vertical pager tree traversal & feed detector
├── data/local/
│   ├── DailyScrollStats.kt            # Room entity for daily counts & watch times
│   ├── DailyScrollStatsDao.kt         # DAO with reactive Flow queries & atomic updates
│   ├── ScrollCapDatabase.kt           # Room Database singleton
│   └── UserPreferencesRepository.kt   # DataStore Preferences repository
└── domain/
    └── SessionTracker.kt              # StateFlow coordinator managing live sessions & stats
```

---

## Building & Running

### Requirements
- **JDK:** Java 17+
- **Android SDK:** Compile SDK 35, Min SDK 26, Target SDK 35
- **Build System:** Gradle 8.9 + Android Gradle Plugin 8.7.3 + Kotlin 2.0.21

### Commands
```bash
# Build Debug APK
./gradlew assembleDebug

# Run Lint checks
./gradlew lint

# Install Debug APK to connected device / emulator
./gradlew installDebug
```

Output APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`
