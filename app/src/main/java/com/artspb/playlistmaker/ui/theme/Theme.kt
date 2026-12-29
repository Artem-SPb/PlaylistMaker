package com.artspb.playlistmaker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Семантические цвета Playlist Maker для светлой и тёмной тем по макетам Figma.
 */
@Immutable
data class PlaylistMakerColors(
    val screenBackground: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val settingsIconTint: Color,
    val searchFieldBackground: Color,
    val searchFieldIconAndHint: Color,
    val searchFieldText: Color,
    val playerButtonBackground: Color,
    val bottomSheetHandle: Color,
    val divider: Color,
    val snackbarBackground: Color,
    val snackbarText: Color,
    val accentBlue: Color
)

private val LightPlaylistMakerColors = PlaylistMakerColors(
    screenBackground = YpWhite,
    primaryText = YpBlack,
    secondaryText = YpTextGray,
    settingsIconTint = YpTextGray,
    searchFieldBackground = YpLightGray,
    searchFieldIconAndHint = YpTextGray,
    searchFieldText = YpBlack,
    playerButtonBackground = PlayerButtonBgLight,
    bottomSheetHandle = YpLightGray,
    divider = YpLightGray,
    snackbarBackground = YpBlack,
    snackbarText = YpWhite,
    accentBlue = YpBlue
)

private val DarkPlaylistMakerColors = PlaylistMakerColors(
    screenBackground = YpBlack,
    primaryText = YpWhite,
    secondaryText = YpTextGray,
    settingsIconTint = YpWhite,
    searchFieldBackground = YpWhite,
    searchFieldIconAndHint = YpBlack,
    searchFieldText = YpBlack,
    playerButtonBackground = PlayerButtonBgDark,
    bottomSheetHandle = YpWhite,
    divider = YpLightGray,
    snackbarBackground = YpWhite,
    snackbarText = YpBlack,
    accentBlue = YpBlue
)

val LocalPlaylistMakerColors = staticCompositionLocalOf { LightPlaylistMakerColors }

private val LightMaterialColorScheme = lightColorScheme(
    primary = YpBlue,
    onPrimary = YpWhite,
    background = YpWhite,
    onBackground = YpBlack,
    surface = YpWhite,
    onSurface = YpBlack,
    surfaceVariant = YpLightGray,
    onSurfaceVariant = YpTextGray
)

private val DarkMaterialColorScheme = darkColorScheme(
    primary = YpBlue,
    onPrimary = YpWhite,
    background = YpBlack,
    onBackground = YpWhite,
    surface = YpBlack,
    onSurface = YpWhite,
    surfaceVariant = YpBlack,
    onSurfaceVariant = YpTextGray
)

object PlaylistMakerTheme {
    val colors: PlaylistMakerColors
        @Composable
        get() = LocalPlaylistMakerColors.current
}

@Composable
fun PlaylistMakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) DarkPlaylistMakerColors else LightPlaylistMakerColors
    val materialScheme = if (darkTheme) DarkMaterialColorScheme else LightMaterialColorScheme

    CompositionLocalProvider(LocalPlaylistMakerColors provides customColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = PlaylistMakerTypography,
            content = content
        )
    }
}
