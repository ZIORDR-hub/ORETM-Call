package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CallBackgroundConfig
import com.example.data.CallBackgroundMode
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.DangerRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue

private enum class BgEditorTool(val label: String) {
    LIBRARY("Библиотека"),
    COLOR("Цвет"),
    GRADIENT("Градиент"),
    PHOTO("Фото"),
    BLUR("Размытие")
}

private val libraryPresets = listOf(
    CallBackgroundMode.GRADIENT_3D to "Васильковый космос",
    CallBackgroundMode.NEON_PARTICLES to "Графитовый неон",
    CallBackgroundMode.AURORA to "Северное сияние",
    CallBackgroundMode.PULSE_WAVES to "Волны"
)

private val solidColorPalette = listOf(
    0xFF1E2942L,
    0xFF5B8DEFL,
    0xFF2563EBL,
    0xFF0EA5E9L,
    0xFF0F766EL,
    0xFF4F46E5L,
    0xFF7C3AEDL,
    0xFF9F1239L,
    0xFF1E222BL,
    0xFF334155L
)

private val gradientPresets = listOf(
    Pair(0xFF5B8DEFL, 0xFF141B2DL),
    Pair(0xFF7DD3FCL, 0xFF1E3A8AL),
    Pair(0xFF818CF8L, 0xFF1E1B4BL),
    Pair(0xFF34D399L, 0xFF0F172AL),
    Pair(0xFF38BDF8L, 0xFF3B0764L),
    Pair(0xFFF472B6L, 0xFF1F2937L),
    Pair(0xFFF59E0BL, 0xFF111827L),
    Pair(0xFF94A3B8L, 0xFF0F172AL)
)

