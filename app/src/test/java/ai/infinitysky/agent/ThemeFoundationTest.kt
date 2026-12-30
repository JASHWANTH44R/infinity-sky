package ai.infinitysky.agent

import ai.infinitysky.agent.core.AgentPrefs
import ai.infinitysky.agent.ui.theme.InfinitySkyFontPresets
import ai.infinitysky.agent.ui.theme.InfinitySkyPalettes
import ai.infinitysky.agent.ui.theme.InfinitySkyShapes
import ai.infinitysky.agent.ui.theme.buildInfinitySkyTypography
import ai.infinitysky.agent.ui.theme.deriveInfinitySkyColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ThemeFoundationTest {

    @Test
    fun typographyCoversTheFullMaterial3ScaleForEveryFontPreset() {
        for (preset in InfinitySkyFontPresets) {
            val type = buildInfinitySkyTypography(preset)
            assertTrue(type.displayLarge.fontSize.value > type.displayMedium.fontSize.value)
            assertTrue(type.displayMedium.fontSize.value > type.displaySmall.fontSize.value)
            assertTrue(type.displaySmall.fontSize.value > type.headlineLarge.fontSize.value)
            assertTrue(type.headlineLarge.fontSize.value > type.headlineMedium.fontSize.value)
            assertTrue(type.headlineMedium.fontSize.value > type.headlineSmall.fontSize.value)
            assertTrue(type.headlineSmall.fontSize.value > type.titleLarge.fontSize.value)
            assertTrue(type.titleLarge.fontSize.value > type.titleMedium.fontSize.value)
            assertTrue(type.titleMedium.fontSize.value > type.titleSmall.fontSize.value)
            assertTrue(type.bodyLarge.fontSize.value > type.bodyMedium.fontSize.value)
            assertTrue(type.bodyMedium.fontSize.value > type.bodySmall.fontSize.value)
            assertTrue(type.labelLarge.fontSize.value > type.labelMedium.fontSize.value)
            assertTrue(type.labelMedium.fontSize.value >= type.labelSmall.fontSize.value)
            assertEquals(FontWeight.Normal, type.bodyLarge.fontWeight)
            assertEquals(preset.displayFamily, type.headlineMedium.fontFamily)
            assertEquals(preset.labelFamily, type.labelMedium.fontFamily)
            assertEquals(preset.bodyFamily, type.bodyMedium.fontFamily)
        }
    }

    @Test
    fun shapesProvideTheMaterial3RoundedScale() {
        assertEquals(RoundedCornerShape(8.dp), InfinitySkyShapes.extraSmall)
        assertEquals(RoundedCornerShape(12.dp), InfinitySkyShapes.small)
        assertEquals(RoundedCornerShape(18.dp), InfinitySkyShapes.medium)
        assertEquals(RoundedCornerShape(24.dp), InfinitySkyShapes.large)
        assertEquals(RoundedCornerShape(30.dp), InfinitySkyShapes.extraLarge)
    }

    @Test
    fun derivedColorSchemesFillUnspecifiedMaterial3RolesWithPaletteColors() {
        // Baseline Material 3 defaults that the palette literals do not override.
        val defaultSecondaryContainer = Color(0xFFEADDFF)
        val defaultTertiaryContainerDark = Color(0xFF4A4458)
        for (palette in InfinitySkyPalettes) {
            for (dark in listOf(false, true)) {
                val raw = if (dark) palette.dark else palette.light
                val derived = deriveInfinitySkyColorScheme(raw, dark)
                assertEquals(raw.primary, derived.primary)
                assertEquals(raw.background, derived.background)
                assertEquals(raw.surface, derived.surface)
                assertNotEquals(raw.secondaryContainer, derived.secondaryContainer)
                assertNotEquals(defaultSecondaryContainer, derived.secondaryContainer)
                assertNotEquals(raw.tertiaryContainer, derived.tertiaryContainer)
                assertNotEquals(raw.errorContainer, derived.errorContainer)
                assertNotEquals(raw.outlineVariant, derived.outlineVariant)
                assertNotEquals(raw.surfaceContainer, derived.surfaceContainer)
                assertNotEquals(raw.surfaceContainerHigh, derived.surfaceContainerHigh)
                assertNotEquals(raw.surfaceContainerHighest, derived.surfaceContainerHighest)
                assertTrue(derived.secondaryContainer != derived.surfaceContainer)
                assertTrue(derived.onSecondaryContainer != derived.secondaryContainer)
                assertTrue(derived.onTertiaryContainer != derived.tertiaryContainer)
                assertTrue(derived.onErrorContainer != derived.errorContainer)
                if (dark) {
                    assertNotEquals(defaultTertiaryContainerDark, derived.tertiaryContainer)
                }
            }
        }
    }

    @Test
    fun systemBarContrastFollowsResolvedThemeContrast() {
        // Sanity check the luminance rule used by the theme's system-bar icon effect.
        fun isDark(color: Color) = color.luminance() < 0.5f
        for (palette in InfinitySkyPalettes) {
            assertTrue(isDark(palette.dark.background))
            assertTrue(!isDark(palette.light.background))
        }
    }

    @Test
    fun themePreferencePersistsSystemLightAndDark() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        AgentPrefs.setThemePreference(context, "dark")
        assertEquals("dark", AgentPrefs.getThemePreference(context))
        AgentPrefs.setThemePreference(context, "light")
        assertEquals("light", AgentPrefs.getThemePreference(context))
        AgentPrefs.setThemePreference(context, "SYSTEM")
        assertEquals("system", AgentPrefs.getThemePreference(context))
        AgentPrefs.setThemePreference(context, "  Dark ")
        assertEquals("dark", AgentPrefs.getThemePreference(context))
        AgentPrefs.setThemePreference(context, "unsupported-value")
        assertEquals("system", AgentPrefs.getThemePreference(context))
    }
}
