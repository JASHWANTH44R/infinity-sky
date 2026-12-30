package ai.infinitysky.agent.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import ai.infinitysky.agent.R
import ai.infinitysky.agent.ui.WingedVisorPaletteSpec

// Legacy semantic tokens kept public for status badges & controls
val SoftGreen = Color(0xFF0F766E)
val WarmAmber = Color(0xFFD97706)
val SoftCoral = Color(0xFFDC2626)

data class InfinitySkyPaletteSpec(
    val id: String,
    val label: String,
    val swatchHex: Long,
    val glassTopRgb: Triple<Int, Int, Int>,
    val glassMidRgb: Triple<Int, Int, Int>,
    val glassBotRgb: Triple<Int, Int, Int>,
    val glassRimAccentRgb: Triple<Int, Int, Int>,
    val light: ColorScheme,
    val dark: ColorScheme
)

data class InfinitySkyFontSpec(
    val id: String,
    val label: String,
    val displayFamily: FontFamily,
    val labelFamily: FontFamily,
    val bodyFamily: FontFamily
)

// Curated Unicode-safe fonts copied from the user's font library (zero legacy KrutiDev/Aakriti!)
val ManropeDisplayFamily = FontFamily(
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.ExtraBold)
)

val ManropeLabelFamily = FontFamily(
    Font(R.font.manrope_semibold, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold)
)

val MontserratDisplayFamily = FontFamily(
    Font(R.font.montserrat_bold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display_bold, FontWeight.SemiBold),
    Font(R.font.playfair_display_bold, FontWeight.Bold)
)

val NotoSerifBodyFamily = FontFamily(
    Font(R.font.noto_serif_regular, FontWeight.Normal),
    Font(R.font.noto_serif_regular, FontWeight.Medium),
    Font(R.font.playfair_display_bold, FontWeight.Bold)
)

val SpaceMonoLabelFamily = FontFamily(
    Font(R.font.space_mono_bold, FontWeight.Medium),
    Font(R.font.space_mono_bold, FontWeight.SemiBold),
    Font(R.font.space_mono_bold, FontWeight.Bold)
)

val CleanSansBodyFamily = FontFamily.SansSerif

val InfinitySkyFontPresets: List<InfinitySkyFontSpec> = listOf(
    InfinitySkyFontSpec(
        id = "modern",
        label = "Clean",
        displayFamily = ManropeDisplayFamily,
        labelFamily = ManropeLabelFamily,
        bodyFamily = CleanSansBodyFamily
    ),
    InfinitySkyFontSpec(
        id = "editorial",
        label = "Editorial",
        displayFamily = PlayfairDisplayFamily,
        labelFamily = ManropeLabelFamily,
        bodyFamily = NotoSerifBodyFamily
    ),
    InfinitySkyFontSpec(
        id = "studio",
        label = "Studio",
        displayFamily = MontserratDisplayFamily,
        labelFamily = ManropeLabelFamily,
        bodyFamily = CleanSansBodyFamily
    ),
    InfinitySkyFontSpec(
        id = "hud",
        label = "HUD",
        displayFamily = ManropeDisplayFamily,
        labelFamily = SpaceMonoLabelFamily,
        bodyFamily = CleanSansBodyFamily
    )
)

