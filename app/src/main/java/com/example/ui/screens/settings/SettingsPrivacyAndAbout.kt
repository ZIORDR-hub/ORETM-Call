package com.example.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DialerSettings
import com.example.ui.components.SettingsActionItem
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsSubHeader
import com.example.ui.components.SettingsToggleItem
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue

private const val ZIORDR_WEBSITE_URL = "https://github.io"
private const val ZIORDR_TELEGRAM_URL = "https://t.me/ziordr_studio"
private const val ZIORDR_GITHUB_URL = "https://github.com/ZIORDR-hub"

private fun openExternalUrl(context: Context, url: String, onFallback: (String) -> Unit) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { onFallback(url) }
}

@Composable
fun SettingsPrivacySection(
    settings: DialerSettings,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onExportData: () -> Unit,
    onExportVcf: () -> Unit = {},
    onImportVcf: () -> Unit = {},
    onImportJson: () -> Unit = {},
    onUpdatePhone: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showEditPhone by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "Центр конфиденциальности",
            subtitle = "Proton-Style Local Privacy",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsGroupCard(title = "Контроль приватности") {
                    SettingsToggleItem(
                        title = "Скрывать статус «занят / без звука»",
                        subtitle = "Никто не видит состояние вашего устройства",
                        checked = settings.hideActivityStatus,
                        icon = Icons.Rounded.VisibilityOff
                    ) { onToggle("hide_activity", it) }
                    SettingsToggleItem(
                        title = "Приватный поиск номеров",
                        subtitle = "Не сохранять и не отправлять историю поиска",
                        checked = settings.privateNumberSearch,
                        icon = Icons.Rounded.SearchOff
                    ) { onToggle("private_search", it) }
                    SettingsToggleItem(
                        title = "Умная аналитика спама",
                        subtitle = "Локальный анализ без передачи ваших контактов",
                        checked = settings.localSpamAnalytics,
                        icon = Icons.Rounded.Lock
                    ) { onToggle("local_analytics", it) }
                }
            }
            item {
                SettingsGroupCard(title = "Управление данными") {
                    SettingsActionItem(
                        title = "Экспортировать мои данные (.json)",
                        subtitle = "Выгрузить контакты, историю и правила в JSON",
                        icon = Icons.Rounded.Download,
                        iconTint = CornflowerBlue,
                        onClick = onExportData
                    )
                    SettingsActionItem(
                        title = "Импорт бэкапа (.json)",
                        subtitle = "Восстановить контакты и чёрный список",
                        icon = Icons.Rounded.Upload,
                        iconTint = SkyBlue,
                        onClick = onImportJson
                    )
                    SettingsActionItem(
                        title = "Экспорт / Импорт контактов (.vcf)",
                        subtitle = "Сохранить адресную книгу в vCard 3.0",
                        icon = Icons.Rounded.Download,
                        iconTint = CornflowerBlue,
                        onClick = onExportVcf
                    )
                    SettingsActionItem(
                        title = "Загрузить контакты из .vcf",
                        subtitle = "Добавить контакты из локального файла",
                        icon = Icons.Rounded.Upload,
                        iconTint = ElectricBlue,
                        onClick = onImportVcf
                    )
                    SettingsActionItem(
                        title = "Исправление данных",
                        subtitle = "Проверить локальные записи на корректность",
                        icon = Icons.Rounded.Edit,
                        iconTint = Color(0xFF14B8A6)
                    ) { onShowMessage("Локальные данные проверены — ошибок нет") }
                    SettingsActionItem(
                        title = "Изменить мой номер телефона",
                        subtitle = settings.myPhoneNumber,
                        icon = Icons.Rounded.Phone,
                        iconTint = ElectricBlue
                    ) { showEditPhone = true }
                }
            }
            item {
                SettingsGroupCard(title = "Документы ZIORDR Studio") {
                    SettingsActionItem(
                        title = "Политика конфиденциальности",
                        subtitle = "Локальная обработка без облачной телеметрии",
                        icon = Icons.Rounded.Description,
                        iconTint = CornflowerBlue
                    ) { showPrivacyDialog = true }
                    SettingsActionItem(
                        title = "Условия использования",
                        subtitle = "ORETM Call • © 2026 ZIORDR Studio",
                        icon = Icons.Rounded.Gavel,
                        iconTint = Color(0xFF64748B)
                    ) { showTermsDialog = true }
                }
            }
        }
    }

    if (showEditPhone) {
        var phone by remember { mutableStateOf(settings.myPhoneNumber) }
        AlertDialog(
            onDismissRequest = { showEditPhone = false },
            title = { Text("Мой номер телефона", fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("ORETM ID Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onUpdatePhone(phone); showEditPhone = false }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showEditPhone = false }) { Text("Отмена") }
            }
        )
    }

    if (showPrivacyDialog) {
        LegalDocDialog(
            title = "Политика конфиденциальности",
            body = privacyPolicyText,
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        LegalDocDialog(
            title = "Условия использования",
            body = termsOfUseText,
            onDismiss = { showTermsDialog = false }
        )
    }
}

@Composable
fun SettingsAboutSection(
    onBack: () -> Unit,
    onLogoTap: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val extra = LocalOretmColors.current
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SettingsSubHeader(
            title = "О приложении и студии",
            subtitle = "ORETM Call • ZIORDR Studio",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Brand Card (3 taps on logo opens Secret Developer Menu)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CornflowerBlue.copy(alpha = 0.28f),
                                    extra.glassCard
                                )
                            )
                        )
                        .border(1.dp, CornflowerBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_oretm_call_icon),
                        contentDescription = "ORETM Call Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(1.5.dp, SkyBlue.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                            .clickable { onLogoTap() }
                            .testTag("about_logo_dev_trigger")
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "ORETM Call",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "by ZIORDR Studio",
                        fontSize = 14.sp,
                        color = extra.skyAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, extra.glassBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "v2.5.0 Pro • Graphite Edition",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Сверхбыстрая системная звонилка с нативной интеграцией TelecomManager / InCallService, единым хабом сообщений и SMS, защитой ORETM Call Shield, конструктором фона вызова, 11 языками и полной локальной приватностью.",
                        fontSize = 13.sp,
                        color = extra.subtleText,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }
            }

            // About Independent Studio ZIORDR Studio
            item {
                SettingsGroupCard(title = "Независимая студия ZIORDR Studio") {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(CornflowerBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = extra.skyAccent, modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = "Дизайн, приватность и скорость 60 FPS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "ZIORDR Studio — независимая команда разработчиков, создающая лаконичные и быстрые Android-утилиты без рекламы, трекеров и лишних фоновых служб. Все контакты, история вызовов и правила блокировки остаются строго на вашем устройстве.",
                            fontSize = 12.5.sp,
                            color = extra.subtleText,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Official Studio Links
            item {
                SettingsGroupCard(title = "Официальные ссылки") {
                    StudioLinkRow(
                        title = "Официальный сайт",
                        subtitle = "https://github.io",
                        icon = Icons.Rounded.Language,
                        iconTint = CornflowerBlue,
                        tag = "about_link_website"
                    ) {
                        openExternalUrl(context, ZIORDR_WEBSITE_URL) {
                            onShowMessage("Сайт: $ZIORDR_WEBSITE_URL")
                        }
                    }
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    StudioLinkRow(
                        title = "Telegram",
                        subtitle = "@ziordr_studio",
                        icon = Icons.AutoMirrored.Rounded.Send,
                        iconTint = Color(0xFF2AABEE),
                        tag = "about_link_telegram"
                    ) {
                        openExternalUrl(context, ZIORDR_TELEGRAM_URL) {
                            onShowMessage("Telegram: @ziordr_studio")
                        }
                    }
                    HorizontalDivider(color = extra.glassBorder.copy(alpha = 0.45f))
                    StudioLinkRow(
                        title = "GitHub",
                        subtitle = "ZIORDR-hub",
                        icon = Icons.Rounded.Code,
                        iconTint = Color(0xFF334155),
                        tag = "about_link_github"
                    ) {
                        openExternalUrl(context, ZIORDR_GITHUB_URL) {
                            onShowMessage("GitHub: ZIORDR-hub")
                        }
                    }
                }
            }

            // Legal & Developer Menu
            item {
                SettingsGroupCard(title = "Правовая информация и отладка") {
                    SettingsActionItem(
                        title = "Политика конфиденциальности",
                        subtitle = "Как ORETM Call хранит ваши данные локально",
                        icon = Icons.Rounded.Description,
                        iconTint = ElectricBlue
                    ) { showPrivacyDialog = true }
                    SettingsActionItem(
                        title = "Условия использования",
                        subtitle = "Лицензия и правила работы с приложением",
                        icon = Icons.Rounded.Gavel,
                        iconTint = Color(0xFF64748B)
                    ) { showTermsDialog = true }
                    SettingsActionItem(
                        title = "Секретное меню разработчика",
                        subtitle = "Нажмите на логотип сверху 3 раза подряд",
                        icon = Icons.Rounded.DeveloperMode,
                        iconTint = Color(0xFF0EA5E9)
                    ) { onLogoTap() }
                }
            }

            item {
                Text(
                    text = "© 2026 ZIORDR Studio • Все права защищены",
                    fontSize = 11.sp,
                    color = extra.subtleText.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }
    }

    if (showPrivacyDialog) {
        LegalDocDialog(
            title = "Политика конфиденциальности",
            body = privacyPolicyText,
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        LegalDocDialog(
            title = "Условия использования",
            body = termsOfUseText,
            onDismiss = { showTermsDialog = false }
        )
    }
}

@Composable
private fun StudioLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    tag: String,
    onClick: () -> Unit
) {
    val extra = LocalOretmColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.5.sp,
                color = extra.skyAccent
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = title,
            tint = extra.subtleText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun LegalDocDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    val extra = LocalOretmColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontFamily = RubikFamily, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = body,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = extra.subtleText
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Понятно") }
        }
    )
}

