package com.example.data

enum class CallType {
    INCOMING,
    OUTGOING,
    MISSED,
    BLOCKED
}

enum class SpamCategory {
    NONE,
    SPAM,
    BANK,
    ADS,
    HIDDEN
}

enum class ProtectionLevel(val ruLabel: String, val enLabel: String) {
    OFF("Выкл.", "Off"),
    BASIC("Базовая", "Basic"),
    MAXIMUM("Максимальная", "Maximum")
}

enum class DialerFeedbackMode(val ruLabel: String, val enLabel: String) {
    SOUND_VIBRATE("Звук и вибрация", "Sound & Vibrate"),
    VIBRATE_ONLY("Только вибрация", "Vibrate only"),
    SILENT("Без звука", "Silent")
}

enum class AppThemeStyle(val displayName: String) {
    SYSTEM("Система"),
    OBSIDIAN_PRO("Васильковый графит"),
    AMOLED_BLACK("AMOLED Black"),
    GLASS_LIGHT("Небесный светлый")
}

enum class CallBackgroundMode(val id: String, val ruLabel: String = "") {
    GRADIENT_3D("gradient_3d", "Васильковый космос"),
    NEON_PARTICLES("neon_particles", "Графитовый неон"),
    AURORA("aurora", "Северное сияние"),
    PULSE_WAVES("pulse_waves", "Волны"),
    SOLID_COLOR("solid_color", "Цвет"),
    CUSTOM_GRADIENT("custom_gradient", "Градиент"),
    CUSTOM_PHOTO("custom_photo", "Фото")
}

enum class IncomingAnswerStyle(val ruLabel: String) {
    SLIDER("Слайдер"),
    TWO_BUTTONS("Две кнопки")
}

enum class IncomingDisplayStyle(val ruLabel: String) {
    FULLSCREEN("На весь экран"),
    BANNER("Всплывающий баннер")
}

enum class DefaultSimMode(val ruLabel: String) {
    SIM_1("SIM 1"),
    SIM_2("SIM 2"),
    ASK_ALWAYS("Спрашивать всегда")
}

enum class NameDisplayFormat(val ruLabel: String) {
    FIRST_LAST("Имя Фамилия"),
    LAST_FIRST("Фамилия Имя")
}

enum class ContactSortOrder(val ruLabel: String) {
    BY_FIRST_NAME("По имени"),
    BY_LAST_NAME("По фамилии")
}

data class CallBackgroundConfig(
    val mode: CallBackgroundMode = CallBackgroundMode.GRADIENT_3D,
    val solidColorHex: Long = 0xFF1E2942,
    val gradientStartHex: Long = 0xFF5B8DEF,
    val gradientEndHex: Long = 0xFF141B2D,
    val customPhotoUri: String = "",
    val blurAmount: Float = 0f
)

enum class KeypadStyle(val displayNameKey: String) {
    HYPEROS_GLASS("glass"),
    IOS_CIRCLE("circle"),
    PIXEL_OVAL("pill")
}

enum class AccentPreset(val label: String, val hex: Long) {
    CORNFLOWER("Cornflower", 0xFF5B8DEF),
    ELECTRIC_BLUE("Electric", 0xFF3B82F6),
    SKY_BLUE("Sky Blue", 0xFF38BDF8),
    EMERALD("Emerald", 0xFF00D2B8),
    NEON_VIOLET("Violet", 0xFF8B5CF6),
    SOLAR_GOLD("Gold", 0xFFF59E0B),
    CRIMSON("Crimson", 0xFFFF4D5A),
    SILVER("Silver", 0xFFCBD5E1)
}

enum class AppLanguage(val code: String, val nativeName: String, val flag: String) {
    RU("ru", "Русский", "🇷🇺"),
    EN("en", "English", "🇬🇧"),
    DE("de", "Deutsch", "🇩🇪"),
    MS("ms", "Bahasa Melayu", "🇲🇾"),
    ZH("zh", "中文", "🇨🇳"),
    ES("es", "Español", "🇪🇸"),
    FR("fr", "Français", "🇫🇷"),
    IT("it", "Italiano", "🇮🇹"),
    TR("tr", "Türkçe", "🇹🇷"),
    AR("ar", "العربية", "🇸🇦"),
    JA("ja", "日本語", "🇯🇵");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: RU
    }
}

