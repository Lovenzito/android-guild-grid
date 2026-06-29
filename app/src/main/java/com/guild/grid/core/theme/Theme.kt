package com.guild.grid.core.theme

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
    onPrimary = GuildTextOnAccent,
    secondary = GuildBlueDark,
    onSecondary = GuildTextOnAccent,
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
    surfaceContainerHigh = GuildSurfaceLightHigh,
    surfaceContainerHighest = GuildBlueSurface,
    error = GuildDanger,
    onError = GuildTextOnAccent
)

private val DarkColorScheme = darkColorScheme(
    primary = GuildBlue,
    onPrimary = GuildTextOnAccent,
    secondary = GuildBlueDark,
    onSecondary = GuildTextOnAccent,
    background = GuildBackgroundDark,
    onBackground = GuildTextDark,
    surface = GuildSurfaceDark,
    onSurface = GuildTextDark,
    surfaceVariant = GuildBlueSurfaceDark,
    onSurfaceVariant = GuildTextMutedDark,
    primaryContainer = GuildBlueSoftDark,
    onPrimaryContainer = GuildTextDark,
    outline = GuildBorderDark,
    outlineVariant = GuildBorderSubtleDark,
    surfaceContainer = GuildBlueSurfaceDark,
    surfaceContainerHigh = GuildSurfaceDarkHigh,
    surfaceContainerHighest = GuildBorderDark,
    error = GuildDanger,
    onError = GuildTextOnAccent
)

@Composable
fun GuildGridTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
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
