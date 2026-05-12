package com.example.arogyasahaya.ui.theme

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

private val HighContrastColorScheme = lightColorScheme(
    primary = PrimaryHC,
    onPrimary = OnPrimaryHC,
    primaryContainer = PrimaryContainerHC,
    onPrimaryContainer = OnPrimaryContainerHC,
    secondary = SecondaryHC,
    onSecondary = OnSecondaryHC,
    secondaryContainer = SecondaryContainerHC,
    onSecondaryContainer = OnSecondaryContainerHC,
    background = BackgroundHC,
    onBackground = OnBackgroundHC,
    surface = SurfaceHC,
    onSurface = OnSurfaceHC,
    surfaceVariant = SurfaceVariantHC,
    onSurfaceVariant = OnSurfaceVariantHC,
    error = ErrorHC,
    onError = OnErrorHC,
    errorContainer = ErrorContainerHC,
    onErrorContainer = OnErrorContainerHC,
    outline = Color(0xFF000000), // Pure Black outline for high visibility
    outlineVariant = Color(0xFF333333)
)

private val DarkHighContrastColorScheme = darkColorScheme(
    primary = Purple80, // Keeping original for dark mode if needed, but the focus is accessibility
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF121212),
    surface = Color(0xFF121212),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun ArogyaSahayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Forcing high contrast for accessibility
    content: @Composable () -> Unit
) {
    // We prioritize high contrast for elderly accessibility as requested
    val colorScheme = if (darkTheme) {
        // You could define a high-contrast dark theme here too
        HighContrastColorScheme 
    } else {
        HighContrastColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