enum class RecentsFilter {
    ALL,
    MISSED,
    OUTGOING,
    INCOMING,
    BLOCKED
}

enum class MainTab {
    KEYPAD,
    RECENTS,
    MESSAGES,
    CONTACTS,
    SHIELD
}

enum class FlashAlertMode(val ruLabel: String) {
    OFF("ВЫКЛ"),
    BLINK("Мигание"),
    DOUBLE("Двойной"),
    PULSE("Пульсация")
}

enum class SettingsSection {
    HUB,
    SHIELD,
    CALLS,
    CALL_ALERTS,
    QUICK_REPLIES,
    INCOMING_CALLS,
    FAKE_CALL,
    CALL_ACCOUNTS,
    DISPLAY_OPTIONS,
    PERMISSIONS,
    APPEARANCE,
    PRIVACY,
    ABOUT
}

val DEFAULT_SMS_TEMPLATES = listOf(
    "Не могу говорить. Позвоните позже.",
    "Я перезвоню.",
    "Я перезвоню Вам позже.",
    "Не могу говорить. Что случилось?"
)

data class DialerSettings(
    // Appearance
    val themeStyle: AppThemeStyle = AppThemeStyle.OBSIDIAN_PRO,
    val accentPreset: AccentPreset = AccentPreset.CORNFLOWER,
    val keypadStyle: KeypadStyle = KeypadStyle.HYPEROS_GLASS,
    val callBackgroundMode: CallBackgroundMode = CallBackgroundMode.GRADIENT_3D,
    val callBgSolidColor: Long = 0xFF1E2942,
    val callBgGradientStart: Long = 0xFF5B8DEF,
    val callBgGradientEnd: Long = 0xFF141B2D,
    val callBgBlurAmount: Float = 0f,
    val customCallPhotoUri: String = "",
    val fontScale: Float = 1.0f,
    val language: AppLanguage = AppLanguage.RU,
    // Shield & Blocking
    val protectionLevel: ProtectionLevel = ProtectionLevel.MAXIMUM,
    val spamDbUpdatedAt: Long = System.currentTimeMillis(),
    val blockVerifiedSpam: Boolean = true,
    val blockForeignNumbers: Boolean = false,
    val blockHiddenNumbers: Boolean = true,
    val blockNonContacts: Boolean = false,
    val notifyBlockedCalls: Boolean = true,
    val notifyBlockedSms: Boolean = true,
    val spamAutoLabel: Boolean = true,
    // Calls & Caller ID
    val identifyInOtherApps: Boolean = true,
    val videoCallerId: Boolean = true,
    val afterCallEnabled: Boolean = true,
    val afterCallHideContacts: Boolean = false,
    val afterCallHideUnknown: Boolean = false,
    val showFrequentContacts: Boolean = true,
    val showOtherAppCalls: Boolean = true,
    val dialerFeedbackMode: DialerFeedbackMode = DialerFeedbackMode.SOUND_VIBRATE,
    val dialAssistCountryCode: Boolean = true,
    val announceCallerName: Boolean = false,
    val smsTemplates: List<String> = DEFAULT_SMS_TEMPLATES,
    val quickRepliesEnabled: Boolean = true,
    val callAlerts: Boolean = true,
    val missedCallNotifications: Boolean = true,
    val remindMissedCalls: Boolean = true,
    val autoRecord: Boolean = false,
    // Sounds & Vibration
    val ringtoneName: String = "ORETM Horizon",
    val smsToneName: String = "Sky Pulse",
    val flashOnRing: Boolean = true,
    val flashAlertMode: FlashAlertMode = FlashAlertMode.OFF,
    val dtmfSoundEnabled: Boolean = true,
    val vibrateOnAnswer: Boolean = true,
    val vibrateOnEnd: Boolean = true,
    // Data & Media
    val autoDownloadMedia: Boolean = true,
    // Privacy (Proton style)
    val hideActivityStatus: Boolean = true,
    val privateNumberSearch: Boolean = true,
    val localSpamAnalytics: Boolean = true,
    val myPhoneNumber: String = "+49 151 0000 0000",
    // Incoming calls
    val incomingAnswerStyle: IncomingAnswerStyle = IncomingAnswerStyle.SLIDER,
    val incomingDisplayStyle: IncomingDisplayStyle = IncomingDisplayStyle.FULLSCREEN,
    val autoAnswerHeadset: Boolean = false,
    val autoAnswerEnabled: Boolean = false,
    val autoAnswerDelaySec: Int = 5,
    // Quiet Hours (Do Not Disturb schedule)
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursEndHour: Int = 8,
    val quietHoursAllowFavorites: Boolean = true,
    // Pocket Guard & Redial / Callback reminder
    val pocketGuardEnabled: Boolean = true,
    val autoRedialEnabled: Boolean = false,
    val callbackReminderMinutes: Int = 30,
    // Call accounts & SIM
    val defaultSimMode: DefaultSimMode = DefaultSimMode.ASK_ALWAYS,
    val callWaitingEnabled: Boolean = true,
    val callForwardingNumber: String = "",
    // Display options
    val liquidGlassEnabled: Boolean = true,
    val showVoicemailTab: Boolean = false,
    val nameDisplayFormat: NameDisplayFormat = NameDisplayFormat.FIRST_LAST,
    val contactSortOrder: ContactSortOrder = ContactSortOrder.BY_FIRST_NAME,
    val showContactPhotos: Boolean = true,
    val compactContactList: Boolean = false,
    // Speed dial & UI state
    val speedDial: Map<String, String> = emptyMap(),
    val permissionsPromptDismissed: Boolean = false,
    // Dev menu
    val showFpsCounter: Boolean = false
) {
    val callBackgroundConfig: CallBackgroundConfig
        get() = CallBackgroundConfig(
            mode = callBackgroundMode,
            solidColorHex = callBgSolidColor,
            gradientStartHex = callBgGradientStart,
            gradientEndHex = callBgGradientEnd,
            customPhotoUri = customCallPhotoUri,
            blurAmount = callBgBlurAmount
        )
}

