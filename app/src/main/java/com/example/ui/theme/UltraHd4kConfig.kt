package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Global 4K Ultra-HD configuration provided across the entire Bharat Calendar Compose tree.
 * Controls:
 * - Adaptive 4K / Ultra-Wide multi-pane thresholds (>= 1000.dp) and spacious max content widths
 * - High-precision bitmap filtering ([FilterQuality.High]) across artwork & greeting card canvases
 * - Default 4K Ultra-HD image synthesis & 3840px+ canvas output rendering
 */
@Immutable
data class UltraHd4kConfig(
    val enabled: Boolean = true,
    val is4kViewport: Boolean = false,
    val isExpandedScreen: Boolean = false,
    val targetLongEdgePx: Int = DEFAULT_4K_LONG_EDGE_PX
) {
    val filterQuality: FilterQuality
        get() = if (enabled) FilterQuality.High else FilterQuality.Medium

    val maxContentWidth: Dp
        get() = when {
            is4kViewport -> 1560.dp
            isExpandedScreen -> 1120.dp
            else -> 760.dp
        }

    val badgeLabel: String
        get() = if (enabled) "4K UHD" else "HD"

    val horizontalPadding: Dp
        get() = if (is4kViewport) 24.dp else 16.dp

    companion object {
        const val DEFAULT_4K_LONG_EDGE_PX = 3840
        const val MAX_SAFE_TEXTURE_DIM_PX = 4096
        const val VIEWPORT_4K_THRESHOLD_DP = 1000
    }
}

val LocalUltraHd4kConfig = compositionLocalOf { UltraHd4kConfig() }
