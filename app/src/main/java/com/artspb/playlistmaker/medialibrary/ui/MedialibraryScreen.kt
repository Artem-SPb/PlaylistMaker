package com.artspb.playlistmaker.medialibrary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.medialibrary.domain.models.Playlist
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.ui.components.TopScreenHeader
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import kotlinx.coroutines.launch

/**
 * Экран «Медиатека» на Jetpack Compose с двумя вкладками («Избранные треки» и «Плейлисты»)
 * на базе `TabRow` и `HorizontalPager`.
 */
@Composable
fun MedialibraryScreen(
    onTrackClick: (Track) -> Unit,
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit
) {
    val colors = PlaylistMakerTheme.colors
    val tabTitles = listOf(
        stringResource(id = R.string.tab_favorites),
        stringResource(id = R.string.tab_playlists)
    )
    val pagerState = rememberPagerState(pageCount = { tabTitles.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        TopScreenHeader(title = stringResource(id = R.string.media_library))

        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = colors.screenBackground,
            contentColor = colors.primaryText,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                        .padding(horizontal = 16.dp),
                    height = 2.dp,
                    color = colors.primaryText
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            text = title,
                            fontFamily = YsDisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = colors.primaryText
                        )
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> FavoritesTabContent(onTrackClick = onTrackClick)
                1 -> PlaylistsTabContent(
                    onNewPlaylistClick = onNewPlaylistClick,
                    onPlaylistClick = onPlaylistClick
                )
            }
        }
    }
}
