package com.artspb.playlistmaker.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily

/**
 * Переиспользуемая скруглённая кнопка действия в стиле Playlist Maker
 * («Обновить», «Очистить историю», «Новый плейлист»).
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PlaylistMakerTheme.colors

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(54.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryText,
            contentColor = colors.screenBackground
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
        modifier = modifier.height(36.dp)
    ) {
        Text(
            text = text,
            fontFamily = YsDisplayFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}
