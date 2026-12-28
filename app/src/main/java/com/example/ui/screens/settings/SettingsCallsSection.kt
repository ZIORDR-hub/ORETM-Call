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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DialerFeedbackMode
import com.example.data.DialerSettings
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily

@Composable
fun SettingsCallsSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onFeedbackMode: (DialerFeedbackMode) -> Unit,
    onSpeedDialChange: (String, String) -> Unit,
    onTestTts: () -> Unit,
    onSaveSmsTemplates: (List<String>) -> Unit,
    onCallbackReminderMinutes: (Int) -> Unit = {}
) {
    val extra = LocalOretmColors.current
    var editingDigit by remember { mutableStateOf<String?>(null) }
    var newTemplate by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Вызовы и Caller ID",
            subtitle = "Идентификация, набор и уведомления",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Caller ID & After-Call
            item {
                SettingsGroupCard(title = "Идентификация и Caller ID") {
                    SettingsToggleItem(
                        title = "Определять номера в других приложениях",
                        subtitle = "Поддержка мессенджеров и системных ссылок",
                        checked = settings.identifyInOtherApps,
                        icon = Icons.Rounded.Public
                    ) { onToggle("identify_other_apps", it) }
                    SettingsToggleItem(
                        title = "Video Caller ID",
                        subtitle = "Анимированная карточка при входящих вызовах",
                        checked = settings.videoCallerId,
                        icon = Icons.Rounded.Videocam
                    ) { onToggle("video_caller_id", it) }
                    SettingsToggleItem(
                        title = "Информация после звонка (After-Call)",
                        subtitle = "Быстрые кнопки: сохранить, заблокировать, SMS",
                        checked = settings.afterCallEnabled,
                        icon = Icons.Rounded.Visibility
                    ) { onToggle("after_call_enabled", it) }
                    SettingsToggleItem(
                        title = "Скрывать для сохранённых контактов",
                        checked = settings.afterCallHideContacts
                    ) { onToggle("after_call_hide_contacts", it) }
                    SettingsToggleItem(
                        title = "Скрывать для незнакомых номеров",
                        checked = settings.afterCallHideUnknown
                    ) { onToggle("after_call_hide_unknown", it) }
                }
            }

            // History & Dialpad
            item {
                SettingsGroupCard(title = "История и панель набора") {
                    SettingsToggleItem(
                        title = "Показывать часто вызываемые контакты",
                        checked = settings.showFrequentContacts,
                        icon = Icons.Rounded.Star
                    ) { onToggle("show_frequent", it) }
                    SettingsToggleItem(
                        title = "Показывать вызовы из других приложений",
                        checked = settings.showOtherAppCalls,
                        icon = Icons.Rounded.History
                    ) { onToggle("show_other_app_calls", it) }
                    SettingsToggleItem(
                        title = "Помощник набора (код страны)",
                        subtitle = "Автоподстановка префикса при звонках за границу",
                        checked = settings.dialAssistCountryCode,
                        icon = Icons.Rounded.Public
                    ) { onToggle("dial_assist", it) }

                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "Отзыв номеронабирателя",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DialerFeedbackMode.entries.forEach { mode ->
                                val selected = settings.dialerFeedbackMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                        .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else extra.glassBorder, RoundedCornerShape(13.dp))
                                        .clickable { onFeedbackMode(mode) }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (mode) {
                                            DialerFeedbackMode.SOUND_VIBRATE -> "Звук+Вибро"
                                            DialerFeedbackMode.VIBRATE_ONLY -> "Вибро"
                                            DialerFeedbackMode.SILENT -> "Без звука"
                                        },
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
                }
            }

            // Speed Dial 2-9
            item {
                SettingsGroupCard(title = "Быстрый набор (цифры 2–9)") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (2..9).chunked(4).forEach { rowDigits ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowDigits.forEach { d ->
                                    val key = d.toString()
                                    val assigned = settings.speedDial[key].orEmpty()
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (assigned.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else extra.glassCardElevated)
                                            .border(1.dp, if (assigned.isNotBlank()) MaterialTheme.colorScheme.primary else extra.glassBorder, RoundedCornerShape(14.dp))
                                            .clickable { editingDigit = key }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(key, fontFamily = RubikFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            text = assigned.ifBlank { "—" },
                                            fontSize = 9.sp,
                                            color = if (assigned.isNotBlank()) extra.skyAccent else extra.subtleText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Voice Announcement & Alerts
            item {
                SettingsGroupCard(title = "Вызовы, голос и уведомления") {
                    SettingsToggleItem(
                        title = "Голосовое объявление имени звонящего",
                        subtitle = "Озвучка имени через встроенный Android TTS",
                        checked = settings.announceCallerName,
                        icon = Icons.Rounded.RecordVoiceOver
                    ) { onToggle("announce_caller", it) }
                    OutlinedButton(
                        onClick = onTestTts,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = extra.skyAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Попробовать озвучку имени", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                    SettingsToggleItem(
                        title = "Автозапись разговоров",
                        checked = settings.autoRecord,
                        icon = Icons.Rounded.FiberManualRecord
                    ) { onToggle("auto_record", it) }
                    SettingsToggleItem(
                        title = "Предупреждения о вызовах",
                        checked = settings.callAlerts,
                        icon = Icons.Rounded.Notifications
                    ) { onToggle("call_alerts", it) }
                    SettingsToggleItem(
                        title = "Уведомления о пропущенных вызовах",
                        checked = settings.missedCallNotifications
                    ) { onToggle("missed_notifications", it) }
                    SettingsToggleItem(
                        title = "Авто-перезвон при занятой линии",
                        subtitle = "Повторять вызов через 3 сек, если абонент занят",
                        checked = settings.autoRedialEnabled,
                        icon = Icons.Rounded.Autorenew
                    ) { onToggle("auto_redial_enabled", it) }
                    SettingsToggleItem(
                        title = "Напоминать о пропущенных вызовах",
                        checked = settings.remindMissedCalls,
                        icon = Icons.Rounded.Schedule
                    ) { onToggle("remind_missed", it) }
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            text = "Интервал напоминания перезвонить",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extra.subtleText
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60).forEach { min ->
                                val selected = settings.callbackReminderMinutes == min
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else extra.glassCardElevated)
                                        .border(1.dp, if (selected) MaterialTheme.colorScheme.secondary else extra.glassBorder, RoundedCornerShape(13.dp))
                                        .clickable { onCallbackReminderMinutes(min) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$min мин",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Editable Quick SMS Templates
            item {
                SettingsGroupCard(title = "Шаблоны SMS при отклонении") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        settings.smsTemplates.forEachIndexed { index, tpl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.glassCardElevated)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Message, null, tint = extra.skyAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tpl, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                if (settings.smsTemplates.size > 1) {
                                    IconButton(onClick = {
                                        onSaveSmsTemplates(settings.smsTemplates.filterIndexed { i, _ -> i != index })
                                    }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить", tint = DangerRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newTemplate,
                                onValueChange = { newTemplate = it },
                                placeholder = { Text("Новый шаблон ответа…", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (newTemplate.isNotBlank()) {
                                        onSaveSmsTemplates(settings.smsTemplates + newTemplate.trim())
                                        newTemplate = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = PureWhite),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Добавить", tint = PureWhite)
                            }
                        }
                    }
                }
            }
        }
    }

    editingDigit?.let { digit ->
        var phone by remember(digit) { mutableStateOf(settings.speedDial[digit].orEmpty()) }
        AlertDialog(
            onDismissRequest = { editingDigit = null },
            title = { Text("Быстрый набор: цифра $digit", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Номер телефона") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onSpeedDialChange(digit, phone); editingDigit = null }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { editingDigit = null }) { Text("Отмена") }
            }
        )
    }
}