@Composable
fun CallBackgroundEditorScreen(
    initialConfig: CallBackgroundConfig,
    onCancel: () -> Unit,
    onSave: (CallBackgroundConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    var activeTool by remember {
        mutableStateOf(
            when (initialConfig.mode) {
                CallBackgroundMode.SOLID_COLOR -> BgEditorTool.COLOR
                CallBackgroundMode.CUSTOM_GRADIENT -> BgEditorTool.GRADIENT
                CallBackgroundMode.CUSTOM_PHOTO -> BgEditorTool.PHOTO
                else -> BgEditorTool.LIBRARY
            }
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            draft = draft.copy(
                mode = CallBackgroundMode.CUSTOM_PHOTO,
                customPhotoUri = uri.toString()
            )
            activeTool = BgEditorTool.PHOTO
        }
    }

    BackHandler { onCancel() }

    Box(modifier = modifier.fillMaxSize()) {
        // Ambient full-screen backdrop echoing the edited background
        LiveCallBackground(
            config = draft.copy(blurAmount = (draft.blurAmount + 12f).coerceAtMost(24f)),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E222B).copy(alpha = 0.24f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Cancel / Done pill buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                        .clickable { onCancel() }
                        .padding(horizontal = 20.dp)
                        .testTag("bg_editor_cancel"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Отмена",
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CornflowerBlue.copy(alpha = 0.88f))
                        .border(1.dp, SkyBlue.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        .clickable { onSave(draft) }
                        .padding(horizontal = 22.dp)
                        .testTag("bg_editor_save"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Готово",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Center Live Active Call Preview Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(0.88f)
                    .shadow(24.dp, RoundedCornerShape(36.dp), ambientColor = Color(0xFF1E222B), spotColor = Color(0xFF1E222B))
                    .clip(RoundedCornerShape(36.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(36.dp))
            ) {
                LiveCallBackground(
                    config = draft,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "00:23",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ZIORDR Test Line",
                        fontFamily = RubikFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+49 151 0000 0000",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 14.sp,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(Modifier.weight(1f))

                    // 2x3 Mock Active Call Controls (matches Screenshot 3)
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PreviewCallControl(Icons.AutoMirrored.Rounded.VolumeUp, "Динамик")
                            PreviewCallControl(Icons.Rounded.Pause, "Держать")
                            PreviewCallControl(Icons.Rounded.Mic, "Отключить звук")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PreviewCallControl(Icons.Rounded.Add, "Добавить")
                            PreviewCallControl(Icons.Rounded.CallEnd, "Завершить звонок", isDanger = true)
                            PreviewCallControl(Icons.Rounded.Dialpad, "Клавиатура")
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Contextual Tool Options Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeTool,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "bg_editor_options"
                ) { tool ->
                    when (tool) {
                        BgEditorTool.LIBRARY -> {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(libraryPresets) { (mode, label) ->
                                    val selected = draft.mode == mode
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (selected) CornflowerBlue else Color(0xFF282D38).copy(alpha = 0.90f))
                                            .border(
                                                1.5.dp,
                                                if (selected) SkyBlue else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(16.dp)
                                            )
                                            .clickable { draft = draft.copy(mode = mode) }
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = PureWhite,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        BgEditorTool.COLOR -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(solidColorPalette) { hex ->
                                    val selected = draft.mode == CallBackgroundMode.SOLID_COLOR && draft.solidColorHex == hex
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) PureWhite else Color.White.copy(alpha = 0.28f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                draft = draft.copy(mode = CallBackgroundMode.SOLID_COLOR, solidColorHex = hex)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) Icon(Icons.Rounded.Check, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        BgEditorTool.GRADIENT -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(gradientPresets) { (c1, c2) ->
                                    val selected = draft.mode == CallBackgroundMode.CUSTOM_GRADIENT &&
                                        draft.gradientStartHex == c1 && draft.gradientEndHex == c2
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(c1), Color(c2))))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) PureWhite else Color.White.copy(alpha = 0.28f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                draft = draft.copy(
                                                    mode = CallBackgroundMode.CUSTOM_GRADIENT,
                                                    gradientStartHex = c1,
                                                    gradientEndHex = c2
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) Icon(Icons.Rounded.Check, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        BgEditorTool.PHOTO -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF282D38).copy(alpha = 0.90f))
                                    .border(1.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (draft.customPhotoUri.isBlank()) "Выбрать фото из галереи" else "Заменить выбранное фото",
                                    color = PureWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        BgEditorTool.BLUR -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF282D38).copy(alpha = 0.90f))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.WaterDrop, null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Slider(
                                    value = draft.blurAmount,
                                    onValueChange = { draft = draft.copy(blurAmount = it) },
                                    valueRange = 0f..24f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PureWhite,
                                        activeTrackColor = CornflowerBlue
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${(draft.blurAmount / 24f * 100).toInt()}%",
                                    color = SkyBlue,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bottom 5 Customization Tools (Library, Color, Gradient, Photo+, Blur)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorToolButton(
                    label = BgEditorTool.LIBRARY.label,
                    selected = activeTool == BgEditorTool.LIBRARY,
                    onClick = { activeTool = BgEditorTool.LIBRARY }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF1E222B), Color(0xFF312E81), Color(0xFF282D38))))
                            .border(2.dp, if (activeTool == BgEditorTool.LIBRARY) PureWhite else Color.White.copy(alpha = 0.25f), CircleShape)
                    )
                }

                EditorToolButton(
                    label = BgEditorTool.COLOR.label,
                    selected = activeTool == BgEditorTool.COLOR,
                    onClick = { activeTool = BgEditorTool.COLOR }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(draft.solidColorHex.takeIf { it != 0xFF1E2942L } ?: 0xFF5B8DEFL))
                            .border(2.dp, if (activeTool == BgEditorTool.COLOR) PureWhite else Color.White.copy(alpha = 0.2f), CircleShape)
                    )
                }

                EditorToolButton(
                    label = BgEditorTool.GRADIENT.label,
                    selected = activeTool == BgEditorTool.GRADIENT,
                    onClick = { activeTool = BgEditorTool.GRADIENT }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFF5B8DEF), Color(0xFF1E1B4B))))
                            .border(2.dp, if (activeTool == BgEditorTool.GRADIENT) PureWhite else Color.White.copy(alpha = 0.2f), CircleShape)
                    )
                }

                EditorToolButton(
                    label = BgEditorTool.PHOTO.label,
                    selected = activeTool == BgEditorTool.PHOTO,
                    onClick = {
                        activeTool = BgEditorTool.PHOTO
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.5.dp, if (activeTool == BgEditorTool.PHOTO) PureWhite else Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = PureWhite, modifier = Modifier.size(22.dp))
                    }
                }

                // Vertical divider matching Screenshot 3 before Blur
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                )

                EditorToolButton(
                    label = BgEditorTool.BLUR.label,
                    selected = activeTool == BgEditorTool.BLUR || draft.blurAmount > 0.5f,
                    onClick = {
                        activeTool = BgEditorTool.BLUR
                        if (draft.blurAmount < 1f) draft = draft.copy(blurAmount = 10f)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (draft.blurAmount > 0.5f) CornflowerBlue.copy(alpha = 0.45f)
                                else Color.White.copy(alpha = 0.14f)
                            )
                            .border(1.5.dp, if (activeTool == BgEditorTool.BLUR) SkyBlue else Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.WaterDrop, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewCallControl(
    icon: ImageVector,
    label: String,
    isDanger: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(82.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isDanger) DangerRed else Color.White.copy(alpha = 0.18f))
                .border(1.dp, if (isDanger) DangerRed else Color.White.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = PureWhite, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = PureWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EditorToolButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        preview()
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = if (selected) PureWhite else Color(0xFFCBD5E1),
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
