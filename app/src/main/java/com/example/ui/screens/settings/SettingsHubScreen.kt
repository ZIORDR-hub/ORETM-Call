package com.example.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneCallback
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentPreset
import com.example.data.AppLanguage
import com.example.data.AppThemeStyle
import com.example.data.BlockedRuleItem
import com.example.data.CallBackgroundMode
import com.example.data.ContactSortOrder
import com.example.data.DefaultSimMode
import com.example.data.DialerFeedbackMode
import com.example.data.DialerSettings
import com.example.data.FlashAlertMode
import com.example.data.IncomingAnswerStyle
import com.example.data.IncomingDisplayStyle
import com.example.data.KeypadStyle
import com.example.data.NameDisplayFormat
import com.example.data.ProtectionLevel
import com.example.data.SettingsSection
import com.example.data.SpamCategory
import com.example.telecom.DialerPermissionsStatus
import com.example.ui.components.SettingsActionItem
import com.example.ui.components.SettingsGroupCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SuccessGreen

private data class SearchableSettingEntry(
    val title: String,
    val subtitle: String,
    val section: SettingsSection?,
    val icon: ImageVector,
    val tint: Color,
    val keywords: String,
    val opensBgEditor: Boolean = false
)

@Composable
fun SettingsHubScreen(
    settings: DialerSettings,
    permissions: DialerPermissionsStatus,
    blockedRules: List<BlockedRuleItem>,
    cacheSizeText: String,
    fakeCallCountdownSec: Int?,
    strings: AppStrings,
    onLogoTap: () -> Unit,
    onOpenCallBgEditor: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onRequestPermissions: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationAccess: () -> Unit = {},
    onPickGalleryPhoto: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onProtectionLevel: (ProtectionLevel) -> Unit,
    onRefreshSpamDb: () -> Unit,
    onAddRule: (String, String, SpamCategory) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onFeedbackMode: (DialerFeedbackMode) -> Unit,
    onSpeedDialChange: (String, String) -> Unit,
    onTestTts: () -> Unit,
    onSaveSmsTemplates: (List<String>) -> Unit,
    onResetQuickReplies: () -> Unit,
    onFlashAlertMode: (FlashAlertMode) -> Unit,
    onAutoAnswerDelay: (Int) -> Unit,
    onAnswerStyle: (IncomingAnswerStyle) -> Unit,
    onDisplayStyle: (IncomingDisplayStyle) -> Unit,
    onDefaultSim: (DefaultSimMode) -> Unit,
    onForwardingChange: (String) -> Unit,
    onNameFormat: (NameDisplayFormat) -> Unit,
    onSortOrder: (ContactSortOrder) -> Unit,
    onScheduleFakeCall: (String, String, Int, Int) -> Unit,
    onCancelFakeCall: () -> Unit,
    onTheme: (AppThemeStyle) -> Unit,
    onAccent: (AccentPreset) -> Unit,
    onCallBg: (CallBackgroundMode) -> Unit,
    onKeypadStyle: (KeypadStyle) -> Unit,
    onFontScale: (Float) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onRingtone: (String) -> Unit,
    onSmsTone: (String) -> Unit,
    onUpdateMyPhone: (String) -> Unit,
    onClearCache: () -> Unit,
    onExportBackup: () -> Unit,
    onExportVcf: () -> Unit = {},
    onImportVcf: () -> Unit = {},
    onExportJsonFile: () -> Unit = {},
    onImportJsonFile: () -> Unit = {},
    onQuietHoursWindow: (Int, Int) -> Unit = { _, _ -> },
    onCallbackReminderMinutes: (Int) -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    var activeSection by remember { mutableStateOf(SettingsSection.HUB) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = activeSection != SettingsSection.HUB) {
        activeSection = SettingsSection.HUB
    }

    val searchIndex = remember {
        listOf(
            SearchableSettingEntry("Фон звонка (Конструктор)", "Библиотека, цвет, градиент, фото и blur", null, Icons.Rounded.Wallpaper, Color(0xFF38BDF8), "фон звонка редактор конструктор градиент blur фото", opensBgEditor = true),
            SearchableSettingEntry("Входящие звонки", "Слайдер, тихие часы и защита кармана", SettingsSection.INCOMING_CALLS, Icons.Rounded.PhoneCallback, Color(0xFF6366F1), "входящие слайдер кнопки баннер гарнитура bluetooth тихие часы карман приближение"),
            SearchableSettingEntry("Поддельные звонки (Fake Call)", "Симулятор входящего вызова по таймеру", SettingsSection.FAKE_CALL, Icons.Rounded.RecordVoiceOver, Color(0xFF22C55E), "поддельный fake call таймер розыгрыш встреча"),
            SearchableSettingEntry("Оповещения о звонках", "Вибрация, звук DTMF, световые оповещения и TTS", SettingsSection.CALL_ALERTS, Icons.Rounded.NotificationsActive, Color(0xFFFF5C77), "оповещения вибрация dtmf вспышка световые tts"),
            SearchableSettingEntry("Быстрые ответы", "Редактируемые SMS и сброс настроек", SettingsSection.QUICK_REPLIES, Icons.AutoMirrored.Rounded.Message, Color(0xFFFACC15), "быстрые ответы sms шаблоны сброс"),
            SearchableSettingEntry("Вызовы и учётные записи", "SIM-карты, переадресация, ожидание, автоответ, отзыв", SettingsSection.CALL_ACCOUNTS, Icons.Rounded.SimCard, Color(0xFF14B8A6), "вызовы sim сим учетные записи переадресация ожидание автоответ отзыв"),
            SearchableSettingEntry("Параметры отображения", "Liquid Glass, тема, размер шрифта, голосовая почта", SettingsSection.DISPLAY_OPTIONS, Icons.Rounded.Brush, Color(0xFFA855F7), "отображение liquid glass тема шрифт голосовая почта имя фамилия"),
            SearchableSettingEntry("Разрешения", "Звонилка по умолчанию, Контакты, Журнал, Поверх окон", SettingsSection.PERMISSIONS, Icons.Rounded.Shield, Color(0xFF818CF8), "разрешения права overlay контакты микрофон"),
            SearchableSettingEntry("Защита и заблокированные номера", "ORETM Call Shield и чёрный список", SettingsSection.SHIELD, Icons.Rounded.Block, Color(0xFFF43F5E), "защита спам блок shield черный список"),
            SearchableSettingEntry("Caller ID, перезвон и быстрый набор", "Авто-перезвон, напоминания 15/30/60 и After-Call", SettingsSection.CALLS, Icons.Rounded.Call, Color(0xFFFB7185), "video caller id after call быстрый набор перезвон напоминание занято"),
            SearchableSettingEntry("Звук, вибрация, темы и VCF/JSON", "8 акцентов, 11 языков, экспорт и импорт контактов", SettingsSection.APPEARANCE, Icons.Rounded.Palette, Color(0xFFF59E0B), "звук вибрация мелодия тема акцент язык бэкап vcf json импорт экспорт"),
            SearchableSettingEntry("Центр конфиденциальности", "Proton Style, экспорт данных и мой номер", SettingsSection.PRIVACY, Icons.Rounded.Lock, Color(0xFF5B8DEF), "приватность proton политика данные"),
            SearchableSettingEntry("О приложении ORETM Call", "ZIORDR Studio • 3 тапа для Dev Menu", SettingsSection.ABOUT, Icons.Rounded.Info, Color(0xFF94A3B8), "о приложении версия ziordr")
        )
    }

    AnimatedContent(
        targetState = activeSection,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
        modifier = modifier.fillMaxSize(),
        label = "settings_section"
    ) { section ->
        when (section) {
            SettingsSection.CALL_ALERTS -> SettingsCallAlertsSection(
                settings = settings,
                onBack = { activeSection = SettingsSection.HUB },
                onToggle = onToggle,
                onFlashAlertMode = onFlashAlertMode,
                onTestTts = onTestTts
            )
            SettingsSection.QUICK_REPLIES -> SettingsQuickRepliesSection(
                settings = settings,
                onBack = { activeSection = SettingsSection.HUB },
                onToggleEnabled = { onToggle("quick_replies_enabled", it) },
                onSaveTemplates = onSaveSmsTemplates,
                onReset = onResetQuickReplies
            )
            SettingsSection.INCOMING_CALLS -> SettingsIncomingCallsSection(
                settings = settings,
                onBack = { activeSection = SettingsSection.HUB },
                onAnswerStyle = onAnswerStyle,
                onDisplayStyle = onDisplayStyle,
                onQuietHoursWindow = onQuietHoursWindow,
                onToggle = onToggle
            )
            SettingsSection.FAKE_CALL -> SettingsFakeCallSection(
                countdownSec = fakeCallCountdownSec,
                onBack = { activeSection = SettingsSection.HUB },
                onScheduleFakeCall = onScheduleFakeCall,
                onCancelCountdown = onCancelFakeCall
            )
            SettingsSection.CALL_ACCOUNTS -> SettingsCallAccountsSection(
                settings = settings,
                onBack = { activeSection = SettingsSection.HUB },
                onDefaultSim = onDefaultSim,
                onToggle = onToggle,
                onAutoAnswerDelay = onAutoAnswerDelay,
                onForwardingChange = onForwardingChange,
                onOpenIncomingCalls = { activeSection = SettingsSection.INCOMING_CALLS },
                onOpenAdvancedCalls = { activeSection = SettingsSection.CALLS },
                onOpenPrivacy = { activeSection = SettingsSection.PRIVACY },
                onSendFeedback = { msg -> onShowMessage("Спасибо! Отзыв сохранён: $msg") }
            )
            SettingsSection.DISPLAY_OPTIONS -> SettingsDisplayOptionsSection(
                settings = settings,
                onBack = { activeSection = SettingsSection.HUB },
                onTheme = onTheme,
                onFontScale = onFontScale,
                onNameFormat = onNameFormat,
                onSortOrder = onSortOrder,
                onToggle = onToggle
            )
            SettingsSection.PERMISSIONS -> SettingsPermissionsSection(
                permissions = permissions,
                onBack = { activeSection = SettingsSection.HUB },
                onRequestDefaultDialer = onRequestDefaultDialer,
                onRequestRuntimePermissions = onRequestPermissions,
                onRequestOverlayPermission = onRequestOverlayPermission,
                onRequestNotificationAccess = onRequestNotificationAccess
            )
            SettingsSection.SHIELD -> SettingsShieldSection(
                settings = settings, blockedRules = blockedRules, strings = strings,
                onBack = { activeSection = SettingsSection.HUB },
                onProtectionLevel = onProtectionLevel, onRefreshDb = onRefreshSpamDb,
                onToggle = onToggle, onAddRule = onAddRule, onDeleteRule = onDeleteRule
            )
            SettingsSection.CALLS -> SettingsCallsSection(
                settings = settings, onBack = { activeSection = SettingsSection.HUB },
                onToggle = onToggle, onFeedbackMode = onFeedbackMode,
                onSpeedDialChange = onSpeedDialChange, onTestTts = onTestTts,
                onSaveSmsTemplates = onSaveSmsTemplates,
                onCallbackReminderMinutes = onCallbackReminderMinutes
            )
            SettingsSection.APPEARANCE -> SettingsAppearanceSection(
                settings = settings, cacheSizeText = cacheSizeText,
                onBack = { activeSection = SettingsSection.HUB },
                onToggle = onToggle, onTheme = onTheme, onAccent = onAccent,
                onCallBg = onCallBg, onPickPhoto = onPickGalleryPhoto,
                onKeypadStyle = onKeypadStyle, onFontScale = onFontScale,
                onLanguage = onLanguage, onRingtone = onRingtone, onSmsTone = onSmsTone,
                onAddShortcut = { onShowMessage("Ярлык «$it» добавлен") },
                onClearCache = onClearCache, onExportBackup = onExportBackup,
                onExportVcf = onExportVcf, onImportVcf = onImportVcf,
                onExportJsonFile = onExportJsonFile, onImportJsonFile = onImportJsonFile
            )
            SettingsSection.PRIVACY -> SettingsPrivacySection(
                settings = settings, onBack = { activeSection = SettingsSection.HUB },
                onToggle = onToggle, onExportData = onExportJsonFile,
                onExportVcf = onExportVcf, onImportVcf = onImportVcf,
                onImportJson = onImportJsonFile,
                onUpdatePhone = onUpdateMyPhone, onShowMessage = onShowMessage
            )
            SettingsSection.ABOUT -> SettingsAboutSection(
                onBack = { activeSection = SettingsSection.HUB },
                onLogoTap = onLogoTap,
                onShowMessage = onShowMessage
            )
            SettingsSection.HUB -> {
                val filteredResults = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    if (q.isEmpty()) emptyList()
                    else searchIndex.filter {
                        it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) || it.keywords.contains(q)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Настройки",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // Live Search
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Поиск по настройкам…", color = extra.subtleText, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = extra.skyAccent) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, null, tint = extra.subtleText)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extra.glassCard,
                                unfocusedContainerColor = extra.glassCard,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extra.glassBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("settings_search_input")
                        )
                    }

                    if (filteredResults.isNotEmpty() || searchQuery.isNotBlank()) {
                        if (filteredResults.isEmpty()) {
                            item {
                                Text(
                                    text = "Ничего не найдено по запросу «$searchQuery»",
                                    color = extra.subtleText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(filteredResults, key = { it.title }) { entry ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(extra.glassCard)
                                        .border(1.dp, extra.glassBorder, RoundedCornerShape(20.dp))
                                        .padding(horizontal = 12.dp)
                                ) {
                                    SettingsActionItem(entry.title, entry.subtitle, entry.icon, entry.tint) {
                                        if (entry.opensBgEditor) onOpenCallBgEditor()
                                        else entry.section?.let { activeSection = it }
                                    }
                                }
                            }
                        }
                    } else {
                        // ORETM ID Card with new app icon
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(Brush.linearGradient(listOf(CornflowerBlue.copy(alpha = 0.28f), extra.glassCard)))
                                    .border(1.dp, CornflowerBlue.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                                    .clickable { onLogoTap() }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_oretm_call_icon),
                                    contentDescription = "ORETM Call",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ORETM ID", fontFamily = RubikFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text(settings.myPhoneNumber, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = extra.skyAccent)
                                    Text("ZIORDR Studio • Защита: ${settings.protectionLevel.ruLabel}", fontSize = 11.sp, color = extra.subtleText)
                                }
                            }
                        }

                        // Quick Default Dialer & Permissions strip
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MiniStatusButton(
                                    title = if (permissions.isDefaultDialer) "Dialer ✓" else "По умолчанию",
                                    active = permissions.isDefaultDialer,
                                    icon = if (permissions.isDefaultDialer) Icons.Rounded.CheckCircle else Icons.Rounded.PhoneAndroid,
                                    onClick = onRequestDefaultDialer,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatusButton(
                                    title = if (permissions.allCoreGranted) "Доступы ✓" else "Разрешения",
                                    active = permissions.allCoreGranted,
                                    icon = if (permissions.allCoreGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                                    onClick = { activeSection = SettingsSection.PERMISSIONS },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Group 1: Звонки (Screenshots 1 & 2 style)
                        item {
                            SettingsGroupCard(title = "Звонки") {
                                SettingsActionItem(
                                    title = "Входящие звонки",
                                    subtitle = "${settings.incomingAnswerStyle.ruLabel} • ${settings.incomingDisplayStyle.ruLabel}",
                                    icon = Icons.Rounded.PhoneCallback,
                                    iconTint = Color(0xFF6E7BF2)
                                ) { activeSection = SettingsSection.INCOMING_CALLS }

                                SettingsActionItem(
                                    title = "Оповещения о звонках",
                                    subtitle = "Вибрация, DTMF и световые оповещения (${settings.flashAlertMode.ruLabel})",
                                    icon = Icons.Rounded.NotificationsActive,
                                    iconTint = Color(0xFFFF5C77)
                                ) { activeSection = SettingsSection.CALL_ALERTS }

                                SettingsActionItem(
                                    title = "Поддельные звонки",
                                    subtitle = if (fakeCallCountdownSec != null) "Зазвонит через $fakeCallCountdownSec сек…" else "Таймер: 5 сек, 15 сек, 1 мин",
                                    icon = Icons.Rounded.RecordVoiceOver,
                                    iconTint = Color(0xFF34C759)
                                ) { activeSection = SettingsSection.FAKE_CALL }
                            }
                        }

                        // Group 2: Система
                        item {
                            SettingsGroupCard(title = "Система") {
                                SettingsActionItem(
                                    title = "Звук и вибрация",
                                    subtitle = "Мелодии, вспышка, темы, акценты и кэш",
                                    icon = Icons.Rounded.VolumeUp,
                                    iconTint = Color(0xFFFF9F0A)
                                ) { activeSection = SettingsSection.APPEARANCE }

                                SettingsActionItem(
                                    title = "Учётные записи звонков",
                                    subtitle = "${settings.defaultSimMode.ruLabel} • Переадресация, автоответ, отзыв",
                                    icon = Icons.Rounded.SimCard,
                                    iconTint = Color(0xFF2DD4BF)
                                ) { activeSection = SettingsSection.CALL_ACCOUNTS }

                                SettingsActionItem(
                                    title = "Быстрые ответы",
                                    subtitle = if (settings.quickRepliesEnabled) "${settings.smsTemplates.size} шаблонов SMS" else "Отключено",
                                    icon = Icons.AutoMirrored.Rounded.Message,
                                    iconTint = Color(0xFFFACC15)
                                ) { activeSection = SettingsSection.QUICK_REPLIES }

                                SettingsActionItem(
                                    title = "Заблокированные номера",
                                    subtitle = "ORETM Shield (${settings.protectionLevel.ruLabel}) • ${blockedRules.size} правил",
                                    icon = Icons.Rounded.Block,
                                    iconTint = Color(0xFFFF6B6B)
                                ) { activeSection = SettingsSection.SHIELD }
                            }
                        }

                        // Group 3: Внешний вид
                        item {
                            SettingsGroupCard(title = "Внешний вид") {
                                SettingsActionItem(
                                    title = "Параметры отображения",
                                    subtitle = "Liquid Glass • ${settings.themeStyle.displayName} • ${settings.nameDisplayFormat.ruLabel}",
                                    icon = Icons.Rounded.Brush,
                                    iconTint = Color(0xFFA78BFA)
                                ) { activeSection = SettingsSection.DISPLAY_OPTIONS }

                                SettingsActionItem(
                                    title = "Фон звонка",
                                    subtitle = "Конструктор: библиотека, цвет, градиент, фото, blur",
                                    icon = Icons.Rounded.Wallpaper,
                                    iconTint = Color(0xFF38BDF8),
                                    onClick = onOpenCallBgEditor
                                )

                                SettingsActionItem(
                                    title = "Язык",
                                    subtitle = "${settings.language.flag} ${settings.language.nativeName}",
                                    icon = Icons.Rounded.Translate,
                                    iconTint = Color(0xFFFB923C)
                                ) { activeSection = SettingsSection.APPEARANCE }
                            }
                        }

                        // Group 4: Основные
                        item {
                            SettingsGroupCard(title = "Основные") {
                                SettingsActionItem(
                                    title = "Разрешения",
                                    subtitle = "Статус прав Android и оверлей",
                                    icon = Icons.Rounded.Shield,
                                    iconTint = Color(0xFF818CF8)
                                ) { activeSection = SettingsSection.PERMISSIONS }

                                SettingsActionItem(
                                    title = "Политика конфиденциальности",
                                    subtitle = "Proton Style • Локальное хранение и экспорт",
                                    icon = Icons.Rounded.Lock,
                                    iconTint = Color(0xFF3B82F6)
                                ) { activeSection = SettingsSection.PRIVACY }

                                SettingsActionItem(
                                    title = "О приложении ORETM Call",
                                    subtitle = "ZIORDR Studio • Версия 2.5.0 Pro",
                                    icon = Icons.Rounded.Info,
                                    iconTint = Color(0xFF94A3B8)
                                ) { activeSection = SettingsSection.ABOUT }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatusButton(
    title: String,
    active: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    val tint = if (active) SuccessGreen else extra.skyAccent
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) SuccessGreen.copy(alpha = 0.14f) else extra.glassCard)
            .border(1.dp, if (active) SuccessGreen.copy(alpha = 0.45f) else extra.glassBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
