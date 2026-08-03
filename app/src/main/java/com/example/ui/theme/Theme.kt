package com.example.ui.theme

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
    primary = TapasyaGold,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF452B00),
    onPrimaryContainer = Color(0xFFFFDDAE),
    secondary = TapasyaOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF5A2100),
    onSecondaryContainer = Color(0xFFFFDBC8),
    tertiary = XpPurple,
    background = TwilightBackgroundDark,
    onBackground = Color(0xFFF0EAE1),
    surface = TwilightSurfaceDark,
    onSurface = Color(0xFFF0EAE1),
    surfaceVariant = TwilightCardDark,
    onSurfaceVariant = Color(0xFFCBC4B9),
    outline = TwilightBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = TapasyaAmber,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE3BA),
    onPrimaryContainer = Color(0xFF281800),
    secondary = TapasyaOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBD1),
    onSecondaryContainer = Color(0xFF381000),
    tertiary = XpPurple,
    background = TwilightBackgroundLight,
    onBackground = Color(0xFF1E1B16),
    surface = Color.White,
    onSurface = Color(0xFF1E1B16),
    surfaceVariant = Color(0xFFF3EFE9),
    onSurfaceVariant = Color(0xFF4E4A43),
    outline = Color(0xFFD3CEC6)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We disable dynamic color by default so users always get our atmospheric Tapasya luxury gold & twilight dark palette!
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

@Composable
fun TapasyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MyApplicationTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

