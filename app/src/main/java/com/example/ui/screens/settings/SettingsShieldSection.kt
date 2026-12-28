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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BlockedRuleItem
import com.example.data.DialerSettings
import com.example.data.ProtectionLevel
import com.example.data.SpamCategory
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.components.SpamBadge
import com.example.ui.components.formatCallTime
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue

@Composable
fun SettingsShieldSection(
    settings: DialerSettings,
    blockedRules: List<BlockedRuleItem>,
    strings: AppStrings,
    onBack: () -> Unit,
    onProtectionLevel: (ProtectionLevel) -> Unit,
    onRefreshDb: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onAddRule: (String, String, SpamCategory) -> Unit,
    onDeleteRule: (Long) -> Unit
) {
    val extra = LocalOretmColors.current
    var pattern by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Моя защита и Блокировка",
            subtitle = "ORETM Call Shield",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cornflower-Blue Hero Shield Block
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(listOf(CornflowerBlue, ElectricBlue.copy(alpha = 0.85f)))
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(26.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = PureWhite, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ORETM Call Shield",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = PureWhite
                            )
                            Text(
                                text = "База спама обновлена: ${formatCallTime(settings.spamDbUpdatedAt)}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Уровень защиты",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProtectionLevel.entries.forEach { level ->
                            val selected = settings.protectionLevel == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) PureWhite else Color.White.copy(alpha = 0.16f))
                                    .clickable { onProtectionLevel(level) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level.ruLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color(0xFF1E222B) else PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onRefreshDb,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E222B).copy(alpha = 0.35f), contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Обновить базу спама", fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }
            }

            // Blocking Rules
            item {
                SettingsGroupCard(title = "Правила блокировки") {
                    SettingsToggleItem(
                        title = "Подтверждённые спам-организации",
                        subtitle = "Автосброс известных колл-центров (макс. уровень)",
                        checked = settings.blockVerifiedSpam,
                        icon = Icons.Rounded.Block
                    ) { onToggle("block_verified_spam", it) }
                    SettingsToggleItem(
                        title = "Номера из других стран",
                        subtitle = "Блокировать международные входящие вызовы",
                        checked = settings.blockForeignNumbers,
                        icon = Icons.Rounded.Public
                    ) { onToggle("block_foreign", it) }
                    SettingsToggleItem(
                        title = "Скрытые / неизвестные номера",
                        subtitle = "Автоблокировка вызовов без определителя",
                        checked = settings.blockHiddenNumbers,
                        icon = Icons.Rounded.VisibilityOff
                    ) { onToggle("block_hidden", it) }
                    SettingsToggleItem(
                        title = "Номера не из телефонной книги",
                        subtitle = "Принимать звонки только от сохранённых контактов",
                        checked = settings.blockNonContacts,
                        icon = Icons.Rounded.Contacts
                    ) { onToggle("block_non_contacts", it) }
                }
            }

            // Blacklist Editor
            item {
                SettingsGroupCard(title = "Чёрный список (${blockedRules.size})") {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pattern,
                                onValueChange = { pattern = it },
                                placeholder = { Text("Номер или код (+49…)", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (pattern.isNotBlank()) {
                                        onAddRule(pattern, label.ifBlank { "Спам" }, SpamCategory.SPAM)
                                        pattern = ""
                                        label = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = PureWhite),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Добавить", tint = PureWhite)
                            }
                        }
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            placeholder = { Text("Комментарий (например, Реклама)", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (blockedRules.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.glassCardElevated.copy(alpha = 0.7f))
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Чёрный список пуст — добавьте номер или префикс выше",
                                    fontSize = 12.sp,
                                    color = extra.subtleText
                                )
                            }
                        }
                        blockedRules.forEach { rule ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.glassCardElevated)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rule.pattern, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Spacer(Modifier.width(6.dp))
                                        SpamBadge(rule.category, strings)
                                    }
                                    Text(rule.label, fontSize = 12.sp, color = extra.subtleText)
                                }
                                IconButton(onClick = { onDeleteRule(rule.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }

            // Protection Notifications
            item {
                SettingsGroupCard(title = "Уведомления защиты") {
                    SettingsToggleItem(
                        title = "О заблокированных звонках",
                        subtitle = "Показывать тихое уведомление с номером и причиной",
                        checked = settings.notifyBlockedCalls,
                        icon = Icons.Rounded.NotificationsActive
                    ) { onToggle("notify_blocked_calls", it) }
                    SettingsToggleItem(
                        title = "О заблокированных SMS",
                        subtitle = "Помещать спам-сообщения в отдельный журнал",
                        checked = settings.notifyBlockedSms,
                        icon = Icons.Rounded.Sms
                    ) { onToggle("notify_blocked_sms", it) }
                }
            }
        }
    }
}