data class ContactItem(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val subtitle: String = "",
    val isFavorite: Boolean = false,
    val avatarColorIndex: Int = 0,
    val isBlocked: Boolean = false,
    val spamCategory: SpamCategory = SpamCategory.NONE,
    val useStudioAvatar: Boolean = false,
    val isFromDevice: Boolean = false
)

data class CallLogItem(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val callType: CallType,
    val spamCategory: SpamCategory = SpamCategory.NONE,
    val timestamp: Long,
    val durationSec: Int = 0,
    val simSlot: Int = 1,
    val avatarColorIndex: Int = 0,
    val note: String = "",
    val useStudioAvatar: Boolean = false,
    val isFromDevice: Boolean = false
)

data class CallRecordingItem(
    val id: Long = 0,
    val contactName: String,
    val phone: String,
    val durationSec: Int,
    val timestamp: Long,
    val note: String = ""
)

data class BlockedRuleItem(
    val id: Long = 0,
    val pattern: String,
    val label: String,
    val category: SpamCategory = SpamCategory.SPAM,
    val createdAt: Long = System.currentTimeMillis()
)

data class ActiveCallSession(
    val name: String,
    val phone: String,
    val spamCategory: SpamCategory = SpamCategory.NONE,
    val isIncoming: Boolean = false,
    val isConnected: Boolean = false,
    val durationSec: Int = 0,
    val isMuted: Boolean = false,
    val isSpeaker: Boolean = false,
    val isHold: Boolean = false,
    val isRecording: Boolean = false,
    val recordedSec: Int = 0,
    val dtmfDigits: String = "",
    val note: String = "",
    val avatarColorIndex: Int = 0,
    val useStudioAvatar: Boolean = false,
    val isRealTelecom: Boolean = false,
    val isVideoCallerId: Boolean = false,
    val isKnownContact: Boolean = false,
    val isFavoriteContact: Boolean = false,
    val isRingMuted: Boolean = false
)

data class AfterCallSummary(
    val name: String,
    val phone: String,
    val durationSec: Int,
    val spamCategory: SpamCategory,
    val isKnownContact: Boolean,
    val avatarColorIndex: Int
)
