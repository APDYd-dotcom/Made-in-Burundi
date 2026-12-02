package bi.vovota.mib.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = BurundiGreenPrimary,
    onPrimary = SurfaceLight,
    primaryContainer = BurundiGreenLight,
    onPrimaryContainer = BurundiGreenDark,
    secondary = BurundiRedAccent,
    onSecondary = SurfaceLight,
    secondaryContainer = BurundiRedDark,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = ErrorRed,
    onError = SurfaceLight
)

@Composable
fun MibTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
