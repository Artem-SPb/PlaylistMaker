package com.artspb.playlistmaker.settings.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.settings.domain.models.ThemeSettings
import com.artspb.playlistmaker.ui.components.TopScreenHeader
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.SwitchThumbLight
import com.artspb.playlistmaker.ui.theme.SwitchTrackLight
import com.artspb.playlistmaker.ui.theme.YpBlue
import com.artspb.playlistmaker.ui.theme.YpBlueLight
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import org.koin.androidx.compose.koinViewModel

/**
 * Экран «Настройки» на Jetpack Compose.
 *
 * Подключаюсь к существующей `SettingsViewModel`: переключение тёмной темы мгновенно обновляет
 * Compose-тему приложения и сохраняется в `SharedPreferences`.
 */
@Composable
fun SettingsScreen(
    onThemeChanged: (Boolean) -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val colors = PlaylistMakerTheme.colors
    val themeSettings by viewModel.themeSettingsState.observeAsState(ThemeSettings(false))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        TopScreenHeader(title = stringResource(id = R.string.settings))

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(61.dp)
                .clickable {
                    val newChecked = !themeSettings.darkTheme
                    viewModel.updateThemeSetting(newChecked)
                    onThemeChanged(newChecked)
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.dark_theme),
                fontFamily = YsDisplayFontFamily,
                fontSize = 16.sp,
                color = colors.primaryText,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = themeSettings.darkTheme,
                onCheckedChange = { checked ->
                    viewModel.updateThemeSetting(checked)
                    onThemeChanged(checked)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = YpBlue,
                    checkedTrackColor = YpBlueLight,
                    uncheckedThumbColor = SwitchThumbLight,
                    uncheckedTrackColor = SwitchTrackLight,
                    uncheckedBorderColor = SwitchTrackLight
                )
            )
        }

        SettingsActionRow(
            title = stringResource(id = R.string.share_app),
            iconRes = R.drawable.ic_share_24,
            onClick = { viewModel.shareApp() }
        )

        SettingsActionRow(
            title = stringResource(id = R.string.support),
            iconRes = R.drawable.ic_support_24,
            onClick = { viewModel.openSupport() }
        )

        SettingsActionRow(
            title = stringResource(id = R.string.user_agreement),
            iconRes = R.drawable.ic_arrow_forward_24,
            onClick = { viewModel.openTerms() }
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = YsDisplayFontFamily,
            fontSize = 16.sp,
            color = colors.primaryText,
            modifier = Modifier.weight(1f)
        )

        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = colors.settingsIconTint,
            modifier = Modifier.size(24.dp)
        )
    }
}
