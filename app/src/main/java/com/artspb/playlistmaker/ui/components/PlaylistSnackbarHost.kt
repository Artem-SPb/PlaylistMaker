package com.artspb.playlistmaker.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily

/**
 * Стилизованный SnackbarHost в соответствии с макетами Figma:
 * тёмный фон с белым текстом по центру в светлой теме и светлый фон с тёмным текстом в тёмной.
 */
@Composable
fun PlaylistSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val colors = PlaylistMakerTheme.colors

    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 8.dp, vertical = 16.dp)
    ) { snackbarData ->
        Snackbar(
            shape = RoundedCornerShape(0.dp),
            containerColor = colors.snackbarBackground,
            contentColor = colors.snackbarText
        ) {
            Text(
                text = snackbarData.visuals.message,
                fontFamily = YsDisplayFontFamily,
                fontSize = 14.sp,
                color = colors.snackbarText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
