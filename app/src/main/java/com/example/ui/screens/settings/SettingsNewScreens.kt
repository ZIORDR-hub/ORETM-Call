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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DialerSettings
import com.example.data.FlashAlertMode
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue

@Composable
fun SettingsQuickRepliesSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSaveTemplates: (List<String>) -> Unit,
    onReset: () -> Unit
) {
    val extra = LocalOretmColors.current
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsSubHeader(
                title = "Быстрые ответы",
                subtitle = "Отклонение звонка с отправкой SMS",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 164.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Master Toggle Card (Screenshot 2)
                item {
                    SettingsGroupCard {
                        SettingsToggleItem(
                            title = "Быстрые ответы",
                            subtitle = "Показывать кнопку для завершения вызова и отправки SMS",
                            checked = settings.quickRepliesEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }

                // Editable Response List Card
                item {
                    SettingsGroupCard(title = "Быстрые ответы") {
                        settings.smsTemplates.forEachIndexed { idx, phrase ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { editingIndex = idx }
                                    .padding(vertical = 15.dp, horizontal = 4.dp)
                                    .testTag("quick_reply_row_$idx"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = phrase,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f).padding(end = 10.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Редактировать",
                                    tint = extra.subtleText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (idx < settings.smsTemplates.lastIndex) {
                                HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = extra.skyAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Добавить свой ответ", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Floating Reset Settings Pill (Screenshot 2 bottom button)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 102.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(extra.glassCardElevated)
                .border(1.dp, extra.glassBorder, RoundedCornerShape(28.dp))
                .clickable { onReset() }
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("quick_replies_reset_btn"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Сброс настроек",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Сброс настроек",
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    editingIndex?.let { idx ->
        val currentText = settings.smsTemplates.getOrNull(idx).orEmpty()
        var text by remember(idx, currentText) { mutableStateOf(currentText) }
        AlertDialog(
            onDismissRequest = { editingIndex = null },
            title = { Text("Изменить быстрый ответ", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Текст SMS") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) {
                        val updated = settings.smsTemplates.toMutableList().apply { set(idx, text.trim()) }
                        onSaveTemplates(updated)
                    }
                    editingIndex = null
                }) { Text("Сохранить") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (settings.smsTemplates.size > 1) {
                        TextButton(onClick = {
                            onSaveTemplates(settings.smsTemplates.filterIndexed { i, _ -> i != idx })
                            editingIndex = null
                        }) { Text("Удалить", color = DangerRed) }
                    }
                    TextButton(onClick = { editingIndex = null }) { Text("Отмена") }
                }
            }
        )
    }

    if (showAddDialog) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новый быстрый ответ", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Текст SMS") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onSaveTemplates(settings.smsTemplates + text.trim())
                    }
                    showAddDialog = false
                }) { Text("Добавить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
fun SettingsCallAlertsSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onFlashAlertMode: (FlashAlertMode) -> Unit,
    onTestTts: () -> Unit
) {
    val extra = LocalOretmColors.current
    var showFlashDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Оповещения о звонках",
            subtitle = "Вибрация, DTMF и световые сигналы",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 1: Vibration on Answer / End (Screenshot 4)
            item {
                SettingsGroupCard {
                    SettingsToggleItem(
                        title = "Вибрация при ответе",
                        checked = settings.vibrateOnAnswer
                    ) { onToggle("vibrate_on_answer", it) }
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    SettingsToggleItem(
                        title = "Вибрация при завершении вызова",
                        checked = settings.vibrateOnEnd
                    ) { onToggle("vibrate_on_end", it) }
                }
                Text(
                    text = "Управление вибрацией телефона при ответе или завершении звонка.",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Card 2: DTMF Sound (Screenshot 4)
            item {
                Spacer(Modifier.height(4.dp))
                SettingsGroupCard {
                    SettingsToggleItem(
                        title = "Звук DTMF",
                        checked = settings.dtmfSoundEnabled
                    ) { onToggle("dtmf_sound_enabled", it) }
                }
                Text(
                    text = "Воспроизводить тоны при наборе номеров на клавиатуре",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Card 3: Light / Flash Alerts (Screenshot 4)
            item {
                Spacer(Modifier.height(4.dp))
                SettingsGroupCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showFlashDialog = true }
                            .padding(vertical = 15.dp, horizontal = 4.dp)
                            .testTag("flash_alert_selector"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Световые оповещения",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = settings.flashAlertMode.ruLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (settings.flashAlertMode == FlashAlertMode.OFF) extra.subtleText else extra.skyAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = extra.subtleText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "Управление светодиодной вспышкой для оповещений при получении входящих звонков",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Extra TTS & Missed Call reminders
            item {
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard(title = "Голос и напоминания") {
                    SettingsToggleItem(
                        title = "Голосовое объявление имени (TTS)",
                        checked = settings.announceCallerName,
                        icon = Icons.Rounded.RecordVoiceOver
                    ) { onToggle("announce_caller", it) }
                    OutlinedButton(
                        onClick = onTestTts,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.RecordVoiceOver, null, tint = extra.skyAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Попробовать озвучку имени", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                    SettingsToggleItem(
                        title = "Уведомления о пропущенных",
                        checked = settings.missedCallNotifications
                    ) { onToggle("missed_notifications", it) }
                    SettingsToggleItem(
                        title = "Напоминать о пропущенных",
                        checked = settings.remindMissedCalls
                    ) { onToggle("remind_missed", it) }
                }
            }
        }
    }

    if (showFlashDialog) {
        AlertDialog(
            onDismissRequest = { showFlashDialog = false },
            title = { Text("Световые оповещения", fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlashAlertMode.entries.forEach { mode ->
                        val selected = settings.flashAlertMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) CornflowerBlue.copy(alpha = 0.25f) else extra.glassCardElevated)
                                .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    onFlashAlertMode(mode)
                                    showFlashDialog = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (mode) {
                                    FlashAlertMode.OFF -> "Выключено"
                                    FlashAlertMode.BLINK -> "Обычное мигание (3 вспышки)"
                                    FlashAlertMode.DOUBLE -> "Двойное мигание"
                                    FlashAlertMode.PULSE -> "Частая пульсация"
                                },
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFlashDialog = false }) { Text("Закрыть") }
            }
        )
    }
}
