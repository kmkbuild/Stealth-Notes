package com.stealthnotes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Using system SansSerif (maps to Roboto on Android) — clean, legible, no cert issues
val Inter = FontFamily.SansSerif

/**
 * TYPOGRAPHY HIERARCHY
 *
 * displayLarge    — Hero / Onboarding (rare)
 * displayMedium   — —
 * headlineLarge   — Screen title (used once per screen, e.g. "Private Vault")
 * headlineSmall   — Section grouping title
 * titleLarge      — Dialog title / Large card title
 * titleMedium     — Card title / Top app bar title          ← most used
 * titleSmall      — Sub-section label / Drawer item
 * bodyLarge       — Primary body content (note editor)
 * bodyMedium      — Note preview / Document description
 * bodySmall       — Supporting text, card subtitle
 * labelLarge      — Buttons / Tabs
 * labelMedium     — Section labels (uppercase), chip text
 * labelSmall      — Timestamps / Captions / Badges
 */
val Typography = Typography(
    // ── Display ────────────────────────────────────────────────────
    displayLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    ),

    // ── Headlines ──────────────────────────────────────────────────
    // headlineLarge → Screen hero title ("Private Vault", "Hidden Gallery")
    headlineLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    // headlineMedium → Section heading inside a screen
    headlineMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    // headlineSmall → Less prominent section heading
    headlineSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),

    // ── Titles ─────────────────────────────────────────────────────
    // titleLarge → Dialog title, large card heading
    titleLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    // titleMedium → Card title, TopAppBar title  ← primary title style
    titleMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    // titleSmall → Sub-section label, settings row label
    titleSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),

    // ── Body ───────────────────────────────────────────────────────
    // bodyLarge → Note editor primary text, reading text
    bodyLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    // bodyMedium → Card preview text, descriptions
    bodyMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    // bodySmall → Supporting text below main content
    bodySmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),

    // ── Labels ─────────────────────────────────────────────────────
    // labelLarge → Buttons, tab labels
    labelLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    // labelMedium → Section labels (often uppercase), chips
    labelMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    // labelSmall → Timestamps, captions, badge text
    labelSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)
