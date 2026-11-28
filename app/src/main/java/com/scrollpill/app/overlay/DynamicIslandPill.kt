package com.scrollpill.app.overlay

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFeatureSettings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scrollpill.app.ui.theme.OnPillSurface
import com.scrollpill.app.ui.theme.Outline
import com.scrollpill.app.ui.theme.PillAmber
import com.scrollpill.app.ui.theme.PillBorder
import com.scrollpill.app.ui.theme.PillSurface
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.Spacing
import kotlinx.coroutines.delay

private val PillExpandEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val TabularFigures = FontFeatureSettings("tnum")

@Composable
fun DynamicIslandPill(
    reelCount: Int,
    totalReelsToday: Int,
    watchTimeMinutes: Int,
    milestoneInterval: Int,
    lastMilestoneHit: Int,
    isOnFeed: Boolean,
    showTimeWasted: Boolean = true,
    autoCollapseDurationMs: Long = 4000L,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }
    var userTapped by remember { mutableStateOf(false) }

    // Trigger expansion when milestone is reached
    LaunchedEffect(lastMilestoneHit) {
        if (lastMilestoneHit > 0 && milestoneInterval > 0 && lastMilestoneHit == reelCount) {
            isExpanded = true
            delay(autoCollapseDurationMs)
            if (!userTapped) isExpanded = false
        }
    }

    // Auto collapse after manual tap
    LaunchedEffect(userTapped) {
        if (userTapped) {
            isExpanded = true
            delay(autoCollapseDurationMs)
            isExpanded = false
            userTapped = false
        }
    }

    // Hide if not on a short-form video feed and no active session
    if (!isOnFeed && reelCount == 0) return

    Row(
        modifier = modifier
            .padding(top = Spacing.GutterLg)
            .animateContentSize(
                animationSpec = tween(durationMillis = 220, easing = PillExpandEasing)
            )
            .clip(CircleShape)
            .background(PillSurface)
            .border(1.dp, PillBorder, CircleShape)
            .clickable {
                userTapped = !userTapped
                isExpanded = userTapped
            }
            .padding(
                horizontal = if (isExpanded) Spacing.GutterLg else Spacing.GutterMd,
                vertical = Spacing.GutterXs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.GutterSm),
    ) {
        // Camera cutout aperture dot
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(PillBorder)
                .border(1.dp, Outline, CircleShape)
        )

        if (isExpanded) {
            // Expanded Milestone State
            Text(
                text = "$reelCount REELS",
                style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                color = OnPillSurface,
                fontWeight = FontWeight.Bold,
            )

            if (showTimeWasted) {
                Text(
                    text = "${watchTimeMinutes}m WASTED",
                    style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                    color = PillAmber,
                    fontWeight = FontWeight.Bold,
                )
            }

            IconButton(
                onClick = {
                    isExpanded = false
                    userTapped = false
                },
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = OnPillSurface,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            // Resting State: pulsing amber dot + tabular numeral reel count
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(PillAmber)
            )
            Text(
                text = "$reelCount",
                style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                color = OnPillSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun DynamicIslandPillRestingPreview() {
    DynamicIslandPill(
        reelCount = 14,
        totalReelsToday = 48,
        watchTimeMinutes = 22,
        milestoneInterval = 15,
        lastMilestoneHit = 0,
        isOnFeed = true,
    )
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun DynamicIslandPillMilestonePreview() {
    DynamicIslandPill(
        reelCount = 15,
        totalReelsToday = 48,
        watchTimeMinutes = 7,
        milestoneInterval = 15,
        lastMilestoneHit = 15,
        isOnFeed = true,
    )
}
