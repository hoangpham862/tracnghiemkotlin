package com.codercobap.tracnghiem.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CustomColors(
    val activeGlow: Color,
    val success: Color,
    val error: Color,
    val warning: Color,
    val pending: Color,
    val divider: Color
)

val LocalCustomColors = staticCompositionLocalOf {
    CustomColors(
        activeGlow = Color.Unspecified,
        success = Color.Unspecified,
        error = Color.Unspecified,
        warning = Color.Unspecified,
        pending = Color.Unspecified,
        divider = Color.Unspecified
    )
}
