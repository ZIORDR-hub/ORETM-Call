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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DoNotTouch
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneForwarded
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewCompact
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppThemeStyle
import com.example.data.ContactSortOrder
import com.example.data.DefaultSimMode
import com.example.data.DialerSettings
import com.example.data.IncomingAnswerStyle
import com.example.data.IncomingDisplayStyle
import com.example.data.NameDisplayFormat
import com.example.telecom.DialerPermissionsStatus
import com.example.ui.components.ContactAvatar
import com.example.ui.components.SettingsActionItem
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen

@Composable
fun SettingsIncomingCallsSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onAnswerStyle: (IncomingAnswerStyle) -> Unit,
    onDisplayStyle: (IncomingDisplayStyle) -> Unit,
    onQuietHoursWindow: (Int, Int) -> Unit = { _, _ -> },
    onToggle: (String, Boolean) -> Unit
) {
    val extra = LocalOretmColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Входящие звонки",
            subtitle = "Стиль ответа и отображение вызова",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsGroupCard(title = "Стиль ответа на звонок") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Выберите удобный жест для приёма вызова",
                            fontSize = 12.sp,
                            color = extra.subtleText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IncomingAnswerStyle.entries.forEach { style ->
                                val selected = settings.incomingAnswerStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) CornflowerBlue else extra.glassCardElevated)
                                        .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { onAnswerStyle(style) }
                                        .testTag("answer_style_${style.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            imageVector = if (style == IncomingAnswerStyle.SLIDER) Icons.Rounded.Swipe else Icons.Rounded.Call,
                                            contentDescription = null,
                                            tint = if (selected) PureWhite else extra.skyAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = style.ruLabel,
                                            color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Окно входящего вызова") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Поведение при разблокированном экране",
                            fontSize = 12.sp,
                            color = extra.subtleText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IncomingDisplayStyle.entries.forEach { style ->
                                val selected = settings.incomingDisplayStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) ElectricBlue else extra.glassCardElevated)
                                        .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { onDisplayStyle(style) }
                                        .padding(horizontal = 8.dp)
                                        .testTag("display_style_${style.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = style.ruLabel,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    SettingsToggleItem(
                        title = "Автоответ с гарнитурой",
                        subtitle = "Принимать вызов через 3 сек при подключённом Bluetooth",
                        checked = settings.autoAnswerHeadset,
                        icon = Icons.Rounded.BluetoothAudio
                    ) { onToggle("auto_answer_headset", it) }
                    SettingsToggleItem(
                        title = "Защита от нажатий в кармане",
                        subtitle = "Блокировать кнопки экрана вызова, если закрыт датчик приближения",
                        checked = settings.pocketGuardEnabled,
                        icon = Icons.Rounded.DoNotTouch
                    ) { onToggle("pocket_guard_enabled", it) }
                }
            }

            item {
                SettingsGroupCard(title = "Не беспокоить по расписанию (Тихие часы)") {
                    SettingsToggleItem(
                        title = "Режим «Тихие часы»",
                        subtitle = "Приглушать звук входящих в выбранное время",
                        checked = settings.quietHoursEnabled,
                        icon = Icons.Rounded.Bedtime
                    ) { onToggle("quiet_hours_enabled", it) }
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.glassCardElevated)
                                    .border(1.dp, extra.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        val nextStart = (settings.quietHoursStartHour + 1) % 24
                                        onQuietHoursWindow(nextStart, settings.quietHoursEndHour)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "С ${settings.quietHoursStartHour.toString().padStart(2, '0')}:00",
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.glassCardElevated)
                                    .border(1.dp, extra.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        val nextEnd = (settings.quietHoursEndHour + 1) % 24
                                        onQuietHoursWindow(settings.quietHoursStartHour, nextEnd)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "До ${settings.quietHoursEndHour.toString().padStart(2, '0')}:00",
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Text(
                            text = "Нажмите на время начала или окончания, чтобы сдвинуть расписание.",
                            fontSize = 11.sp,
                            color = extra.subtleText
                        )
                    }
                    SettingsToggleItem(
                        title = "Пропускать избранные контакты",
                        subtitle = "Белый список избранных дозвонится со звуком даже в тихие часы",
                        checked = settings.quietHoursAllowFavorites
                    ) { onToggle("quiet_hours_allow_favs", it) }
                }
            }
        }
    }
}

