package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = OrangeMain,
    onPrimary = PureWhite,
    primaryContainer = CharcoalGrey,
    onPrimaryContainer = OrangeBgLight,
    secondary = OrangeCoral,
    onSecondary = CharcoalDark,
    background = CharcoalDark,
    onBackground = PureWhite,
    surface = CharcoalGrey,
    onSurface = PureWhite,
    surfaceVariant = CharcoalDark,
    onSurfaceVariant = SoftGreyBg,
    outline = SlateGray,
    error = ErrorColor
)

private val LightColorScheme = lightColorScheme(
    primary = OrangeMain,
    onPrimary = PureWhite,
    primaryContainer = OrangeBgLight,
    onPrimaryContainer = OrangeMain,
    secondary = CharcoalGrey,
    onSecondary = PureWhite,
    background = SoftGreyBg,
    onBackground = CharcoalDark,
    surface = PureWhite,
    onSurface = CharcoalDark,
    surfaceVariant = SoftGreyBg,
    onSurfaceVariant = SlateGray,
    outline = SlateGray,
    error = ErrorColor
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamicColor to enforce Naranja X brand orange colors consistently!
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
