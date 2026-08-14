package com.ele.eveswaggerinterface.ui.theme

import android.app.Activity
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
    primary = EsiNeonCyan,
    secondary = EsiGold,
    tertiary = EsiNebulaBlue,
    background = EsiDeepSpace,
    surface = EsiNebulaBlue,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

// To ensure the "Cool" EVE look, we make the Light scheme also dark-based 
// but with slightly different surface tones, or we just force Dark.
private val SpaceColorScheme = darkColorScheme(
    primary = EsiNeonCyan,
    secondary = EsiGold,
    tertiary = Color(0xFF232F3E),
    background = EsiDeepSpace,
    surface = Color(0xFF1A222C),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color(0xFFE0E0E0)
)

@Composable
fun EVESwaggerInterfaceTheme(
    darkTheme: Boolean = true, // Force dark theme for the "Cool" space look
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SpaceColorScheme else SpaceColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