@Composable
fun SettingsFakeCallSection(
    countdownSec: Int?,
    onBack: () -> Unit,
    onScheduleFakeCall: (name: String, phone: String, colorIndex: Int, delaySec: Int) -> Unit,
    onCancelCountdown: () -> Unit
) {
    val extra = LocalOretmColors.current
    var callerName by remember { mutableStateOf("ZIORDR Test Line") }
    var callerPhone by remember { mutableStateOf("+49 151 0000 0000") }
    var selectedColorIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Поддельные звонки",
            subtitle = "Симулятор входящего вызова по таймеру",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (countdownSec != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF10B981).copy(alpha = 0.25f), extra.glassCard)))
                            .border(1.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, null, tint = SuccessGreen, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Вызов запланирован", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = "Зазвонит через $countdownSec сек…",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = SuccessGreen,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        OutlinedButton(onClick = onCancelCountdown, shape = RoundedCornerShape(14.dp)) {
                            Text("Отмена", color = DangerRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Данные звонящего") {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ContactAvatar(
                            name = callerName.ifBlank { "ORETM" },
                            colorIndex = selectedColorIdx,
                            size = 76.dp
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(AvatarGradients) { idx, (c1, c2) ->
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(c1, c2)))
                                        .border(
                                            width = if (selectedColorIdx == idx) 3.dp else 1.dp,
                                            color = if (selectedColorIdx == idx) PureWhite else Color.White.copy(alpha = 0.2f),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColorIdx = idx }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = callerName,
                            onValueChange = { callerName = it },
                            label = { Text("Имя звонящего") },
                            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = extra.skyAccent) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("fake_call_name_input")
                        )
                        OutlinedTextField(
                            value = callerPhone,
                            onValueChange = { callerPhone = it },
                            label = { Text("Номер телефона") },
                            leadingIcon = { Icon(Icons.Rounded.Call, null, tint = extra.skyAccent) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("fake_call_phone_input")
                        )
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Запуск по таймеру") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Идеально, чтобы красиво выйти со скучной встречи или протестировать свой дизайн фона звонка.",
                            fontSize = 12.sp,
                            color = extra.subtleText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5 to "5 сек", 15 to "15 сек", 60 to "1 мин").forEach { (sec, label) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(extra.glassCardElevated)
                                        .border(1.dp, extra.skyAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            onScheduleFakeCall(
                                                callerName.ifBlank { "ZIORDR Test Line" },
                                                callerPhone.ifBlank { "+49 151 0000 0000" },
                                                selectedColorIdx,
                                                sec
                                            )
                                        }
                                        .testTag("fake_call_timer_$sec"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        Button(
                            onClick = {
                                onScheduleFakeCall(
                                    callerName.ifBlank { "ZIORDR Test Line" },
                                    callerPhone.ifBlank { "+49 151 0000 0000" },
                                    selectedColorIdx,
                                    0
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = PureWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("fake_call_now_btn")
                        ) {
                            Icon(Icons.Rounded.PhoneInTalk, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Позвонить прямо сейчас", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCallAccountsSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onDefaultSim: (DefaultSimMode) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onAutoAnswerDelay: (Int) -> Unit,
    onForwardingChange: (String) -> Unit,
    onOpenIncomingCalls: () -> Unit = {},
    onOpenAdvancedCalls: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onSendFeedback: (String) -> Unit = {}
) {
    val extra = LocalOretmColors.current
    var showSimDialog by remember { mutableStateOf(false) }
    var showForwardDialog by remember { mutableStateOf(false) }
    var showWaitingDialog by remember { mutableStateOf(false) }
    var showAutoAnswerDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Вызовы",
            subtitle = "SIM-карты, линии и системные параметры",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Matches Screenshot 1 ("Вызовы")
            item {
                SettingsGroupCard {
                    CallsMenuRow(
                        title = "SIM-карты и мобильные сети",
                        trailing = settings.defaultSimMode.ruLabel,
                        onClick = { showSimDialog = true }
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Переадресация",
                        trailing = if (settings.callForwardingNumber.isBlank()) "Выкл" else settings.callForwardingNumber,
                        onClick = { showForwardDialog = true }
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Ожидание вызова",
                        subtitle = "Уведомление о входящих вызовах во время разговора",
                        trailing = if (settings.callWaitingEnabled) "Вкл" else "Откл",
                        onClick = { showWaitingDialog = true }
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Входящие вызовы",
                        subtitle = "Дополнительные настройки поведения устройства при входящих вызовах",
                        onClick = onOpenIncomingCalls
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Автоответ",
                        trailing = if (settings.autoAnswerEnabled) "${settings.autoAnswerDelaySec} сек" else "Откл",
                        onClick = { showAutoAnswerDialog = true }
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Расширенные настройки",
                        onClick = onOpenAdvancedCalls
                    )
                }
            }

            // Card 2: Privacy & Feedback (Screenshot 1 bottom card)
            item {
                SettingsGroupCard {
                    CallsMenuRow(
                        title = "Конфиденциальность",
                        onClick = onOpenPrivacy
                    )
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    CallsMenuRow(
                        title = "Отзыв",
                        onClick = { showFeedbackDialog = true }
                    )
                }
            }
        }
    }

    if (showSimDialog) {
        AlertDialog(
            onDismissRequest = { showSimDialog = false },
            title = { Text("SIM-карты и мобильные сети", fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DefaultSimMode.entries.forEach { mode ->
                        val selected = settings.defaultSimMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) CornflowerBlue.copy(alpha = 0.25f) else extra.glassCardElevated)
                                .border(1.dp, if (selected) CornflowerBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                .clickable { onDefaultSim(mode); showSimDialog = false }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SimCard, null, tint = if (selected) SkyBlue else extra.subtleText, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(mode.ruLabel, color = PureWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSimDialog = false }) { Text("Закрыть") } }
        )
    }

    if (showWaitingDialog) {
        AlertDialog(
            onDismissRequest = { showWaitingDialog = false },
            title = { Text("Ожидание вызова", fontFamily = RubikFamily) },
            text = {
                SettingsToggleItem(
                    title = "Уведомлять о втором вызове",
                    subtitle = "Сигнал во время активного разговора",
                    checked = settings.callWaitingEnabled,
                    icon = Icons.Rounded.CallSplit
                ) { onToggle("call_waiting_enabled", it) }
            },
            confirmButton = { Button(onClick = { showWaitingDialog = false }) { Text("Готово") } }
        )
    }

    if (showAutoAnswerDialog) {
        AlertDialog(
            onDismissRequest = { showAutoAnswerDialog = false },
            title = { Text("Автоответ", fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsToggleItem(
                        title = "Включить автоответ",
                        subtitle = "Автоматически поднимать трубку",
                        checked = settings.autoAnswerEnabled
                    ) { onToggle("auto_answer_enabled", it) }
                    Text("Задержка перед ответом:", fontSize = 12.sp, color = extra.subtleText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 10).forEach { sec ->
                            val selected = settings.autoAnswerDelaySec == sec
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) CornflowerBlue else extra.glassCardElevated)
                                    .clickable { onAutoAnswerDelay(sec) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$sec сек", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showAutoAnswerDialog = false }) { Text("Готово") } }
        )
    }

    if (showForwardDialog) {
        var number by remember { mutableStateOf(settings.callForwardingNumber) }
        AlertDialog(
            onDismissRequest = { showForwardDialog = false },
            title = { Text("Переадресация вызовов", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Номер для переадресации") },
                    placeholder = { Text("Оставьте пустым для отключения") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onForwardingChange(number); showForwardDialog = false }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForwardDialog = false }) { Text("Отмена") }
            }
        )
    }

    if (showFeedbackDialog) {
        var feedback by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            icon = { Icon(Icons.Rounded.Feedback, null, tint = extra.skyAccent) },
            title = { Text("Отзыв для ZIORDR Studio", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("Опишите идею или проблему…") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSendFeedback(feedback.ifBlank { "Спасибо за ORETM Call!" })
                    showFeedbackDialog = false
                }) { Text("Отправить") }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun CallsMenuRow(
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
    onClick: () -> Unit
) {
    val extra = LocalOretmColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 15.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 16.sp
                )
            }
        }
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                fontSize = 13.sp,
                color = extra.subtleText,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = extra.subtleText, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun SettingsDisplayOptionsSection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onTheme: (AppThemeStyle) -> Unit = {},
    onFontScale: (Float) -> Unit = {},
    onNameFormat: (NameDisplayFormat) -> Unit,
    onSortOrder: (ContactSortOrder) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    val extra = LocalOretmColors.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }

    val fontLabel = when {
        settings.fontScale < 0.92f -> "Маленький"
        settings.fontScale < 1.08f -> "Средний"
        settings.fontScale < 1.2f -> "Крупный"
        else -> "Огромный"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Параметры отображения",
            subtitle = "Liquid Glass, тема, шрифт и контакты",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Liquid Glass toggle + caption (Screenshot 3)
            item {
                SettingsGroupCard {
                    SettingsToggleItem(
                        title = "Liquid Glass",
                        checked = settings.liquidGlassEnabled
                    ) { onToggle("liquid_glass_enabled", it) }
                }
                Text(
                    text = "Включить эффект размытия стекла, может повлиять на производительность на бюджетных устройствах.",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Theme selector + caption (Screenshot 3)
            item {
                Spacer(Modifier.height(4.dp))
                SettingsGroupCard {
                    CallsMenuRow(
                        title = "Тема отображения",
                        trailing = settings.themeStyle.displayName,
                        onClick = { showThemeDialog = true }
                    )
                }
                Text(
                    text = "Выберите режим Светлый, Тёмный или Системный, который автоматически адаптируется к вашему устройству.",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Font size selector + caption (Screenshot 3)
            item {
                Spacer(Modifier.height(4.dp))
                SettingsGroupCard {
                    CallsMenuRow(
                        title = "Размер шрифта",
                        trailing = fontLabel,
                        onClick = { showFontDialog = true }
                    )
                }
                Text(
                    text = "Настройте размер текста во всём приложении для более комфортного чтения.",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Voicemail toggle + caption (Screenshot 3)
            item {
                Spacer(Modifier.height(4.dp))
                SettingsGroupCard {
                    SettingsToggleItem(
                        title = "Голосовая почта",
                        checked = settings.showVoicemailTab
                    ) { onToggle("show_voicemail_tab", it) }
                }
                Text(
                    text = "Показать или скрыть вкладку голосовой почты в нижней навигации.",
                    fontSize = 12.sp,
                    color = extra.subtleText,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard(title = "Формат имени контакта") {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NameDisplayFormat.entries.forEach { fmt ->
                            val selected = settings.nameDisplayFormat == fmt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) CornflowerBlue else extra.glassCardElevated)
                                    .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { onNameFormat(fmt) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(fmt.ruLabel, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Сортировка списка контактов") {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ContactSortOrder.entries.forEach { order ->
                            val selected = settings.contactSortOrder == order
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) ElectricBlue else extra.glassCardElevated)
                                    .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { onSortOrder(order) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(order.ruLabel, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Внешний вид карточек") {
                    SettingsToggleItem(
                        title = "Показывать фото контактов",
                        subtitle = "Отображать аватары и инициалы в списке",
                        checked = settings.showContactPhotos,
                        icon = Icons.Rounded.Photo
                    ) { onToggle("show_contact_photos", it) }
                    SettingsToggleItem(
                        title = "Компактный режим списка",
                        subtitle = "Больше контактов помещается на одном экране",
                        checked = settings.compactContactList,
                        icon = Icons.Rounded.ViewCompact
                    ) { onToggle("compact_contact_list", it) }
                }
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Тема отображения", fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeStyle.entries.forEach { style ->
                        val selected = settings.themeStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) CornflowerBlue.copy(alpha = 0.25f) else extra.glassCardElevated)
                                .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                .clickable { onTheme(style); showThemeDialog = false }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(style.displayName, color = PureWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Закрыть") } }
        )
    }

    if (showFontDialog) {
        val options = listOf(0.88f to "Маленький", 1.0f to "Средний", 1.12f to "Крупный", 1.24f to "Огромный")
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Размер шрифта", fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { (scale, label) ->
                        val selected = fontLabel == label
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) CornflowerBlue.copy(alpha = 0.25f) else extra.glassCardElevated)
                                .border(1.dp, if (selected) SkyBlue else extra.glassBorder, RoundedCornerShape(14.dp))
                                .clickable { onFontScale(scale); showFontDialog = false }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = PureWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFontDialog = false }) { Text("Закрыть") } }
        )
    }
}

@Composable
fun SettingsPermissionsSection(
    permissions: DialerPermissionsStatus,
    onBack: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onRequestRuntimePermissions: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationAccess: () -> Unit = {}
) {
    val rows = listOf(
        PermissionChecklistRow("Звонилка по умолчанию", "ROLE_DIALER • прямые вызовы без редиректа", permissions.isDefaultDialer, Icons.Rounded.PhoneAndroid, Color(0xFF6366F1), onRequestDefaultDialer),
        PermissionChecklistRow("Контакты", "READ/WRITE_CONTACTS • синхронизация книги", permissions.readContacts, Icons.Rounded.Contacts, Color(0xFF38BDF8), onRequestRuntimePermissions),
        PermissionChecklistRow("Журнал вызовов", "READ_CALL_LOG • история звонков телефона", permissions.readCallLog, Icons.Rounded.History, Color(0xFF14B8A6), onRequestRuntimePermissions),
        PermissionChecklistRow("Телефон", "CALL_PHONE • набор напрямую из приложения", permissions.callPhone, Icons.Rounded.Call, Color(0xFF22C55E), onRequestRuntimePermissions),
        PermissionChecklistRow("Микрофон", "RECORD_AUDIO • голосовые функции и запись", permissions.recordAudio, Icons.Rounded.Mic, Color(0xFFF59E0B), onRequestRuntimePermissions),
        PermissionChecklistRow("Поверх других окон", "SYSTEM_ALERT_WINDOW • баннер входящего звонка", permissions.drawOverlays, Icons.Rounded.Layers, Color(0xFF8B5CF6), onRequestOverlayPermission),
        PermissionChecklistRow("Доступ к уведомлениям", "NotificationListener • хаб SMS, Telegram и WhatsApp", permissions.notificationAccess, Icons.Rounded.NotificationsActive, Color(0xFF3B82F6), onRequestNotificationAccess)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Разрешения",
            subtitle = "Интерактивный статус доступа Android",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingsGroupCard(title = "Системные права приложения") {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(row.color),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(row.icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(row.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(row.subtitle, fontSize = 11.sp, color = LocalOretmColors.current.subtleText, maxLines = 2)
                            }
                            if (row.granted) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SuccessGreen.copy(alpha = 0.16f))
                                        .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Есть", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CornflowerBlue)
                                        .clickable { row.onGrant() }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Выдать", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = onRequestRuntimePermissions,
                    colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = PureWhite),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Запросить все основные права", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private data class PermissionChecklistRow(
    val title: String,
    val subtitle: String,
    val granted: Boolean,
    val icon: ImageVector,
    val color: Color,
    val onGrant: () -> Unit
)
