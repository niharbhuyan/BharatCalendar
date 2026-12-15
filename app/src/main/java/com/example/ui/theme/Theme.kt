package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppPaletteStyle(val label: String, val subtitle: String) {
    ROYAL_INDIGO_GOLD("Royal Indigo & Gold", "Matches official Bharat Calendar crest"),
    HERITAGE_SINDOOR("Heritage Sindoor", "Classic vermilion, marigold & parchment")
}

enum class AppDarkModeMode(val label: String, val subtitle: String) {
    AUTO_SOLAR("Auto Solar", "Shifts automatically at local sunrise & sunset"),
    SYSTEM("System", "Follows device light/dark mode"),
    LIGHT("Light", "Always bright daytime parchment"),
    DARK("Dark", "Always serene celestial night")
}

data class AppThemePreferences(
    val palette: AppPaletteStyle = AppPaletteStyle.ROYAL_INDIGO_GOLD,
    val darkMode: AppDarkModeMode = AppDarkModeMode.SYSTEM,
    val hapticsEnabled: Boolean = true
)

object ThemePreferenceStore {
    private const val PREFS_NAME = "bharat_calendar_theme_prefs"
    private const val KEY_PALETTE = "palette_style"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_HAPTICS = "haptics_enabled"

    private val _state = MutableStateFlow(AppThemePreferences())
    val state: StateFlow<AppThemePreferences> = _state.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val palette = runCatching {
                val raw = prefs.getString(KEY_PALETTE, null) ?: AppPaletteStyle.ROYAL_INDIGO_GOLD.name
                AppPaletteStyle.valueOf(raw)
            }.getOrDefault(AppPaletteStyle.ROYAL_INDIGO_GOLD)
            val darkMode = runCatching {
                val raw = prefs.getString(KEY_DARK_MODE, null) ?: AppDarkModeMode.SYSTEM.name
                AppDarkModeMode.valueOf(raw)
            }.getOrDefault(AppDarkModeMode.SYSTEM)
            val haptics = prefs.getBoolean(KEY_HAPTICS, true)
            _state.value = AppThemePreferences(palette = palette, darkMode = darkMode, hapticsEnabled = haptics)
            loaded = true
        }
    }

    fun selectPalette(context: Context, palette: AppPaletteStyle) {
        ensureLoaded(context)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PALETTE, palette.name).apply()
        _state.update { it.copy(palette = palette) }
    }

    fun selectDarkMode(context: Context, mode: AppDarkModeMode) {
        ensureLoaded(context)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_DARK_MODE, mode.name).apply()
        _state.update { it.copy(darkMode = mode) }
    }

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        ensureLoaded(context)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _state.update { it.copy(hapticsEnabled = enabled) }
    }
}

private val RoyalIndigoLightColorScheme = lightColorScheme(
    primary = RoyalIndigoPrimary,
    onPrimary = RoyalIndigoOnPrimary,
    primaryContainer = RoyalIndigoPrimaryContainer,
    onPrimaryContainer = RoyalIndigoOnPrimaryContainer,
    secondary = ImperialGoldSecondary,
    onSecondary = ImperialGoldOnSecondary,
    secondaryContainer = ImperialGoldSecondaryContainer,
    onSecondaryContainer = ImperialGoldOnSecondaryContainer,
    tertiary = SacredSaffronTertiary,
    onTertiary = SacredSaffronOnTertiary,
    tertiaryContainer = SacredSaffronTertiaryContainer,
    onTertiaryContainer = SacredSaffronOnTertiaryContainer,
    background = IvoryCelestialBackground,
    onBackground = CelestialInk,
    surface = IvoryCelestialSurface,
    onSurface = CelestialInk,
    surfaceVariant = IvoryCelestialSurfaceVariant,
    onSurfaceVariant = CelestialSlateVariant,
    surfaceContainerLowest = IvoryContainerLowest,
    surfaceContainerLow = IvoryContainerLow,
    surfaceContainer = IvoryContainer,
    surfaceContainerHigh = IvoryContainerHigh,
    surfaceContainerHighest = IvoryContainerHighest,
    outline = CelestialOutline,
    outlineVariant = CelestialOutlineVariant
)

