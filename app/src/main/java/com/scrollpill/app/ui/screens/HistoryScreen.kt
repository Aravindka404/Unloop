package com.scrollpill.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFeatureSettings
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scrollpill.app.data.local.DailyScrollStats
import com.scrollpill.app.ui.theme.Alert
import com.scrollpill.app.ui.theme.AmberContainer
import com.scrollpill.app.ui.theme.OnAmberContainer
import com.scrollpill.app.ui.theme.OnPrimary
import com.scrollpill.app.ui.theme.OnSurface
import com.scrollpill.app.ui.theme.OnSurfaceVariant
import com.scrollpill.app.ui.theme.Outline
import com.scrollpill.app.ui.theme.OutlineVariant
import com.scrollpill.app.ui.theme.PillAmber
import com.scrollpill.app.ui.theme.Primary
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.Secondary
import com.scrollpill.app.ui.theme.Spacing
import com.scrollpill.app.ui.theme.Surface
import com.scrollpill.app.ui.theme.SurfaceContainerLowest
import com.scrollpill.app.ui.theme.Twilight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val TabularFigures = FontFeatureSettings("tnum")

@Composable
fun HistoryScreen(
    recentStats: List<DailyScrollStats>,
    dailyCap: Int,
) {
    var selectedDays by remember { mutableIntStateOf(7) }

    // Prepare complete data points for the selected number of days (defaulting to 0 for missing days)
    val today = LocalDate.now()
    val fullStats = remember(recentStats, selectedDays) {
        val statsMap = recentStats.associateBy { it.date }
        (selectedDays - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
            statsMap[date] ?: DailyScrollStats(date = date)
        }
    }

    val avgReels = if (fullStats.isNotEmpty()) {
        fullStats.sumOf { it.totalReels } / fullStats.size
    } else 0

    val totalIgReels = fullStats.sumOf { it.instagramReels }
    val totalIgMinutes = fullStats.sumOf { it.instagramWatchTimeMs } / 60_000
    val totalYtReels = fullStats.sumOf { it.youtubeShorts }
    val totalYtMinutes = fullStats.sumOf { it.youtubeWatchTimeMs } / 60_000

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
                        .background(Twilight)
                )
                Text(
                    text = "History",
                    style = SCType.HeadlineMd,
                    color = OnSurface,
                )
            }

            // 7d / 30d toggle tabs
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Surface)
                    .border(1.dp, OutlineVariant, CircleShape)
                    .padding(Spacing.GutterXs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
            ) {
                FilterTab(
                    text = "7 Days",
                    selected = selectedDays == 7,
                    onClick = { selectedDays = 7 },
                )
                FilterTab(
                    text = "30 Days",
                    selected = selectedDays == 30,
                    onClick = { selectedDays = 30 },
                )
            }
        }

        // Daily Reels Bar Chart Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceContainerLowest)
                .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp))
                .padding(Spacing.CardPad),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterLg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Daily Reels",
                    style = SCType.TitleMd,
                    color = OnSurface,
                )
                Text(
                    text = "Avg $avgReels / day",
                    style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                    color = OnAmberContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AmberContainer)
                        .padding(horizontal = Spacing.GutterSm, vertical = Spacing.GutterXs),
                )
            }

            // Interactive Bar Chart
            HistoryBarChart(
                stats = fullStats,
                dailyCap = dailyCap,
                isWeeklyView = selectedDays == 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
            )
        }

        // Compact App Breakdown Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceContainerLowest)
                .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp)),
        ) {
            AppBreakdownRow(
                label = "Instagram Reels",
                dotColor = Alert,
                reels = totalIgReels,
                minutes = totalIgMinutes.toInt(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(OutlineVariant)
            )
            AppBreakdownRow(
                label = "YouTube Shorts",
                dotColor = PillAmber,
                reels = totalYtReels,
                minutes = totalYtMinutes.toInt(),
            )
        }
    }
}

