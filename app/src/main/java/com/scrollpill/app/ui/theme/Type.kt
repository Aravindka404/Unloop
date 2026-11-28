package com.scrollpill.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Using system default sans-serif and monospace as stand-ins for
// Plus Jakarta Sans / JetBrains Mono.
val JakartaSans = FontFamily.SansSerif
val JetBrainsMono = FontFamily.Monospace

// Custom text styles matching Stitch tokens
object SCType {
    val DisplayLg = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Bold,
        fontSize = 32.sp, lineHeight = 34.sp, letterSpacing = (-0.035).em
    )
    val HeadlineLg = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Bold,
        fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.03).em
    )
    val HeadlineMd = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Bold,
        fontSize = 19.sp, lineHeight = 24.sp, letterSpacing = (-0.02).em
    )
    val TitleMd = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.015).em
    )
    val BodyMd = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp
    )
    val BodySm = TextStyle(
        fontFamily = JakartaSans, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 19.sp
    )
    val LabelLg = TextStyle(
        fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em
    )
    val LabelSm = TextStyle(
        fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.08.em
    )
    val MonoMetric = TextStyle(
        fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold,
        fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.03).em
    )
    val MonoSm = TextStyle(
        fontFamily = JetBrainsMono, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.02.em
    )
}

val SCTypography = Typography(
    displayLarge = SCType.DisplayLg,
    headlineLarge = SCType.HeadlineLg,
    headlineMedium = SCType.HeadlineMd,
    titleMedium = SCType.TitleMd,
    bodyMedium = SCType.BodyMd,
    bodySmall = SCType.BodySm,
    labelLarge = SCType.LabelLg,
    labelSmall = SCType.LabelSm,
)