val InfinitySkyPalettes: List<InfinitySkyPaletteSpec> = listOf(
    WingedVisorPaletteSpec,
    InfinitySkyPaletteSpec(
        id = "cobalt",
        label = "Cobalt",
        swatchHex = 0xFF0071E3,
        glassTopRgb = Triple(15, 23, 42),
        glassMidRgb = Triple(11, 18, 34),
        glassBotRgb = Triple(15, 23, 40),
        glassRimAccentRgb = Triple(147, 197, 253),
        light = lightColorScheme(
            primary = Color(0xFF0071E3),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDBEAFE),
            onPrimaryContainer = Color(0xFF1E3A8A),
            secondary = Color(0xFF6E6E73),
            onSecondary = Color(0xFFFFFFFF),
            tertiary = Color(0xFF7C3AED),
            background = Color(0xFFF5F5F7),
            onBackground = Color(0xFF1D1D1F),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1D1D1F),
            surfaceVariant = Color(0xFFEBEBF0),
            onSurfaceVariant = Color(0xFF6E6E73),
            outline = Color(0xFFD2D2D7),
            error = Color(0xFFDC2626)
        ),
        dark = darkColorScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF0A1938),
            primaryContainer = Color(0xFF172554),
            onPrimaryContainer = Color(0xFFDBEAFE),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            tertiary = Color(0xFFC4B5FD),
            background = Color(0xFF090D16),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF111827),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155),
            error = Color(0xFFF87171)
        )
    ),
    InfinitySkyPaletteSpec(
        id = "jade",
        label = "Jade",
        swatchHex = 0xFF0F766E,
        glassTopRgb = Triple(14, 24, 30),
        glassMidRgb = Triple(10, 19, 24),
        glassBotRgb = Triple(14, 23, 29),
        glassRimAccentRgb = Triple(94, 234, 212),
        light = lightColorScheme(
            primary = Color(0xFF0F766E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFCCFBF1),
            onPrimaryContainer = Color(0xFF115E59),
            secondary = Color(0xFF4B5563),
            onSecondary = Color(0xFFFFFFFF),
            tertiary = Color(0xFF0369A1),
            background = Color(0xFFF5F8F7),
            onBackground = Color(0xFF111827),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111827),
            surfaceVariant = Color(0xFFE6EFEC),
            onSurfaceVariant = Color(0xFF4B5563),
            outline = Color(0xFFCBD7D3),
            error = Color(0xFFDC2626)
        ),
        dark = darkColorScheme(
            primary = Color(0xFF2DD4BF),
            onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF113230),
            onPrimaryContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFF9CA3AF),
            onSecondary = Color(0xFF111827),
            tertiary = Color(0xFF7DD3FC),
            background = Color(0xFF0B0F14),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF131922),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E2730),
            onSurfaceVariant = Color(0xFF9CA3AF),
            outline = Color(0xFF33404A),
            error = Color(0xFFF87171)
        )
    ),
    InfinitySkyPaletteSpec(
        id = "paper",
        label = "Paper",
        swatchHex = 0xFFB45309,
        glassTopRgb = Triple(28, 24, 20),
        glassMidRgb = Triple(22, 18, 15),
        glassBotRgb = Triple(26, 22, 18),
        glassRimAccentRgb = Triple(252, 211, 77),
        light = lightColorScheme(
            primary = Color(0xFFB45309),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFEF3C7),
            onPrimaryContainer = Color(0xFF78350F),
            secondary = Color(0xFF57534E),
            onSecondary = Color(0xFFFFFFFF),
            tertiary = Color(0xFF9A3412),
            background = Color(0xFFFAF8F4),
            onBackground = Color(0xFF1C1917),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1C1917),
            surfaceVariant = Color(0xFFF0EBE3),
            onSurfaceVariant = Color(0xFF57534E),
            outline = Color(0xFFD6CFC4),
            error = Color(0xFFB91C1C)
        ),
        dark = darkColorScheme(
            primary = Color(0xFFF59E0B),
            onPrimary = Color(0xFF2D1602),
            primaryContainer = Color(0xFF3B2609),
            onPrimaryContainer = Color(0xFFFEF3C7),
            secondary = Color(0xFFA8A29E),
            onSecondary = Color(0xFF1C1917),
            tertiary = Color(0xFFFDBA74),
            background = Color(0xFF141210),
            onBackground = Color(0xFFFAFAF9),
            surface = Color(0xFF1F1B18),
            onSurface = Color(0xFFFAFAF9),
            surfaceVariant = Color(0xFF2B2521),
            onSurfaceVariant = Color(0xFFA8A29E),
            outline = Color(0xFF443C35),
            error = Color(0xFFF87171)
        )
    ),
    InfinitySkyPaletteSpec(
        id = "slate",
        label = "Slate",
        swatchHex = 0xFF4F46E5,
        glassTopRgb = Triple(20, 20, 28),
        glassMidRgb = Triple(15, 15, 22),
        glassBotRgb = Triple(19, 19, 27),
        glassRimAccentRgb = Triple(199, 210, 254),
        light = lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF312E81),
            secondary = Color(0xFF52525B),
            onSecondary = Color(0xFFFFFFFF),
            tertiary = Color(0xFF0F766E),
            background = Color(0xFFF4F4F6),
            onBackground = Color(0xFF18181B),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF18181B),
            surfaceVariant = Color(0xFFE8E8EE),
            onSurfaceVariant = Color(0xFF52525B),
            outline = Color(0xFFD4D4DC),
            error = Color(0xFFDC2626)
        ),
        dark = darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF151238),
            primaryContainer = Color(0xFF1E1B4B),
            onPrimaryContainer = Color(0xFFE0E7FF),
            secondary = Color(0xFFA1A1AA),
            onSecondary = Color(0xFF18181B),
            tertiary = Color(0xFF5EEAD4),
            background = Color(0xFF0A0A0E),
            onBackground = Color(0xFFF4F4F5),
            surface = Color(0xFF14141A),
            onSurface = Color(0xFFF4F4F5),
            surfaceVariant = Color(0xFF22222B),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF343442),
            error = Color(0xFFF87171)
        )
    )
)

fun resolveInfinitySkyPalette(paletteId: String): InfinitySkyPaletteSpec =
    InfinitySkyPalettes.firstOrNull { it.id == paletteId.trim().lowercase() } ?: InfinitySkyPalettes.first()

fun resolveInfinitySkyFontSpec(presetId: String): InfinitySkyFontSpec =
    InfinitySkyFontPresets.firstOrNull { it.id == presetId.trim().lowercase() } ?: InfinitySkyFontPresets.first()