@Composable
private fun FilterTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = SCType.LabelSm,
        color = if (selected) OnPrimary else OnSurfaceVariant,
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (selected) Modifier.background(Primary) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.GutterMd, vertical = Spacing.GutterXs),
    )
}

@Composable
private fun AppBreakdownRow(
    label: String,
    dotColor: Color,
    reels: Int,
    minutes: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
                    .background(dotColor)
            )
            Text(
                text = label,
                style = SCType.TitleMd,
                color = OnSurface,
            )
        }
        Text(
            text = "$reels reels · ${minutes}m",
            style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
            color = OnSurfaceVariant,
        )
    }
}

@Composable
private fun HistoryBarChart(
    stats: List<DailyScrollStats>,
    dailyCap: Int,
    isWeeklyView: Boolean,
    modifier: Modifier = Modifier,
) {
    val maxCount = maxOf(stats.maxOfOrNull { it.totalReels } ?: 1, (dailyCap * 1.25f).toInt(), 1)
    val capFraction = dailyCap.toFloat() / maxCount
    val outlineColor = Outline

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .drawBehind {
                    // Dashed cap line across chart
                    val capY = size.height * (1f - capFraction)
                    drawLine(
                        color = outlineColor,
                        start = Offset(0f, capY),
                        end = Offset(size.width, capY),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                        strokeWidth = 1.dp.toPx(),
                    )
                },
        ) {
            // "60 cap" readout label aligned to top of dashed line
            Text(
                text = "$dailyCap cap",
                style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                color = OnSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = Spacing.GutterXs),
            )

            // Bars
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Spacing.GutterMd),
                horizontalArrangement = Arrangement.spacedBy(
                    if (isWeeklyView) Spacing.GutterSm else Spacing.GutterXs
                ),
                verticalAlignment = Alignment.Bottom,
            ) {
                stats.forEach { stat ->
                    val fraction = stat.totalReels.toFloat() / maxCount
                    val isOverCap = stat.totalReels > dailyCap
                    val barColor = if (isOverCap) Alert else Secondary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(fraction.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(barColor),
                    )
                }
            }
        }

        // X-Axis labels
        Spacer(modifier = Modifier.height(Spacing.GutterSm))
        if (isWeeklyView) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                stats.forEach { stat ->
                    val dayLetter = try {
                        val d = LocalDate.parse(stat.date)
                        d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
                    } catch (_: Exception) {
                        "-"
                    }
                    val isOverCap = stat.totalReels > dailyCap
                    Text(
                        text = dayLetter,
                        style = SCType.MonoSm,
                        color = if (isOverCap) Alert else OnSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "30d ago",
                    style = SCType.MonoSm,
                    color = OnSurfaceVariant,
                )
                Text(
                    text = "Today",
                    style = SCType.MonoSm,
                    color = OnSurface,
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    com.scrollpill.app.ui.theme.ScrollCapTheme {
        HistoryScreen(
            recentStats = listOf(
                DailyScrollStats("2026-11-23", 34, 14, 16 * 60 * 1000L, 6 * 60 * 1000L),
                DailyScrollStats("2026-11-22", 50, 22, 25 * 60 * 1000L, 10 * 60 * 1000L),
                DailyScrollStats("2026-11-21", 20, 10, 10 * 60 * 1000L, 5 * 60 * 1000L),
                DailyScrollStats("2026-11-20", 30, 15, 15 * 60 * 1000L, 8 * 60 * 1000L),
                DailyScrollStats("2026-11-19", 60, 25, 35 * 60 * 1000L, 15 * 60 * 1000L),
                DailyScrollStats("2026-11-18", 18, 5, 8 * 60 * 1000L, 2 * 60 * 1000L),
                DailyScrollStats("2026-11-17", 25, 12, 12 * 60 * 1000L, 6 * 60 * 1000L),
            ),
            dailyCap = 60,
        )
    }
}
