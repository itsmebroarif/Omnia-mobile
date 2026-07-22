package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppAccent(
    val key: String,
    val displayNameId: String,
    val displayNameEn: String,
    val displayNameJa: String,
    val primary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color
) {
    BLUE(
        key = "BLUE",
        displayNameId = "Biru Modern",
        displayNameEn = "Modern Blue",
        displayNameJa = "モダンブルー",
        primary = Color(0xFF2563EB),
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E40AF),
        secondary = Color(0xFF3B82F6),
        secondaryContainer = Color(0xFFEFF6FF)
    ),
    PURPLE(
        key = "PURPLE",
        displayNameId = "Ungu Elegan",
        displayNameEn = "Royal Purple",
        displayNameJa = "ロイヤルパープル",
        primary = Color(0xFF7C3AED),
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF5B21B6),
        secondary = Color(0xFF8B5CF6),
        secondaryContainer = Color(0xFFF5F3FF)
    ),
    TEAL(
        key = "TEAL",
        displayNameId = "Teal Segar",
        displayNameEn = "Fresh Teal",
        displayNameJa = "フレッシュティール",
        primary = Color(0xFF0D9488),
        primaryContainer = Color(0xFFCCFBF1),
        onPrimaryContainer = Color(0xFF115E59),
        secondary = Color(0xFF14B8A6),
        secondaryContainer = Color(0xFFF0FDFA)
    ),
    GREEN(
        key = "GREEN",
        displayNameId = "Hijau Zamrud",
        displayNameEn = "Emerald Green",
        displayNameJa = "エメラルドグリーン",
        primary = Color(0xFF059669),
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF065F46),
        secondary = Color(0xFF10B981),
        secondaryContainer = Color(0xFFECFDF5)
    ),
    ORANGE(
        key = "ORANGE",
        displayNameId = "Oranye Hangat",
        displayNameEn = "Warm Orange",
        displayNameJa = "ウォームオレンジ",
        primary = Color(0xFFEA580C),
        primaryContainer = Color(0xFFFFEDD5),
        onPrimaryContainer = Color(0xFF9A3412),
        secondary = Color(0xFFF97316),
        secondaryContainer = Color(0xFFFFF7ED)
    ),
    ROSE(
        key = "ROSE",
        displayNameId = "Merah Mawar",
        displayNameEn = "Rose Pink",
        displayNameJa = "ローズピンク",
        primary = Color(0xFFE11D48),
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF9F1239),
        secondary = Color(0xFFF43F5E),
        secondaryContainer = Color(0xFFFFF1F2)
    )
}
