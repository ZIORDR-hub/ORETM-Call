package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "oretm_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val KEYPAD_STYLE = stringPreferencesKey("keypad_style")
        val CALL_BG_MODE = stringPreferencesKey("call_bg_mode")
        val CUSTOM_PHOTO_URI = stringPreferencesKey("custom_photo_uri")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LANGUAGE = stringPreferencesKey("language")

        val PROTECTION_LEVEL = stringPreferencesKey("protection_level")
        val SPAM_DB_UPDATED_AT = longPreferencesKey("spam_db_updated_at")
        val BLOCK_VERIFIED_SPAM = booleanPreferencesKey("block_verified_spam")
        val BLOCK_FOREIGN = booleanPreferencesKey("block_foreign")
        val BLOCK_HIDDEN = booleanPreferencesKey("block_hidden")
        val BLOCK_NON_CONTACTS = booleanPreferencesKey("block_non_contacts")
        val NOTIFY_BLOCKED_CALLS = booleanPreferencesKey("notify_blocked_calls")
        val NOTIFY_BLOCKED_SMS = booleanPreferencesKey("notify_blocked_sms")
        val SPAM_AUTO_LABEL = booleanPreferencesKey("spam_auto_label")

        val IDENTIFY_OTHER_APPS = booleanPreferencesKey("identify_other_apps")
        val VIDEO_CALLER_ID = booleanPreferencesKey("video_caller_id")
        val AFTER_CALL_ENABLED = booleanPreferencesKey("after_call_enabled")
        val AFTER_CALL_HIDE_CONTACTS = booleanPreferencesKey("after_call_hide_contacts")
        val AFTER_CALL_HIDE_UNKNOWN = booleanPreferencesKey("after_call_hide_unknown")
        val SHOW_FREQUENT = booleanPreferencesKey("show_frequent")
        val SHOW_OTHER_APP_CALLS = booleanPreferencesKey("show_other_app_calls")
        val DIALER_FEEDBACK = stringPreferencesKey("dialer_feedback")
        val DIAL_ASSIST = booleanPreferencesKey("dial_assist")
        val ANNOUNCE_CALLER = booleanPreferencesKey("announce_caller")
        val SMS_TEMPLATES = stringPreferencesKey("sms_templates_joined")
        val CALL_ALERTS = booleanPreferencesKey("call_alerts")
        val MISSED_NOTIFICATIONS = booleanPreferencesKey("missed_notifications")
        val REMIND_MISSED = booleanPreferencesKey("remind_missed")
        val AUTO_RECORD = booleanPreferencesKey("auto_record")

        val RINGTONE_NAME = stringPreferencesKey("ringtone_name")
        val SMS_TONE_NAME = stringPreferencesKey("sms_tone_name")
        val FLASH_ON_RING = booleanPreferencesKey("flash_on_ring")
        val VIBRATE_ON_ANSWER = booleanPreferencesKey("vibrate_on_answer")
        val VIBRATE_ON_END = booleanPreferencesKey("vibrate_on_end")
        val AUTO_DOWNLOAD_MEDIA = booleanPreferencesKey("auto_download_media")

        val HIDE_ACTIVITY = booleanPreferencesKey("hide_activity")
        val PRIVATE_SEARCH = booleanPreferencesKey("private_search")
        val LOCAL_ANALYTICS = booleanPreferencesKey("local_analytics")
        val MY_PHONE = stringPreferencesKey("my_phone_number")

        val CALL_BG_SOLID_COLOR = longPreferencesKey("call_bg_solid_color")
        val CALL_BG_GRAD_START = longPreferencesKey("call_bg_grad_start")
        val CALL_BG_GRAD_END = longPreferencesKey("call_bg_grad_end")
        val CALL_BG_BLUR = floatPreferencesKey("call_bg_blur")

        val INCOMING_ANSWER_STYLE = stringPreferencesKey("incoming_answer_style")
        val INCOMING_DISPLAY_STYLE = stringPreferencesKey("incoming_display_style")
        val AUTO_ANSWER_HEADSET = booleanPreferencesKey("auto_answer_headset")

        val DEFAULT_SIM_MODE = stringPreferencesKey("default_sim_mode")
        val CALL_WAITING_ENABLED = booleanPreferencesKey("call_waiting_enabled")
        val CALL_FORWARDING_NUMBER = stringPreferencesKey("call_forwarding_number")

        val NAME_DISPLAY_FORMAT = stringPreferencesKey("name_display_format")
        val CONTACT_SORT_ORDER = stringPreferencesKey("contact_sort_order")
        val SHOW_CONTACT_PHOTOS = booleanPreferencesKey("show_contact_photos")
        val COMPACT_CONTACT_LIST = booleanPreferencesKey("compact_contact_list")

        val QUICK_REPLIES_ENABLED = booleanPreferencesKey("quick_replies_enabled")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val SHOW_VOICEMAIL_TAB = booleanPreferencesKey("show_voicemail_tab")
        val DTMF_SOUND_ENABLED = booleanPreferencesKey("dtmf_sound_enabled")
        val FLASH_ALERT_MODE = stringPreferencesKey("flash_alert_mode")
        val AUTO_ANSWER_ENABLED = booleanPreferencesKey("auto_answer_enabled")
        val AUTO_ANSWER_DELAY = androidx.datastore.preferences.core.intPreferencesKey("auto_answer_delay_sec")

        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = androidx.datastore.preferences.core.intPreferencesKey("quiet_hours_start_hour")
        val QUIET_HOURS_END = androidx.datastore.preferences.core.intPreferencesKey("quiet_hours_end_hour")
        val QUIET_HOURS_ALLOW_FAVS = booleanPreferencesKey("quiet_hours_allow_favs")
        val POCKET_GUARD_ENABLED = booleanPreferencesKey("pocket_guard_enabled")
        val AUTO_REDIAL_ENABLED = booleanPreferencesKey("auto_redial_enabled")
        val CALLBACK_REMINDER_MIN = androidx.datastore.preferences.core.intPreferencesKey("callback_reminder_min")

        val PROMPT_DISMISSED = booleanPreferencesKey("prompt_dismissed")
        val SHOW_FPS = booleanPreferencesKey("show_fps_counter")

        fun speedDialKey(digit: String) = stringPreferencesKey("speed_dial_$digit")
    }

    private companion object {
        const val SEP = "|||"
    }

    val settings: Flow<DialerSettings> = context.dataStore.data.map { prefs ->
        val speedDial = buildMap {
            for (d in 2..9) {
                val digit = d.toString()
                val phone = prefs[Keys.speedDialKey(digit)].orEmpty()
                if (phone.isNotBlank()) put(digit, phone)
            }
        }
        val templates = prefs[Keys.SMS_TEMPLATES]
            ?.split(SEP)
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_SMS_TEMPLATES

        DialerSettings(
            themeStyle = prefs[Keys.THEME_STYLE]?.let { n -> AppThemeStyle.entries.firstOrNull { it.name == n } }
                ?: AppThemeStyle.OBSIDIAN_PRO,
            accentPreset = prefs[Keys.ACCENT_PRESET]?.let { n -> AccentPreset.entries.firstOrNull { it.name == n } }
                ?: AccentPreset.CORNFLOWER,
            keypadStyle = prefs[Keys.KEYPAD_STYLE]?.let { n -> KeypadStyle.entries.firstOrNull { it.name == n } }
                ?: KeypadStyle.HYPEROS_GLASS,
            callBackgroundMode = prefs[Keys.CALL_BG_MODE]?.let { n -> CallBackgroundMode.entries.firstOrNull { it.name == n } }
                ?: CallBackgroundMode.GRADIENT_3D,
            callBgSolidColor = prefs[Keys.CALL_BG_SOLID_COLOR] ?: 0xFF1E2942,
            callBgGradientStart = prefs[Keys.CALL_BG_GRAD_START] ?: 0xFF5B8DEF,
            callBgGradientEnd = prefs[Keys.CALL_BG_GRAD_END] ?: 0xFF141B2D,
            callBgBlurAmount = (prefs[Keys.CALL_BG_BLUR] ?: 0f).coerceIn(0f, 24f),
            customCallPhotoUri = prefs[Keys.CUSTOM_PHOTO_URI].orEmpty(),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
            language = prefs[Keys.LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: AppLanguage.RU,

            protectionLevel = prefs[Keys.PROTECTION_LEVEL]?.let { n -> ProtectionLevel.entries.firstOrNull { it.name == n } }
                ?: ProtectionLevel.MAXIMUM,
            spamDbUpdatedAt = prefs[Keys.SPAM_DB_UPDATED_AT] ?: System.currentTimeMillis(),
            blockVerifiedSpam = prefs[Keys.BLOCK_VERIFIED_SPAM] ?: true,
            blockForeignNumbers = prefs[Keys.BLOCK_FOREIGN] ?: false,
            blockHiddenNumbers = prefs[Keys.BLOCK_HIDDEN] ?: true,
            blockNonContacts = prefs[Keys.BLOCK_NON_CONTACTS] ?: false,
            notifyBlockedCalls = prefs[Keys.NOTIFY_BLOCKED_CALLS] ?: true,
            notifyBlockedSms = prefs[Keys.NOTIFY_BLOCKED_SMS] ?: true,
            spamAutoLabel = prefs[Keys.SPAM_AUTO_LABEL] ?: true,

            identifyInOtherApps = prefs[Keys.IDENTIFY_OTHER_APPS] ?: true,
            videoCallerId = prefs[Keys.VIDEO_CALLER_ID] ?: true,
            afterCallEnabled = prefs[Keys.AFTER_CALL_ENABLED] ?: true,
            afterCallHideContacts = prefs[Keys.AFTER_CALL_HIDE_CONTACTS] ?: false,
            afterCallHideUnknown = prefs[Keys.AFTER_CALL_HIDE_UNKNOWN] ?: false,
            showFrequentContacts = prefs[Keys.SHOW_FREQUENT] ?: true,
            showOtherAppCalls = prefs[Keys.SHOW_OTHER_APP_CALLS] ?: true,
            dialerFeedbackMode = prefs[Keys.DIALER_FEEDBACK]?.let { n -> DialerFeedbackMode.entries.firstOrNull { it.name == n } }
                ?: DialerFeedbackMode.SOUND_VIBRATE,
            dialAssistCountryCode = prefs[Keys.DIAL_ASSIST] ?: true,
            announceCallerName = prefs[Keys.ANNOUNCE_CALLER] ?: false,
            smsTemplates = templates,
            quickRepliesEnabled = prefs[Keys.QUICK_REPLIES_ENABLED] ?: true,
            callAlerts = prefs[Keys.CALL_ALERTS] ?: true,
            missedCallNotifications = prefs[Keys.MISSED_NOTIFICATIONS] ?: true,
            remindMissedCalls = prefs[Keys.REMIND_MISSED] ?: true,
            autoRecord = prefs[Keys.AUTO_RECORD] ?: false,

            ringtoneName = prefs[Keys.RINGTONE_NAME] ?: "ORETM Horizon",
            smsToneName = prefs[Keys.SMS_TONE_NAME] ?: "Sky Pulse",
            flashOnRing = prefs[Keys.FLASH_ON_RING] ?: true,
            flashAlertMode = prefs[Keys.FLASH_ALERT_MODE]?.let { n -> FlashAlertMode.entries.firstOrNull { it.name == n } }
                ?: FlashAlertMode.OFF,
            dtmfSoundEnabled = prefs[Keys.DTMF_SOUND_ENABLED] ?: true,
            vibrateOnAnswer = prefs[Keys.VIBRATE_ON_ANSWER] ?: true,
            vibrateOnEnd = prefs[Keys.VIBRATE_ON_END] ?: true,
            autoDownloadMedia = prefs[Keys.AUTO_DOWNLOAD_MEDIA] ?: true,

            hideActivityStatus = prefs[Keys.HIDE_ACTIVITY] ?: true,
            privateNumberSearch = prefs[Keys.PRIVATE_SEARCH] ?: true,
            localSpamAnalytics = prefs[Keys.LOCAL_ANALYTICS] ?: true,
            myPhoneNumber = prefs[Keys.MY_PHONE] ?: "+49 151 0000 0000",

            incomingAnswerStyle = prefs[Keys.INCOMING_ANSWER_STYLE]?.let { n -> IncomingAnswerStyle.entries.firstOrNull { it.name == n } }
                ?: IncomingAnswerStyle.SLIDER,
            incomingDisplayStyle = prefs[Keys.INCOMING_DISPLAY_STYLE]?.let { n -> IncomingDisplayStyle.entries.firstOrNull { it.name == n } }
                ?: IncomingDisplayStyle.FULLSCREEN,
            autoAnswerHeadset = prefs[Keys.AUTO_ANSWER_HEADSET] ?: false,
            autoAnswerEnabled = prefs[Keys.AUTO_ANSWER_ENABLED] ?: false,
            autoAnswerDelaySec = (prefs[Keys.AUTO_ANSWER_DELAY] ?: 5).coerceIn(3, 15),
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: false,
            quietHoursStartHour = (prefs[Keys.QUIET_HOURS_START] ?: 22).coerceIn(0, 23),
            quietHoursEndHour = (prefs[Keys.QUIET_HOURS_END] ?: 8).coerceIn(0, 23),
            quietHoursAllowFavorites = prefs[Keys.QUIET_HOURS_ALLOW_FAVS] ?: true,
            pocketGuardEnabled = prefs[Keys.POCKET_GUARD_ENABLED] ?: true,
            autoRedialEnabled = prefs[Keys.AUTO_REDIAL_ENABLED] ?: false,
            callbackReminderMinutes = (prefs[Keys.CALLBACK_REMINDER_MIN] ?: 30).let { if (it in listOf(15, 30, 60)) it else 30 },
            defaultSimMode = prefs[Keys.DEFAULT_SIM_MODE]?.let { n -> DefaultSimMode.entries.firstOrNull { it.name == n } }
                ?: DefaultSimMode.ASK_ALWAYS,
            callWaitingEnabled = prefs[Keys.CALL_WAITING_ENABLED] ?: true,
            callForwardingNumber = prefs[Keys.CALL_FORWARDING_NUMBER].orEmpty(),
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: true,
            showVoicemailTab = prefs[Keys.SHOW_VOICEMAIL_TAB] ?: false,
            nameDisplayFormat = prefs[Keys.NAME_DISPLAY_FORMAT]?.let { n -> NameDisplayFormat.entries.firstOrNull { it.name == n } }
                ?: NameDisplayFormat.FIRST_LAST,
            contactSortOrder = prefs[Keys.CONTACT_SORT_ORDER]?.let { n -> ContactSortOrder.entries.firstOrNull { it.name == n } }
                ?: ContactSortOrder.BY_FIRST_NAME,
            showContactPhotos = prefs[Keys.SHOW_CONTACT_PHOTOS] ?: true,
            compactContactList = prefs[Keys.COMPACT_CONTACT_LIST] ?: false,

            speedDial = speedDial,
            permissionsPromptDismissed = prefs[Keys.PROMPT_DISMISSED] ?: false,
            showFpsCounter = prefs[Keys.SHOW_FPS] ?: false
        )
    }

    suspend fun updateBoolean(key: String, value: Boolean) {
        context.dataStore.edit { prefs ->
            boolKeyMap[key]?.let { prefs[it] = value }
        }
    }

    private val boolKeyMap: Map<String, Preferences.Key<Boolean>> = mapOf(
        "block_verified_spam" to Keys.BLOCK_VERIFIED_SPAM,
        "block_foreign" to Keys.BLOCK_FOREIGN,
        "block_hidden" to Keys.BLOCK_HIDDEN,
        "block_non_contacts" to Keys.BLOCK_NON_CONTACTS,
        "notify_blocked_calls" to Keys.NOTIFY_BLOCKED_CALLS,
        "notify_blocked_sms" to Keys.NOTIFY_BLOCKED_SMS,
        "spam_auto_label" to Keys.SPAM_AUTO_LABEL,
        "identify_other_apps" to Keys.IDENTIFY_OTHER_APPS,
        "video_caller_id" to Keys.VIDEO_CALLER_ID,
        "after_call_enabled" to Keys.AFTER_CALL_ENABLED,
        "after_call_hide_contacts" to Keys.AFTER_CALL_HIDE_CONTACTS,
        "after_call_hide_unknown" to Keys.AFTER_CALL_HIDE_UNKNOWN,
        "show_frequent" to Keys.SHOW_FREQUENT,
        "show_other_app_calls" to Keys.SHOW_OTHER_APP_CALLS,
        "dial_assist" to Keys.DIAL_ASSIST,
        "announce_caller" to Keys.ANNOUNCE_CALLER,
        "call_alerts" to Keys.CALL_ALERTS,
        "missed_notifications" to Keys.MISSED_NOTIFICATIONS,
        "remind_missed" to Keys.REMIND_MISSED,
        "auto_record" to Keys.AUTO_RECORD,
        "flash_on_ring" to Keys.FLASH_ON_RING,
        "vibrate_on_answer" to Keys.VIBRATE_ON_ANSWER,
        "vibrate_on_end" to Keys.VIBRATE_ON_END,
        "auto_download_media" to Keys.AUTO_DOWNLOAD_MEDIA,
        "hide_activity" to Keys.HIDE_ACTIVITY,
        "private_search" to Keys.PRIVATE_SEARCH,
        "local_analytics" to Keys.LOCAL_ANALYTICS,
        "auto_answer_headset" to Keys.AUTO_ANSWER_HEADSET,
        "auto_answer_enabled" to Keys.AUTO_ANSWER_ENABLED,
        "quiet_hours_enabled" to Keys.QUIET_HOURS_ENABLED,
        "quiet_hours_allow_favs" to Keys.QUIET_HOURS_ALLOW_FAVS,
        "pocket_guard_enabled" to Keys.POCKET_GUARD_ENABLED,
        "auto_redial_enabled" to Keys.AUTO_REDIAL_ENABLED,
        "quick_replies_enabled" to Keys.QUICK_REPLIES_ENABLED,
        "liquid_glass_enabled" to Keys.LIQUID_GLASS_ENABLED,
        "show_voicemail_tab" to Keys.SHOW_VOICEMAIL_TAB,
        "dtmf_sound_enabled" to Keys.DTMF_SOUND_ENABLED,
        "call_waiting_enabled" to Keys.CALL_WAITING_ENABLED,
        "show_contact_photos" to Keys.SHOW_CONTACT_PHOTOS,
        "compact_contact_list" to Keys.COMPACT_CONTACT_LIST,
        "prompt_dismissed" to Keys.PROMPT_DISMISSED,
        "show_fps" to Keys.SHOW_FPS
    )

    suspend fun updateTheme(style: AppThemeStyle) = context.dataStore.edit { it[Keys.THEME_STYLE] = style.name }
    suspend fun updateAccent(accent: AccentPreset) = context.dataStore.edit { it[Keys.ACCENT_PRESET] = accent.name }
    suspend fun updateKeypadStyle(style: KeypadStyle) = context.dataStore.edit { it[Keys.KEYPAD_STYLE] = style.name }
    suspend fun updateCallBgMode(mode: CallBackgroundMode) = context.dataStore.edit { it[Keys.CALL_BG_MODE] = mode.name }
    suspend fun updateCustomPhotoUri(uri: String) = context.dataStore.edit {
        it[Keys.CUSTOM_PHOTO_URI] = uri
        if (uri.isNotBlank()) it[Keys.CALL_BG_MODE] = CallBackgroundMode.CUSTOM_PHOTO.name
    }
    suspend fun updateFontScale(scale: Float) = context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    suspend fun updateLanguage(language: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    suspend fun updateProtectionLevel(level: ProtectionLevel) = context.dataStore.edit { it[Keys.PROTECTION_LEVEL] = level.name }
    suspend fun markSpamDbUpdated() = context.dataStore.edit { it[Keys.SPAM_DB_UPDATED_AT] = System.currentTimeMillis() }
    suspend fun updateFeedbackMode(mode: DialerFeedbackMode) = context.dataStore.edit { it[Keys.DIALER_FEEDBACK] = mode.name }
    suspend fun updateSmsTemplates(list: List<String>) = context.dataStore.edit {
        it[Keys.SMS_TEMPLATES] = list.filter { t -> t.isNotBlank() }.joinToString(SEP)
    }
    suspend fun updateRingtone(name: String) = context.dataStore.edit { it[Keys.RINGTONE_NAME] = name }
    suspend fun updateSmsTone(name: String) = context.dataStore.edit { it[Keys.SMS_TONE_NAME] = name }
    suspend fun updateMyPhone(phone: String) = context.dataStore.edit { it[Keys.MY_PHONE] = phone.trim() }
    suspend fun updateCallBgConfig(config: CallBackgroundConfig) = context.dataStore.edit {
        it[Keys.CALL_BG_MODE] = config.mode.name
        it[Keys.CALL_BG_SOLID_COLOR] = config.solidColorHex
        it[Keys.CALL_BG_GRAD_START] = config.gradientStartHex
        it[Keys.CALL_BG_GRAD_END] = config.gradientEndHex
        it[Keys.CUSTOM_PHOTO_URI] = config.customPhotoUri
        it[Keys.CALL_BG_BLUR] = config.blurAmount.coerceIn(0f, 24f)
    }
    suspend fun updateIncomingAnswerStyle(style: IncomingAnswerStyle) = context.dataStore.edit { it[Keys.INCOMING_ANSWER_STYLE] = style.name }
    suspend fun updateIncomingDisplayStyle(style: IncomingDisplayStyle) = context.dataStore.edit { it[Keys.INCOMING_DISPLAY_STYLE] = style.name }
    suspend fun updateDefaultSimMode(mode: DefaultSimMode) = context.dataStore.edit { it[Keys.DEFAULT_SIM_MODE] = mode.name }
    suspend fun updateCallForwardingNumber(number: String) = context.dataStore.edit { it[Keys.CALL_FORWARDING_NUMBER] = number.trim() }
    suspend fun updateNameDisplayFormat(format: NameDisplayFormat) = context.dataStore.edit { it[Keys.NAME_DISPLAY_FORMAT] = format.name }
    suspend fun updateContactSortOrder(order: ContactSortOrder) = context.dataStore.edit { it[Keys.CONTACT_SORT_ORDER] = order.name }
    suspend fun updateFlashAlertMode(mode: FlashAlertMode) = context.dataStore.edit {
        it[Keys.FLASH_ALERT_MODE] = mode.name
        it[Keys.FLASH_ON_RING] = mode != FlashAlertMode.OFF
    }
    suspend fun updateAutoAnswerDelay(sec: Int) = context.dataStore.edit { it[Keys.AUTO_ANSWER_DELAY] = sec.coerceIn(3, 15) }
    suspend fun updateQuietHoursWindow(startHour: Int, endHour: Int) = context.dataStore.edit {
        it[Keys.QUIET_HOURS_START] = startHour.coerceIn(0, 23)
        it[Keys.QUIET_HOURS_END] = endHour.coerceIn(0, 23)
    }
    suspend fun updateCallbackReminderMinutes(minutes: Int) = context.dataStore.edit {
        it[Keys.CALLBACK_REMINDER_MIN] = if (minutes in listOf(15, 30, 60)) minutes else 30
    }
    suspend fun resetQuickReplies() = context.dataStore.edit {
        it[Keys.QUICK_REPLIES_ENABLED] = true
        it[Keys.SMS_TEMPLATES] = DEFAULT_SMS_TEMPLATES.joinToString(SEP)
    }
    suspend fun updateSpeedDial(digit: String, phone: String) = context.dataStore.edit {
        if (phone.isBlank()) it.remove(Keys.speedDialKey(digit)) else it[Keys.speedDialKey(digit)] = phone.trim()
    }
    suspend fun resetAll() = context.dataStore.edit { it.clear() }
}
