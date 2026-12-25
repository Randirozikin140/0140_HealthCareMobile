package com.example.healthcaremobile.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// Palet Clean Healthcare — Emerald / Teal-Mint
// Mengikuti gaya visual referensi (tenang, bersih, terpercaya)
// ============================================================
val EmeraldPrimary = Color(0xFF168F79)
val EmeraldBright = Color(0xFF1AA68C)
val EmeraldDark = Color(0xFF0E6B5A)
val EmeraldDeep = Color(0xFF0B5346)

val SoftMint = Color(0xFFE6F4F0)
val MintContainer = Color(0xFFD2ECE5)
val MintHighlight = Color(0xFFF0F9F6)

val ScreenBackground = Color(0xFFF7FAFA)
val CardSurface = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFE5ECEA)
val DividerSoft = Color(0xFFEDF2F1)

val InkPrimary = Color(0xFF112420)
val InkSecondary = Color(0xFF5B6E6A)
val InkTertiary = Color(0xFF8A9C98)

// Semantic & Status Colors (soft background + high-contrast text)
val StatusPendingBg = Color(0xFFFFF3DB)
val StatusPendingText = Color(0xFFB4690E)

val StatusConfirmedBg = Color(0xFFE6F4F0)
val StatusConfirmedText = Color(0xFF11705E)

val StatusDoneBg = Color(0xFFE3F5EA)
val StatusDoneText = Color(0xFF1B7A43)

val StatusCancelledBg = Color(0xFFFDEAEA)
val StatusCancelledText = Color(0xFFC03232)

// Accents
val RatingGold = Color(0xFFF5A623)
val DangerRed = Color(0xFFC63636)
val DangerBg = Color(0xFFFDECEC)
val DangerText = Color(0xFF7E1D1D)
val InfoBlueBg = Color(0xFFE8F3FA)
val InfoBlueText = Color(0xFF0E628E)

// Shimmer Loading
val ShimmerBase = Color(0xFFE8EFED)
val ShimmerHighlight = Color(0xFFF5F9F8)

// Alias kompatibilitas bila diperlukan komponen lama
val Biru = EmeraldPrimary
val BiruTegas = EmeraldDark
val BiruMuda = SoftMint
val TintBiru = MintHighlight
val LatarSejuk = ScreenBackground
val NavyTeks = InkPrimary
val AbuTeks = InkSecondary
val GarisSoft = CardBorder
val HijauSukses = StatusDoneText
val MerahBahaya = DangerRed
val KuningPeringatan = StatusPendingText