internal fun buildInfinitySkyTypography(spec: InfinitySkyFontSpec): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.8).sp
    ),
    displayMedium = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.6).sp
    ),
    displaySmall = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 31.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.45).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 29.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.35).sp
    ),
    titleLarge = TextStyle(
        fontFamily = spec.displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = spec.labelFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = if (spec.id == "hud") 0.1.sp else (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = spec.labelFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = spec.bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = spec.bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.5.sp
    ),
    bodySmall = TextStyle(
        fontFamily = spec.bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = spec.labelFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = spec.labelFamily,
        fontWeight = FontWeight.Medium,
        fontSize = if (spec.id == "hud") 11.sp else 12.sp,
        lineHeight = 16.sp,
        letterSpacing = if (spec.id == "hud") 0.4.sp else 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = spec.labelFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = if (spec.id == "hud") 0.5.sp else 0.1.sp
    )
)

/** Material 3 shape scale shared by every component so cards, sheets and fields feel consistent. */
val InfinitySkyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

/**
 * Fills the Material 3 surface-container, container and inverse roles that the palette
 * literals above do not spell out. Without this, components such as ModalBottomSheet,
 * NavigationBar, dialogs and chips silently fall back to the baseline purple scheme.
 */
internal fun deriveInfinitySkyColorScheme(scheme: ColorScheme, dark: Boolean): ColorScheme {
    val containerLowest = if (dark) scheme.background else scheme.surface
    val containerLow = if (dark) scheme.surface else lerp(scheme.background, scheme.surface, 0.55f)
    val container = if (dark) lerp(scheme.surface, scheme.surfaceVariant, 0.35f)
    else lerp(scheme.background, scheme.surfaceVariant, 0.5f)
    val containerHigh = if (dark) lerp(scheme.surface, scheme.surfaceVariant, 0.68f) else scheme.surfaceVariant
    val containerHighest = if (dark) scheme.surfaceVariant else lerp(scheme.surfaceVariant, scheme.outline, 0.32f)
    val secondaryContainer = if (dark) lerp(scheme.surfaceVariant, scheme.secondary, 0.30f)
    else lerp(scheme.secondary, scheme.surface, 0.84f)
    val onSecondaryContainer = if (dark) lerp(scheme.secondary, scheme.onSurface, 0.78f)
    else lerp(scheme.secondary, scheme.onSurface, 0.35f)
    val tertiaryContainer = if (dark) lerp(scheme.surfaceVariant, scheme.tertiary, 0.32f)
    else lerp(scheme.tertiary, scheme.surface, 0.84f)
    val onTertiaryContainer = if (dark) lerp(scheme.tertiary, scheme.onSurface, 0.76f)
    else lerp(scheme.tertiary, scheme.onSurface, 0.34f)
    val errorContainer = lerp(scheme.error, scheme.surface, if (dark) 0.78f else 0.86f)
    val onErrorContainer = if (dark) lerp(scheme.error, scheme.onSurface, 0.55f)
    else lerp(scheme.error, scheme.onSurface, 0.35f)
    return scheme.copy(
        surfaceDim = if (dark) scheme.background else lerp(scheme.surface, scheme.background, 0.28f),
        surfaceBright = if (dark) lerp(scheme.surface, scheme.onSurface, 0.10f) else scheme.surface,
        surfaceContainerLowest = containerLowest,
        surfaceContainerLow = containerLow,
        surfaceContainer = container,
        surfaceContainerHigh = containerHigh,
        surfaceContainerHighest = containerHighest,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        onTertiary = if (dark) scheme.background else Color.White,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        onError = if (dark) Color(0xFF3B0A0A) else Color.White,
        outlineVariant = lerp(scheme.outline, scheme.surface, 0.55f),
        inverseSurface = scheme.onSurface,
        inverseOnSurface = if (dark) scheme.background else scheme.surface,
        inversePrimary = scheme.primary,
        scrim = Color.Black
    )
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun Modifier.pressBounce(
    enabled: Boolean = true,
    debounceMs: Long = 200L,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    var lastTapMs by remember { mutableLongStateOf(0L) }

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "press_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null
        ) {
            val now = System.currentTimeMillis()
            if (now - lastTapMs >= debounceMs) {
                lastTapMs = now
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        }
}

@Composable
fun InfinitySkyTheme(
    themePreference: String = "system",
    paletteId: String = "winged_visor",
    fontPresetId: String = "modern",
    darkTheme: Boolean = when (themePreference) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    },
    content: @Composable () -> Unit
) {
    val palette = remember(paletteId) { resolveInfinitySkyPalette(paletteId) }
    val fontSpec = remember(fontPresetId) { resolveInfinitySkyFontSpec(fontPresetId) }
    val typography = remember(fontSpec) { buildInfinitySkyTypography(fontSpec) }
    val colorScheme = remember(palette, darkTheme) {
        deriveInfinitySkyColorScheme(if (darkTheme) palette.dark else palette.light, darkTheme)
    }

    // Keep status/navigation bar icons readable when the in-app theme differs from the system theme.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = InfinitySkyShapes,
        content = content
    )
}
