package com.example.model

enum class SpeedPreset(val label: String, val multiplier: Float) {
    NORMAL("Normal", 1.0f),
    FAST("Fast", 1.5f),
    VERY_FAST("Very Fast", 2.25f),
    CUSTOM("Custom", 1.0f);

    companion object {
        fun fromMultiplier(value: Float): SpeedPreset {
            return when {
                kotlin.math.abs(value - NORMAL.multiplier) < 0.03f -> NORMAL
                kotlin.math.abs(value - FAST.multiplier) < 0.03f -> FAST
                kotlin.math.abs(value - VERY_FAST.multiplier) < 0.03f -> VERY_FAST
                else -> CUSTOM
            }
        }
    }
}

enum class PanelSize(val label: String, val widthDp: Int, val maxHeightDp: Int) {
    COMPACT("Compact", 252, 340),
    MEDIUM("Medium", 296, 390),
    LARGE("Large", 336, 430)
}

enum class PonyXThemeMode(
    val displayName: String,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val accentHex: Long,
    val secondaryAccentHex: Long
) {
    NEON_VOID(
        displayName = "Neon Void",
        backgroundHex = 0xFF100D1D,
        surfaceHex = 0xFF1B1530,
        accentHex = 0xFFA855F7,
        secondaryAccentHex = 0xFFC084FC
    ),
    CYBER_AMETHYST(
        displayName = "Cyber Amethyst",
        backgroundHex = 0xFF140B24,
        surfaceHex = 0xFF23133D,
        accentHex = 0xFFD946EF,
        secondaryAccentHex = 0xFFF0ABFC
    ),
    MIDNIGHT_IRIS(
        displayName = "Midnight Iris",
        backgroundHex = 0xFF0B1021,
        surfaceHex = 0xFF151E3A,
        accentHex = 0xFF818CF8,
        secondaryAccentHex = 0xFFA5B4FC
    )
}

data class EspTarget(
    val id: String,
    val nickname: String,
    val alias: String = "",
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class PonyXSettings(
    val overlayEnabled: Boolean = false,
    val panelOpacity: Float = 0.90f,
    val panelSize: PanelSize = PanelSize.MEDIUM,
    val themeMode: PonyXThemeMode = PonyXThemeMode.NEON_VOID,
    val speedMultiplier: Float = SpeedPreset.NORMAL.multiplier,
    val speedPreset: SpeedPreset = SpeedPreset.NORMAL,
    val espEnabled: Boolean = false,
    val espTargets: List<EspTarget> = emptyList()
)
