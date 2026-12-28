package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentPreset
import com.example.data.AppLanguage
import com.example.data.AppThemeStyle
import com.example.data.CallBackgroundMode
import com.example.data.DialerSettings
import com.example.data.KeypadStyle
import com.example.ui.components.SettingsActionItem
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue

private val ringtoneOptions = listOf("ORETM Horizon", "Cornflower Bell", "HyperOS Crystal", "Proton Pulse")
private val smsToneOptions = listOf("Sky Pulse", "Glass Drop", "Soft Ping", "Classic Chime")

@Composable
fun SettingsAppearanceSection(
    settings: DialerSettings,
    cacheSizeText: String,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onTheme: (AppThemeStyle) -> Unit,
    onAccent: (AccentPreset) -> Unit,
    onCallBg: (CallBackgroundMode) -> Unit,
    onPickPhoto: () -> Unit,
    onKeypadStyle: (KeypadStyle) -> Unit,
    onFontScale: (Float) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onRingtone: (String) -> Unit,
    onSmsTone: (String) -> Unit,
    onAddShortcut: (String) -> Unit,
    onClearCache: () -> Unit,
    onExportBackup: () -> Unit,
    onExportVcf: () -> Unit = {},
    onImportVcf: () -> Unit = {},
    onExportJsonFile: () -> Unit = {},
    onImportJsonFile: () -> Unit = {}
) {
    val extra = LocalOretmColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Общие, Звуки и Вид",
            subtitle = "Темы, акценты, языки и бэкап",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sounds & Melodies
            item {
                SettingsGroupCard(title = "Звук и мелодии") {
                    SettingsActionItem(
                        title = "Мелодия звонка",
                        subtitle = "Нажмите для смены мелодии",
                        icon = Icons.Rounded.MusicNote,
                        trailingText = settings.ringtoneName
                    ) {
                        val next = ringtoneOptions[(ringtoneOptions.indexOf(settings.ringtoneName) + 1) % ringtoneOptions.size]
                        onRingtone(next)
                    }
                    SettingsActionItem(
                        title = "Сигнал сообщения",
                        icon = Icons.Rounded.MusicNote,
                        trailingText = settings.smsToneName
                    ) {
                        val next = smsToneOptions[(smsToneOptions.indexOf(settings.smsToneName) + 1) % smsToneOptions.size]
                        onSmsTone(next)
                    }
                    SettingsToggleItem("Вибрация при ответе", checked = settings.vibrateOnAnswer, icon = Icons.Rounded.Vibration) {
                        onToggle("vibrate_on_answer", it)
                    }
                    SettingsToggleItem("Вибрация при сбросе", checked = settings.vibrateOnEnd) {
                        onToggle("vibrate_on_end", it)
                    }
                    SettingsToggleItem("LED-вспышка при входящем вызове", checked = settings.flashOnRing, icon = Icons.Rounded.FlashOn) {
                        onToggle("flash_on_ring", it)
                    }
                }
            }

            // Appearance & Theme Modes
            item {
                SettingsGroupCard(title = "Внешний вид и кастомизация") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Режим темы", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.subtleText)
                        AppThemeStyle.entries.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { style ->
                                    val selected = settings.themeStyle == style
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else extra.glassBorder, RoundedCornerShape(14.dp))
                                            .clickable { onTheme(style) }
                                            .padding(horizontal = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = style.displayName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Text("Цветовой акцент (8 цветов)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.subtleText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AccentPreset.entries, key = { it.name }) { preset ->
                                val selected = settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.hex))
                                        .border(if (selected) 3.dp else 1.dp, if (selected) PureWhite else Color.White.copy(alpha = 0.2f), CircleShape)
                                        .clickable { onAccent(preset) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = preset.label,
                                            tint = if (preset == AccentPreset.SILVER) Color(0xFF1E222B) else PureWhite
                                        )
                                    }
                                }
                            }
                        }

                        Text("Живой фон экрана вызова", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.subtleText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    CallBackgroundMode.GRADIENT_3D to "3D-градиент",
                                    CallBackgroundMode.AURORA to "Сияние",
                                    CallBackgroundMode.PULSE_WAVES to "Волны",
                                    CallBackgroundMode.NEON_PARTICLES to "Частицы",
                                    CallBackgroundMode.CUSTOM_PHOTO to "Фото"
                                ),
                                key = { it.first.name }
                            ) { (mode, label) ->
                                val selected = settings.callBackgroundMode == mode
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                        .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { onCallBg(mode) }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                }
                            }
                        }
                        OutlinedButton(onClick = onPickPhoto, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Icon(Icons.Rounded.Image, null, tint = extra.skyAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Выбрать фото из галереи", color = MaterialTheme.colorScheme.onSurface)
                        }

                        Text("Форма кнопок клавиатуры", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.subtleText)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                KeypadStyle.PIXEL_OVAL to "Овал Pixel",
                                KeypadStyle.IOS_CIRCLE to "Круг iOS",
                                KeypadStyle.HYPEROS_GLASS to "HyperOS"
                            ).forEach { (style, label) ->
                                val selected = settings.keypadStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                        .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { onKeypadStyle(style) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Размер шрифта", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.subtleText)
                            Text("${(settings.fontScale * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = extra.skyAccent)
                        }
                        Slider(
                            value = settings.fontScale,
                            onValueChange = onFontScale,
                            valueRange = 0.85f..1.25f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = PureWhite,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = extra.glassCardElevated,
                                activeTickColor = SkyBlue,
                                inactiveTickColor = extra.glassBorder
                            )
                        )
                    }
                }
            }

            // Languages & Shortcuts
            item {
                SettingsGroupCard(title = "Языки и ярлыки") {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AppLanguage.entries, key = { it.code }) { lang ->
                                val selected = settings.language == lang
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                        .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { onLanguage(lang) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${lang.flag} ${lang.nativeName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    SettingsActionItem("Добавить ярлык «Контакты»", icon = Icons.AutoMirrored.Rounded.AddToHomeScreen) {
                        onAddShortcut("Контакты")
                    }
                    SettingsActionItem("Добавить ярлык «Номеронабиратель»", icon = Icons.AutoMirrored.Rounded.AddToHomeScreen) {
                        onAddShortcut("Номеронабиратель")
                    }
                }
            }

            // Data & Backup
            item {
                SettingsGroupCard(title = "Данные и резервное копирование") {
                    SettingsToggleItem("Автозагрузка медиафайлов", checked = settings.autoDownloadMedia, icon = Icons.Rounded.CloudDownload) {
                        onToggle("auto_download_media", it)
                    }
                    SettingsActionItem(
                        title = "Управление хранилищем и кэшем",
                        subtitle = "Нажмите для очистки временных файлов",
                        icon = Icons.Rounded.CleaningServices,
                        trailingText = cacheSizeText,
                        onClick = onClearCache
                    )
                    SettingsActionItem(
                        title = "Экспорт контактов (.vcf)",
                        subtitle = "Сохранить адресную книгу в стандартный файл vCard",
                        icon = Icons.Rounded.FileDownload,
                        iconTint = SkyBlue,
                        onClick = onExportVcf
                    )
                    SettingsActionItem(
                        title = "Импорт контактов (.vcf)",
                        subtitle = "Загрузить контакты из файла vCard",
                        icon = Icons.Rounded.FileUpload,
                        onClick = onImportVcf
                    )
                    SettingsActionItem(
                        title = "Сохранить бэкап (.json)",
                        subtitle = "Контакты, чёрный список и журнал вызовов",
                        icon = Icons.Rounded.Backup,
                        iconTint = SkyBlue,
                        onClick = onExportJsonFile
                    )
                    SettingsActionItem(
                        title = "Импорт бэкапа (.json)",
                        subtitle = "Восстановить контакты и чёрный список из файла",
                        icon = Icons.Rounded.FileUpload,
                        onClick = onImportJsonFile
                    )
                    SettingsActionItem(
                        title = "Поделиться резервной копией (JSON)",
                        subtitle = "Отправить файл через меню «Поделиться»",
                        icon = Icons.Rounded.Backup,
                        onClick = onExportBackup
                    )
                }
            }
        }
    }
}
