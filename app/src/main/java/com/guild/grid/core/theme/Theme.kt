package com.guild.grid.core.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = GuildBlue,
    onPrimary = GuildSurfaceLight,
    secondary = GuildBlueDark,
    onSecondary = GuildSurfaceLight,
    background = GuildBackgroundLight,
    onBackground = GuildTextLight,
    surface = GuildSurfaceLight,
    onSurface = GuildTextLight,
    surfaceVariant = GuildBlueSurface,
    onSurfaceVariant = GuildTextMutedLight,
    primaryContainer = GuildBlueSoft,
    onPrimaryContainer = GuildBlueDark,
    outline = GuildBorderLight,
    outlineVariant = GuildBorderSubtleLight,
    surfaceContainer = GuildSurfaceLight,
    surfaceContainerHigh = GuildBlueSurface,
    surfaceContainerHighest = GuildBlueSoft,
    error = GuildDanger,
    onError = GuildSurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = GuildBlue,
    onPrimary = GuildSurfaceLight,
    secondary = GuildBlueDark,
    onSecondary = GuildSurfaceLight,
    background = GuildBackgroundDark,
    onBackground = GuildTextDark,
    surface = GuildSurfaceDark,
    onSurface = GuildTextDark,
    surfaceVariant = GuildSurfaceDarkHigh,
    onSurfaceVariant = GuildTextMutedDark,
    primaryContainer = GuildBlueDark,
    onPrimaryContainer = GuildTextDark,
    outline = GuildBorderDark,
    outlineVariant = GuildSurfaceDarkHigh,
    surfaceContainer = GuildSurfaceDark,
    surfaceContainerHigh = GuildSurfaceDarkHigh,
    surfaceContainerHighest = GuildBorderDark,
    error = GuildDanger,
    onError = GuildSurfaceLight
)

@Composable
fun GuildGridTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GuildTypography,
        content = content
    )
}