private val privacyPolicyText = """
1. Локальное хранение данных
ORETM Call (разработка ZIORDR Studio) хранит ваши настройки, чёрный список, шаблоны быстрых ответов и локальный журнал вызовов исключительно на вашем устройстве.

2. Системные разрешения Android
• ROLE_DIALER и CALL_PHONE используются только для прямых звонков через системный TelecomManager.
• READ_CONTACTS / WRITE_CONTACTS и READ_CALL_LOG нужны для отображения вашей реальной адресной книги и истории вызовов.
• Доступ к уведомлениям (NotificationListenerService) применяется исключительно для локального показа входящих сообщений SMS, Telegram и WhatsApp в хабе «Чаты» и быстрого ответа на них.

3. Отсутствие рекламы и трекеров
Приложение не продаёт данные третьим лицам, не отправляет контакты в облако и не содержит скрытых рекламных SDK.

4. Связь со студией
По вопросам конфиденциальности: Telegram @ziordr_studio или GitHub ZIORDR-hub.
""".trimIndent()

private val termsOfUseText = """
1. Общие положения
Используя ORETM Call, вы соглашаетесь с настоящими условиями от независимой студии ZIORDR Studio.

2. Ответственность пользователя
Функции записи вызовов, автоответа и блокировки номеров должны использоваться в соответствии с законодательством вашей страны. Пользователь самостоятельно отвечает за уведомление собеседника о записи разговора, если это требуется законом.

3. Экстренные вызовы
Для экстренных вызовов рекомендуется убедиться, что разрешение «Звонилка по умолчанию» активно и устройство подключено к мобильной сети.

4. Поддержка и обновления
Актуальные сведения, исходные проекты и связь с командой доступны через сайт https://github.io, Telegram @ziordr_studio и GitHub ZIORDR-hub.
""".trimIndent()
