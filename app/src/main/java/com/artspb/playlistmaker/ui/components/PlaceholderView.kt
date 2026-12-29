package com.artspb.playlistmaker.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily

/**
 * Переиспользуемая заглушка с иллюстрацией, текстом и опциональной кнопкой действия.
 * Используется на экранах «Поиск» (ошибка/пусто), «Избранные треки» и «Плейлисты».
 */
@Composable
fun PlaceholderView(
    @DrawableRes imageRes: Int,
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = PlaylistMakerTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            fontFamily = YsDisplayFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 19.sp,
            color = colors.primaryText,
            textAlign = TextAlign.Center
        )

        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryActionButton(
                text = actionText,
                onClick = onActionClick
            )
        }
    }
}
