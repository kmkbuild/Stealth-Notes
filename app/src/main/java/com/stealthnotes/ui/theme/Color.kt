package com.stealthnotes.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// LIGHT THEME PALETTE — warm neutral, privacy-focused
// ─────────────────────────────────────────────────────────────────────────────

// Backgrounds — very slightly warm white so pure-white cards pop off it
val LightBackground     = Color(0xFFF5F5F7)  // iOS-like cool off-white
val LightSurface        = Color(0xFFFFFFFF)  // Pure white cards
val LightSurfaceVariant = Color(0xFFEEEEF0)  // Input backgrounds, chips

// Text — clear hierarchy, WCAG AA+
val LightOnBackground     = Color(0xFF111827)  // Near-black, primary text
val LightOnSurface        = Color(0xFF111827)
val LightOnSurfaceVariant = Color(0xFF6B7280)  // Secondary text — readable grey
val LightOnSurfaceLight   = Color(0xFF9CA3AF)  // Captions/timestamps

// Primary — deep indigo-slate (calm, trustworthy, not black/blue cliché)
val LightPrimary          = Color(0xFF1D4ED8)  // Deep trustworthy blue
val LightOnPrimary        = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDBEAFE)  // Soft blue tint for containers
val LightOnPrimaryContainer = Color(0xFF1E3A8A)

// Secondary — slate teal for labels, toggles
val LightSecondary          = Color(0xFF0F766E)  // Teal — calm, secure feeling
val LightOnSecondary        = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCCFBF1)
val LightOnSecondaryContainer = Color(0xFF134E4A)

// Tertiary — warm amber (used for documents/highlights)
val LightTertiary          = Color(0xFFB45309)  // Deep amber
val LightOnTertiary        = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFEF3C7)
val LightOnTertiaryContainer = Color(0xFF78350F)

// Borders / Dividers
val LightOutline        = Color(0xFFE5E7EB)
val LightOutlineVariant = Color(0xFFF3F4F6)

// Error
val LightError          = Color(0xFFDC2626)  // Clear red, not neon
val LightOnError        = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)

// ─────────────────────────────────────────────────────────────────────────────
// DARK THEME PALETTE — true deep dark, calm & professional
// ─────────────────────────────────────────────────────────────────────────────

val DarkBackground      = Color(0xFF0D0D0F)  // True dark, slightly cool
val DarkSurface         = Color(0xFF18181B)  // Card surface — just above background
val DarkSurfaceVariant  = Color(0xFF27272A)  // Input fields, chip backgrounds

val DarkOnBackground      = Color(0xFFF4F4F5)  // Near-white primary text
val DarkOnSurface         = Color(0xFFF4F4F5)
val DarkOnSurfaceVariant  = Color(0xFFA1A1AA)  // Secondary text — zinc-400
val DarkOnSurfaceLight    = Color(0xFF71717A)  // Captions

val DarkPrimary           = Color(0xFF60A5FA)  // Sky-400 — calm, readable blue
val DarkOnPrimary         = Color(0xFF1E3A8A)
val DarkPrimaryContainer  = Color(0xFF1E3A5F)
val DarkOnPrimaryContainer = Color(0xFFBFDBFE)

val DarkSecondary         = Color(0xFF2DD4BF)  // Teal-400
val DarkOnSecondary       = Color(0xFF134E4A)
val DarkSecondaryContainer = Color(0xFF115E59)
val DarkOnSecondaryContainer = Color(0xFFCCFBF1)

val DarkTertiary          = Color(0xFFFBBF24)  // Amber-400
val DarkOnTertiary        = Color(0xFF78350F)
val DarkTertiaryContainer = Color(0xFF451A03)
val DarkOnTertiaryContainer = Color(0xFFFEF3C7)

val DarkOutline           = Color(0xFF3F3F46)
val DarkOutlineVariant    = Color(0xFF27272A)

val DarkError             = Color(0xFFF87171)  // Red-400 — visible without neon
val DarkOnError           = Color(0xFF7F1D1D)
val DarkErrorContainer    = Color(0xFF7F1D1D)

// ─────────────────────────────────────────────────────────────────────────────
// LEGACY NAMES — kept so nothing else breaks
// ─────────────────────────────────────────────────────────────────────────────
val Background     = LightBackground
val Surface        = LightSurface
val SurfaceVariant = LightSurfaceVariant
val OnSurface      = LightOnSurface
val OnSurfaceVariant = LightOnSurfaceVariant
val OnSurfaceLight = LightOnSurfaceLight
val Primary        = LightPrimary
val OnPrimary      = LightOnPrimary
val PrimaryContainer = LightPrimaryContainer
val AccentBlue     = LightPrimary
val AccentGold     = LightTertiary
val AccentGoldLight = LightTertiaryContainer
val DangerRed      = LightError
val DangerRedLight = LightErrorContainer
val CardBorder     = LightOutline
val Divider        = LightOutlineVariant
val TagBackground  = LightSurfaceVariant
val TagBorder      = LightOutline
val SuccessGreen   = Color(0xFF16A34A)
val WarningOrange  = Color(0xFFD97706)
