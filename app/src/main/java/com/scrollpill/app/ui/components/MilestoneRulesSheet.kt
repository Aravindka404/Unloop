package com.scrollpill.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFeatureSettings
import androidx.compose.ui.unit.dp
import com.scrollpill.app.data.local.UserPreferences
import com.scrollpill.app.ui.theme.AmberContainer
import com.scrollpill.app.ui.theme.OnAmberContainer
import com.scrollpill.app.ui.theme.OnPrimary
import com.scrollpill.app.ui.theme.OnSurface
import com.scrollpill.app.ui.theme.OnSurfaceVariant
import com.scrollpill.app.ui.theme.OutlineVariant
import com.scrollpill.app.ui.theme.PillAmber
import com.scrollpill.app.ui.theme.Primary
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.Spacing
import com.scrollpill.app.ui.theme.Surface
import com.scrollpill.app.ui.theme.SurfaceContainer
import com.scrollpill.app.ui.theme.SurfaceContainerLowest

private val TabularFigures = FontFeatureSettings("tnum")
private val INTERVAL_OPTIONS = listOf(10, 15, 25, 50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilestoneRulesSheet(
    currentPrefs: UserPreferences,
    onDismiss: () -> Unit,
    onSave: (milestoneInterval: Int, dailyCap: Int, showTimeWasted: Boolean, autoCollapse: Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedInterval by remember { mutableIntStateOf(currentPrefs.milestoneInterval) }
    var dailyCap by remember { mutableFloatStateOf(currentPrefs.dailyReelCap.toFloat()) }
    var showTimeWasted by remember { mutableStateOf(currentPrefs.showTimeWasted) }
    var autoCollapse by remember { mutableStateOf(currentPrefs.autoCollapseEnabled) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = SurfaceContainerLowest,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = Spacing.GutterMd)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(OutlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.PageMargin)
                .padding(bottom = Spacing.GutterXl),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterXl),
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.GutterSm),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(width = 14.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(PillAmber)
                    )
                    Text(
                        text = "CONFIGURATION",
                        style = SCType.LabelSm,
                        color = OnSurfaceVariant,
                    )
                }
                Text(
                    text = "Pill & Milestone Rules",
                    style = SCType.HeadlineMd,
                    color = OnSurface,
                )
            }

            // Control 1: Milestone Interval
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)) {
                Text(
                    text = "Milestone Interval",
                    style = SCType.LabelLg,
                    color = OnSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Surface)
                        .border(1.dp, OutlineVariant, CircleShape)
                        .padding(Spacing.GutterXs),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
                ) {
                    INTERVAL_OPTIONS.forEach { interval ->
                        val isSelected = selectedInterval == interval
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .then(
                                    if (isSelected) Modifier.background(Primary) else Modifier
                                )
                                .clickable { selectedInterval = interval }
                                .padding(vertical = Spacing.GutterSm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$interval",
                                style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                                color = if (isSelected) OnPrimary else OnSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Control 2: Daily Reel Cap Slider
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Daily Reel Cap",
                        style = SCType.LabelLg,
                        color = OnSurface,
                    )
                    Text(
                        text = "${dailyCap.toInt()} reels",
                        style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                        color = OnAmberContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AmberContainer)
                            .padding(horizontal = Spacing.GutterSm, vertical = Spacing.GutterXs),
                    )
                }
                Slider(
                    value = dailyCap,
                    onValueChange = { dailyCap = it },
                    valueRange = 20f..150f,
                    steps = 25,
                    colors = SliderDefaults.colors(
                        thumbColor = Primary,
                        activeTrackColor = Primary,
                        inactiveTrackColor = SurfaceContainer,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "20",
                        style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                        color = OnSurfaceVariant,
                    )
                    Text(
                        text = "150",
                        style = SCType.MonoSm.copy(fontFeatureSettings = TabularFigures),
                        color = OnSurfaceVariant,
                    )
                }
            }

            // Control 3: Toggle Rows
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(OutlineVariant)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.GutterLg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Show Time Wasted on Milestone",
                        style = SCType.BodyMd,
                        color = OnSurface,
                    )
                    Switch(
                        checked = showTimeWasted,
                        onCheckedChange = { showTimeWasted = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Primary,
                            uncheckedTrackColor = SurfaceContainer,
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(OutlineVariant)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.GutterLg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Auto-hide Pill After 4s",
                        style = SCType.BodyMd,
                        color = OnSurface,
                    )
                    Switch(
                        checked = autoCollapse,
                        onCheckedChange = { autoCollapse = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Primary,
                            uncheckedTrackColor = SurfaceContainer,
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(OutlineVariant)
                )
            }

            // Save Action Button
            Button(
                onClick = {
                    onSave(selectedInterval, dailyCap.toInt(), showTimeWasted, autoCollapse)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary,
                ),
                contentPadding = PaddingValues(
                    horizontal = Spacing.GutterXl,
                    vertical = Spacing.GutterLg,
                ),
            ) {
                Text("Save Rules", style = SCType.LabelLg)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MilestoneRulesSheetPreview() {
    com.scrollpill.app.ui.theme.ScrollCapTheme {
        MilestoneRulesSheet(
            currentPrefs = UserPreferences(
                milestoneInterval = 15,
                dailyReelCap = 60,
                showTimeWasted = true,
                autoCollapseEnabled = false,
            ),
            onDismiss = {},
            onSave = { _, _, _, _ -> },
        )
    }
}
