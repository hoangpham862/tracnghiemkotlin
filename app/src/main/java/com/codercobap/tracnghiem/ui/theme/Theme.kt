package com.codercobap.tracnghiem.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BrandColors.ForestGreenLight,
    secondary = BrandColors.MintGreen,
    background = DarkColors.Background,
    surface = DarkColors.Surface,
    onPrimary = Color.White,
    onSecondary = DarkColors.TextPrimary,
    onBackground = DarkColors.TextPrimary,
    onSurface = DarkColors.TextPrimary,
    outline = DarkColors.TextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = BrandColors.ForestGreen,
    secondary = BrandColors.MintGreen,
    background = LightColors.Background,
    surface = LightColors.Surface,
    onPrimary = Color.White,
    onSecondary = LightColors.TextPrimary,
    onBackground = LightColors.TextPrimary,
    onSurface = LightColors.TextPrimary,
    outline = LightColors.TextSecondary
)

@Composable
fun TracnghiemTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Vô hiệu hóa dynamic để ưu tiên bộ font & mint
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) {
        CustomColors(
            activeGlow = DarkColors.ActiveGlow,
            success = SemanticColors.Success,
            error = SemanticColors.Error,
            warning = SemanticColors.Warning,
            pending = SemanticColors.Pending,
            divider = DarkColors.TextSecondary.copy(alpha = 0.2f)
        )
    } else {
        CustomColors(
            activeGlow = BrandColors.MintGreen,
            success = SemanticColors.Success,
            error = SemanticColors.Error,
            warning = SemanticColors.Warning,
            pending = SemanticColors.Pending,
            divider = LightColors.Divider
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalCustomColors provides customColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Extension property để dễ dàng truy cập custom colors
object AppTheme {
    val colors: CustomColors
        @Composable
        get() = LocalCustomColors.current
}