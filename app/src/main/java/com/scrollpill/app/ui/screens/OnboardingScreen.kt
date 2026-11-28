package com.scrollpill.app.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scrollpill.app.ui.theme.OnPrimary
import com.scrollpill.app.ui.theme.OnSuccessContainer
import com.scrollpill.app.ui.theme.OnSurfaceVariant
import com.scrollpill.app.ui.theme.OutlineVariant
import com.scrollpill.app.ui.theme.PillAmber
import com.scrollpill.app.ui.theme.Primary
import com.scrollpill.app.ui.theme.SCType
import com.scrollpill.app.ui.theme.Spacing
import com.scrollpill.app.ui.theme.SuccessColor
import com.scrollpill.app.ui.theme.SuccessContainer
import com.scrollpill.app.ui.theme.SurfaceContainerLowest

@Composable
fun OnboardingScreen(
    hasOverlayPermission: Boolean,
    hasAccessibilityPermission: Boolean,
    onStartTracking: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.PageMargin)
            .padding(top = Spacing.GutterXl, bottom = Spacing.GutterXl),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXl)) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)) {
                // Pill dot eyebrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.GutterSm),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(width = 16.dp, height = 10.dp)
                            .clip(CircleShape)
                            .background(PillAmber)
                    )
                    Text(
                        text = "LOCAL SETUP",
                        style = SCType.LabelSm,
                        color = OnSurfaceVariant,
                    )
                }
                Text(
                    text = "ScrollCap",
                    style = SCType.HeadlineLg,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "A quiet floating pill counts Reels and Shorts locally on-device. Nothing leaves your phone.",
                    style = SCType.BodyMd,
                    color = OnSurfaceVariant,
                )
            }

            // Permission cards
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterMd)) {
                PermissionCard(
                    title = "Display Over Other Apps",
                    description = "Keeps the live counter pill visible above feeds.",
                    isGranted = hasOverlayPermission,
                    onGrant = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            android.net.Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                )
                PermissionCard(
                    title = "Scroll Detection",
                    description = "Accessibility service for Reels and Shorts.",
                    isGranted = hasAccessibilityPermission,
                    onGrant = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                )
            }

            // Privacy disclosure
            if (!hasAccessibilityPermission) {
                Text(
                    text = "ScrollCap uses an Accessibility Service to detect scroll events in Instagram and YouTube only. All data stays on-device and is never transmitted. On Android 13+ sideloaded apps, you may need to tap \"Allow restricted settings\" in App Info first.",
                    style = SCType.BodySm,
                    color = OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Spacing.GutterSm),
                )
            }
        }

        // Start button
        Button(
            onClick = onStartTracking,
            enabled = hasOverlayPermission && hasAccessibilityPermission,
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary,
            ),
            contentPadding = ButtonDefaults.ContentPadding.let {
                androidx.compose.foundation.layout.PaddingValues(
                    horizontal = Spacing.GutterXl,
                    vertical = Spacing.GutterLg,
                )
            }
        ) {
            Text("Start Tracking", style = SCType.LabelLg)
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    isGranted: Boolean,
    onGrant: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceContainerLowest)
            .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp))
            .padding(Spacing.CardPad),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
        ) {
            Text(title, style = SCType.TitleMd, color = MaterialTheme.colorScheme.onSurface)
            Text(description, style = SCType.BodySm, color = OnSurfaceVariant)
        }
        if (isGranted) {
            Button(
                onClick = {},
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessContainer,
                    contentColor = OnSuccessContainer,
                ),
                contentPadding = ButtonDefaults.ContentPadding.let {
                    androidx.compose.foundation.layout.PaddingValues(
                        horizontal = Spacing.GutterMd,
                        vertical = Spacing.GutterSm,
                    )
                }
            ) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SuccessColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.size(Spacing.GutterXs))
                Text("Granted", style = SCType.LabelLg)
            }
        } else {
            Button(
                onClick = onGrant,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary,
                ),
                contentPadding = ButtonDefaults.ContentPadding.let {
                    androidx.compose.foundation.layout.PaddingValues(
                        horizontal = Spacing.GutterLg,
                        vertical = Spacing.GutterSm,
                    )
                }
            ) {
                Text("Grant", style = SCType.LabelLg)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    com.scrollpill.app.ui.theme.ScrollCapTheme {
        OnboardingScreen(
            hasOverlayPermission = false,
            hasAccessibilityPermission = true,
            onStartTracking = {},
        )
    }
}
