package com.scrollpill.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFeatureSettings
import androidx.compose.ui.unit.dp
import com.scrollpill.app.data.local.DailyScrollStats
import com.scrollpill.app.ui.theme.OnSurface
import com.scrollpill.app.ui.theme.OnSurfaceVariant
import com.scrollpill.app.ui.theme.OutlineVariant
import com.scrollpill.app.ui.theme.PillAmber
import com.scrollpill.app.ui.theme.Primary
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.Secondary
import com.scrollpill.app.ui.theme.Spacing
import com.scrollpill.app.ui.theme.SurfaceContainer
import com.scrollpill.app.ui.theme.SurfaceContainerLowest

private val TabularFigures = FontFeatureSettings("tnum")

@Composable
fun DashboardScreen(
    todayStats: DailyScrollStats?,
    dailyCap: Int,
    milestoneInterval: Int,
    livePillEnabled: Boolean,
    onLivePillToggle: (Boolean) -> Unit,
    onMilestoneClick: () -> Unit,
    onTrackedFeedsClick: () -> Unit,
) {
    val stats = todayStats ?: DailyScrollStats(date = "")
    val capProgress = if (dailyCap > 0) stats.totalReels.toFloat() / dailyCap else 0f
    val capPercentage = if (dailyCap > 0) ((stats.totalReels.toFloat() / dailyCap) * 100).toInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.PageMargin)
            .padding(top = Spacing.GutterXl, bottom = Spacing.GutterXl),
        verticalArrangement = Arrangement.spacedBy(Spacing.GutterLg),
    ) {
        // App header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Spacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.GutterSm),
            ) {
                Spacer(
                    modifier = Modifier
                        .size(width = 16.dp, height = 10.dp)
                        .clip(CircleShape)
                        .background(Secondary)
                )
                Text(
                    text = "ScrollCap",
                    style = SCType.HeadlineMd,
                    color = OnSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
            ) {
                Text(
                    text = "Live Pill",
                    style = SCType.MonoSm,
                    color = OnSurfaceVariant,
                )
                Switch(
                    checked = livePillEnabled,
                    onCheckedChange = onLivePillToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Primary,
                        uncheckedTrackColor = SurfaceContainer,
                    ),
                )
            }
        }

        // Hero Metric Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceContainerLowest)
                .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp))
                .padding(Spacing.CardPad),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterXl),
        ) {
            // Numbers readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left Column: Reels Today
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
                ) {
                    Text(
                        text = "${stats.totalReels}",
                        style = SCType.MonoMetric.copy(fontFeatureSettings = TabularFigures),
                        color = OnSurface,
                    )
                    Text(
                        text = "REELS TODAY",
                        style = SCType.LabelSm,
                        color = OnSurfaceVariant,
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(56.dp)
                        .background(OutlineVariant)
                )

                // Right Column: Time Wasted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = Spacing.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
                ) {
                    Text(
                        text = "${stats.totalWatchTimeMinutes}m",
                        style = SCType.MonoMetric.copy(fontFeatureSettings = TabularFigures),
                        color = Secondary,
                    )
                    Text(
                        text = "TIME WASTED",
                        style = SCType.LabelSm,
                        color = OnSurfaceVariant,
                    )
                }
            }

            // Progress bar and cap breakdown
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)) {
                LinearProgressIndicator(
                    progress = { capProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = PillAmber,
                    trackColor = SurfaceContainer,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${stats.totalReels} / $dailyCap daily cap",
                        style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                        color = OnSurfaceVariant,
                    )
                    Text(
                        text = "$capPercentage%",
                        style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                        color = OnSurface,
                    )
                }
            }
        }

        // Tracking Rules Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceContainerLowest)
                .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp)),
        ) {
            // Milestone Alert Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onMilestoneClick)
                    .padding(Spacing.CardPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(width = 12.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(PillAmber)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)) {
                        Text(
                            text = "Milestone Alert",
                            style = SCType.TitleMd,
                            color = OnSurface,
                        )
                        Text(
                            text = "Every $milestoneInterval reels",
                            style = SCType.BodySm,
                            color = OnSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(OutlineVariant)
            )

            // Tracked Feeds Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onTrackedFeedsClick)
                    .padding(Spacing.CardPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(width = 12.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(Secondary)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)) {
                        Text(
                            text = "Tracked Feeds",
                            style = SCType.TitleMd,
                            color = OnSurface,
                        )
                        Text(
                            text = "Instagram Reels, YouTube Shorts",
                            style = SCType.BodySm,
                            color = OnSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    com.scrollpill.app.ui.theme.ScrollCapTheme {
        DashboardScreen(
            todayStats = DailyScrollStats(
                date = "2026-11-23",
                instagramReels = 34,
                youtubeShorts = 14,
                instagramWatchTimeMs = 16 * 60 * 1000L,
                youtubeWatchTimeMs = 6 * 60 * 1000L,
            ),
            dailyCap = 60,
            milestoneInterval = 15,
            livePillEnabled = true,
            onLivePillToggle = {},
            onMilestoneClick = {},
            onTrackedFeedsClick = {},
        )
    }
}
