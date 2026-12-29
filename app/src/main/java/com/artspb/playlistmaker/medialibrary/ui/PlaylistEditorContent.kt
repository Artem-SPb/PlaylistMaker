package com.artspb.playlistmaker.medialibrary.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.ui.components.TopScreenHeader
import com.artspb.playlistmaker.ui.theme.PlaylistMakerTheme
import com.artspb.playlistmaker.ui.theme.YpBlue
import com.artspb.playlistmaker.ui.theme.YpTextGray
import com.artspb.playlistmaker.ui.theme.YpWhite
import com.artspb.playlistmaker.ui.theme.YsDisplayFontFamily

/**
 * Переиспользуемая Compose-форма для экранов «Новый плейлист» и «Редактировать».
 * Вынес её в отдельный файл, чтобы не дублировать вёрстку, выбор обложки через Photo Picker
 * и валидацию полей.
 */
@Composable
fun PlaylistEditorContent(
    title: String,
    submitButtonText: String,
    name: String,
    onNameChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    coverModel: Any?,
    onCoverSelected: (Uri) -> Unit,
    isSubmitEnabled: Boolean,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val colors = PlaylistMakerTheme.colors
    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCoverSelected(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .imePadding()
    ) {
        TopScreenHeader(
            title = title,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(26.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (coverModel == null) {
                            Modifier.drawBehind {
                                drawRoundRect(
                                    color = YpTextGray,
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(28.dp.toPx(), 28.dp.toPx()),
                                            0f
                                        )
                                    )
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .clickable {
                        pickMediaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (coverModel != null) {
                    AsyncImage(
                        model = coverModel,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_add_photo),
                        contentDescription = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = {
                    Text(
                        text = stringResource(id = R.string.playlist_name_hint),
                        fontFamily = YsDisplayFontFamily
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YpBlue,
                    unfocusedBorderColor = if (name.isNotBlank()) YpBlue else YpTextGray,
                    focusedLabelColor = YpBlue,
                    unfocusedLabelColor = if (name.isNotBlank()) YpBlue else colors.primaryText,
                    focusedTextColor = colors.primaryText,
                    unfocusedTextColor = colors.primaryText,
                    cursorColor = YpBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = {
                    Text(
                        text = stringResource(id = R.string.playlist_description_hint),
                        fontFamily = YsDisplayFontFamily
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YpBlue,
                    unfocusedBorderColor = if (description.isNotBlank()) YpBlue else YpTextGray,
                    focusedLabelColor = YpBlue,
                    unfocusedLabelColor = if (description.isNotBlank()) YpBlue else colors.primaryText,
                    focusedTextColor = colors.primaryText,
                    unfocusedTextColor = colors.primaryText,
                    cursorColor = YpBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        Button(
            onClick = onSubmitClick,
            enabled = isSubmitEnabled,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = YpBlue,
                contentColor = YpWhite,
                disabledContainerColor = YpTextGray,
                disabledContentColor = YpWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 17.dp, vertical = 24.dp)
                .height(44.dp)
        ) {
            Text(
                text = submitButtonText,
                fontFamily = YsDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
        }
    }
}