private val RoyalIndigoDarkColorScheme = darkColorScheme(
    primary = DarkRoyalIndigoPrimary,
    onPrimary = DarkRoyalIndigoOnPrimary,
    primaryContainer = DarkRoyalIndigoPrimaryContainer,
    onPrimaryContainer = DarkRoyalIndigoOnPrimaryContainer,
    secondary = DarkImperialGoldSecondary,
    onSecondary = DarkImperialGoldOnSecondary,
    secondaryContainer = DarkImperialGoldSecondaryContainer,
    onSecondaryContainer = DarkImperialGoldOnSecondaryContainer,
    tertiary = DarkSacredSaffronTertiary,
    onTertiary = DarkSacredSaffronOnTertiary,
    tertiaryContainer = DarkSacredSaffronTertiaryContainer,
    onTertiaryContainer = DarkSacredSaffronOnTertiaryContainer,
    background = MidnightIndigoBackground,
    onBackground = MidnightIndigoOnBackground,
    surface = MidnightIndigoSurface,
    onSurface = MidnightIndigoOnBackground,
    surfaceVariant = MidnightIndigoSurfaceVariant,
    onSurfaceVariant = MidnightIndigoOnSurfaceVariant,
    surfaceContainerLowest = MidnightContainerLowest,
    surfaceContainerLow = MidnightContainerLow,
    surfaceContainer = MidnightContainer,
    surfaceContainerHigh = MidnightContainerHigh,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineVariant
)

private val BharatLightColorScheme = lightColorScheme(
    primary = SindoorPrimary,
    onPrimary = SindoorOnPrimary,
    primaryContainer = SindoorPrimaryContainer,
    onPrimaryContainer = SindoorOnPrimaryContainer,
    secondary = MarigoldSecondary,
    onSecondary = MarigoldOnSecondary,
    secondaryContainer = MarigoldSecondaryContainer,
    onSecondaryContainer = MarigoldOnSecondaryContainer,
    tertiary = PeacockTertiary,
    onTertiary = PeacockOnTertiary,
    tertiaryContainer = PeacockTertiaryContainer,
    onTertiaryContainer = PeacockOnTertiaryContainer,
    background = ParchmentBackground,
    onBackground = SandalwoodInk,
    surface = ParchmentSurface,
    onSurface = SandalwoodInk,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = WarmStoneOnSurfaceVariant,
    surfaceContainerLowest = ParchmentSurfaceContainerLowest,
    surfaceContainerLow = ParchmentSurfaceContainerLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceContainerHigh,
    surfaceContainerHighest = ParchmentSurfaceContainerHighest,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val BharatDarkColorScheme = darkColorScheme(
    primary = DarkSindoorPrimary,
    onPrimary = DarkSindoorOnPrimary,
    primaryContainer = DarkSindoorPrimaryContainer,
    onPrimaryContainer = DarkSindoorOnPrimaryContainer,
    secondary = DarkMarigoldSecondary,
    onSecondary = DarkMarigoldOnSecondary,
    secondaryContainer = DarkMarigoldSecondaryContainer,
    onSecondaryContainer = DarkMarigoldOnSecondaryContainer,
    tertiary = DarkPeacockTertiary,
    onTertiary = DarkPeacockOnTertiary,
    tertiaryContainer = DarkPeacockTertiaryContainer,
    onTertiaryContainer = DarkPeacockOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = ObsidianOnBackground,
    surface = ObsidianSurface,
    onSurface = ObsidianOnBackground,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = ObsidianSurfaceContainerLowest,
    surfaceContainerLow = ObsidianSurfaceContainerLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

val BharatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatCalendarTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    remember(context) {
        ThemePreferenceStore.ensureLoaded(context)
        true
    }
    val prefs by ThemePreferenceStore.state.collectAsStateWithLifecycle()

    // Auto-Solar ticker updates every 60s so theme transitions automatically at sunrise/sunset
    var solarMinuteTick by remember { mutableIntStateOf(CelestialAtmosphereEngine.currentIstMinuteOfDay()) }
    LaunchedEffect(prefs.darkMode) {
        if (prefs.darkMode == AppDarkModeMode.AUTO_SOLAR) {
            while (true) {
                solarMinuteTick = CelestialAtmosphereEngine.currentIstMinuteOfDay()
                delay(60_000L)
            }
        }
    }

    val systemDark = isSystemInDarkTheme()
    val resolvedDark = darkTheme ?: when (prefs.darkMode) {
        AppDarkModeMode.SYSTEM -> systemDark
        AppDarkModeMode.LIGHT -> false
        AppDarkModeMode.DARK -> true
        AppDarkModeMode.AUTO_SOLAR -> solarMinuteTick < 6 * 60 || solarMinuteTick >= 18 * 60 + 15
    }

    val colorScheme = when (prefs.palette) {
        AppPaletteStyle.ROYAL_INDIGO_GOLD ->
            if (resolvedDark) RoyalIndigoDarkColorScheme else RoyalIndigoLightColorScheme
        AppPaletteStyle.HERITAGE_SINDOOR ->
            if (resolvedDark) BharatDarkColorScheme else BharatLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BharatShapes,
        content = content
    )
}
