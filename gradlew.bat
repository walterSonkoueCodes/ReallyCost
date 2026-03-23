package net.trivialapps.reallycost.ui.theme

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
    primary = Color(0xFF39D47F),
    onPrimary = Color(0xFF052113),
    primaryContainer = Color(0xFF0D3B22),
    onPrimaryContainer = Color(0xFFC7F7DB),

    secondary = Color(0xFF3EC9B7),
    onSecondary = Color(0xFF06221E),

    tertiary = RcAmber,
    onTertiary = Color(0xFF2B1A00),

    background = RcInk,
    onBackground = Color(0xFFE5FFF3),

    surface = RcSurfaceDark,
    onSurface = Color(0xFFE5FFF3),
    surfaceVariant = RcSurfaceDark2,
    onSurfaceVariant = Color(0xFFBBDCCC),

    outline = RcOutlineDark,
    error = RcRed
)

private val LightColorScheme = lightColorScheme(
    primary = RcGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF7E8),
    onPrimaryContainer = Color(0xFF083318),

    secondary = RcTeal,
    onSecondary = Color.White,

    tertiary = RcAmber,
    onTertiary = Color(0xFF2B1A00),

    background = RcBgLight,
    onBackground = Color(0xFF06110A),

    surface = RcSurfaceLight,
    onSurface = Color(0xFF06110A),
    surfaceVariant = RcSurfaceLight2,
    onSurfaceVariant = Color(0xFF22352C),

    outline = RcOutlineLight,
    error = RcRed
)

@Composable
fun ReallyCostTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
