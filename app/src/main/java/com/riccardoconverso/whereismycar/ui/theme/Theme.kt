package com.riccardoconverso.whereismycar.ui.theme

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
    primary = GreenPrimaryDark,
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF13521B),
    onPrimaryContainer = Color(0xFF9BF6A2),
    secondary = GreenSecondaryDark,
    secondaryContainer = Color(0xFF374A37),
    onSecondaryContainer = Color(0xFFD3E8CF),
    tertiary = AmberTertiaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA5D6A7),
    onPrimaryContainer = Color(0xFF002106),
    secondary = GreenSecondary,
    secondaryContainer = Color(0xFFD7E8D0),
    onSecondaryContainer = Color(0xFF101F10),
    tertiary = AmberTertiary
)

@Composable
fun WhereIsMyCarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disponibile da Android 12, ma disattivato di default per
    // mantenere i colori del brand (coerenti con l'icona verde).
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
