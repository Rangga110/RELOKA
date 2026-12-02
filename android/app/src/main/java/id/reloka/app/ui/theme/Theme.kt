package id.reloka.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RelokaBlue = Color(0xFF2563EB)
val RelokaBlueDark = Color(0xFF1E40AF)
val RelokaAmber = Color(0xFFF59E0B)
val RelokaSlate = Color(0xFF0F172A)
val RelokaMuted = Color(0xFF64748B)
val RelokaBg = Color(0xFFF8FAFC)
val RelokaWhite = Color(0xFFFFFFFF)
val RelokaGreen = Color(0xFF10B981)
val RelokaRed = Color(0xFFE11D48)

private val RelokaLightColorScheme = lightColorScheme(
    primary = RelokaBlue,
    onPrimary = RelokaWhite,
    primaryContainer = Color(0xFFEFF6FF),
    onPrimaryContainer = RelokaBlueDark,
    secondary = RelokaAmber,
    onSecondary = RelokaSlate,
    secondaryContainer = Color(0xFFFFFBEB),
    onSecondaryContainer = Color(0xFFB45309),
    background = RelokaBg,
    onBackground = RelokaSlate,
    surface = RelokaWhite,
    onSurface = RelokaSlate,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = RelokaMuted,
    outlineVariant = Color(0xFFE2E8F0)
)

private val RelokaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = RelokaWhite,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFF93C5FD),
    secondary = RelokaAmber,
    onSecondary = RelokaSlate,
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Color(0xFFFCD34D),
    background = Color(0xFF020617),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outlineVariant = Color(0xFF334155)
)

@Composable
fun RelokaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) RelokaDarkColorScheme else RelokaLightColorScheme,
        content = content
    )
}
