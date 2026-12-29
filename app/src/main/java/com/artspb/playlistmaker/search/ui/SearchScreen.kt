package com.artspb.playlistmaker.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.search.domain.models.Track
import com.artspb.playlistmaker.search.ui.models.SearchState
import com.artspb.playlistmaker.ui.components.NetworkConnectivityEffect
import com.artspb.playlistmaker.ui.components.PlaceholderView
import com.artspb.playlistmaker.ui.components.PrimaryActionButton
import com.artspb.playlistmaker.ui.components.TopScreenHeader
import com.artspb.playlistmaker.ui.components.TrackListItem
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YpBlue
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily
import org.koin.androidx.compose.koinViewModel

/**
 * Экран «Поиск» на Jetpack Compose.
 *
 * Подключаюсь к существующей `SearchViewModel` через `koinViewModel()` и `observeAsState()`,
 * полностью сохраняя debounce ввода, историю поиска, состояния Loading/Content/Empty/Error
 * и защиту от двойного нажатия по треку.
 */
@Composable
fun SearchScreen(
    onTrackClick: (Track) -> Unit,
    viewModel: SearchViewModel = koinViewModel()
) {
    NetworkConnectivityEffect()

    val colors = PlaylistMakerTheme.colors
    val state by viewModel.state.observeAsState(SearchState.History(emptyList()))
    var query by rememberSaveable { mutableStateOf("") }
    var lastClickTime by remember { mutableLongStateOf(0L) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.onFragmentResume()
    }

    val handleTrackClick: (Track) -> Unit = { track ->
        val now = System.currentTimeMillis()
        if (now - lastClickTime >= 1000L) {
            lastClickTime = now
            viewModel.addTrackToHistory(track)
            onTrackClick(track)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        TopScreenHeader(title = stringResource(id = R.string.search))

        SearchInputField(
            query = query,
            onQueryChange = { newText ->
                query = newText
                viewModel.searchDebounce(newText)
            },
            onClearClick = {
                query = ""
                keyboardController?.hide()
                focusManager.clearFocus()
                viewModel.onClearSearchClicked()
            },
            onFocusChange = { hasFocus ->
                viewModel.onFocusChanged(hasFocus, query)
            },
            onSearchAction = {
                keyboardController?.hide()
                viewModel.searchRequest(query)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        when (val currentState = state) {
            is SearchState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    CircularProgressIndicator(
                        color = YpBlue,
                        modifier = Modifier
                            .padding(top = 140.dp)
                            .size(44.dp)
                    )
                }
            }

            is SearchState.Content -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(
                        items = currentState.tracks,
                        key = { it.trackId }
                    ) { track ->
                        TrackListItem(
                            track = track,
                            onClick = { handleTrackClick(track) }
                        )
                    }
                }
            }

            is SearchState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 102.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    PlaceholderView(
                        imageRes = R.drawable.ic_nothing_found,
                        message = stringResource(id = R.string.nothing_found)
                    )
                }
            }

            is SearchState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 102.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    PlaceholderView(
                        imageRes = R.drawable.ic_network_error,
                        message = stringResource(id = R.string.network_error),
                        actionText = stringResource(id = R.string.refresh_button_text),
                        onActionClick = { viewModel.searchRequest(query) }
                    )
                }
            }

            is SearchState.History -> {
                if (currentState.tracks.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item(key = "history_header") {
                            Text(
                                text = stringResource(id = R.string.you_searched),
                                fontFamily = YsDisplayFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 19.sp,
                                color = colors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp, bottom = 20.dp)
                            )
                        }

                        items(
                            items = currentState.tracks,
                            key = { "history_${it.trackId}" }
                        ) { track ->
                            TrackListItem(
                                track = track,
                                onClick = { handleTrackClick(track) }
                            )
                        }

                        item(key = "clear_history_button") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PrimaryActionButton(
                                    text = stringResource(id = R.string.clear_history),
                                    onClick = { viewModel.clearHistory() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onSearchAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PlaylistMakerTheme.colors

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.searchFieldBackground)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_search_24),
            contentDescription = null,
            tint = colors.searchFieldIconAndHint,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.search),
                    fontFamily = YsDisplayFontFamily,
                    fontSize = 16.sp,
                    color = colors.searchFieldIconAndHint,
                    maxLines = 1
                )
            }

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = YsDisplayFontFamily,
                    fontSize = 16.sp,
                    color = colors.searchFieldText
                ),
                cursorBrush = SolidColor(YpBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSearchAction() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState -> onFocusChange(focusState.isFocused) }
            )
        }

        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_clear_24),
                contentDescription = null,
                tint = colors.searchFieldIconAndHint,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onClearClick)
            )
        }
    }
}
