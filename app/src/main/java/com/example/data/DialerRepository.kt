package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DialerRepository(
    private val db: AppDatabase,
    private val settingsStore: SettingsStore
) {
    val settings: Flow<DialerSettings> = settingsStore.settings

    val contacts: Flow<List<ContactItem>> = db.contactDao().observeAll().map { list -> list.map { it.toDomain() } }
    val callLogs: Flow<List<CallLogItem>> = db.callLogDao().observeAll().map { list -> list.map { it.toDomain() } }
    val recordings: Flow<List<CallRecordingItem>> = db.recordingDao().observeAll().map { list -> list.map { it.toDomain() } }
    val blockedRules: Flow<List<BlockedRuleItem>> = db.blockedRuleDao().observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun addContact(name: String, phone: String, subtitle: String, isFavorite: Boolean) {
        val colorIdx = (name.hashCode() and 0x7FFFFFFF) % 6
        db.contactDao().insert(
            ContactEntity(name = name.trim(), phone = phone.trim(), subtitle = subtitle.trim(), isFavorite = isFavorite, avatarColorIndex = colorIdx)
        )
    }

    suspend fun setContactFavorite(id: Long, favorite: Boolean) = db.contactDao().setFavorite(id, favorite)
    suspend fun setContactBlocked(id: Long, blocked: Boolean) = db.contactDao().setBlocked(id, blocked)
    suspend fun deleteContact(id: Long) = db.contactDao().deleteById(id)

    suspend fun logCall(
        name: String,
        phone: String,
        type: CallType,
        spamCategory: SpamCategory,
        durationSec: Int,
        note: String,
        avatarColorIndex: Int = 0,
        useStudioAvatar: Boolean = false
    ) {
        db.callLogDao().insert(
            CallLogEntity(
                name = name,
                phone = phone,
                callType = type.name,
                spamCategory = spamCategory.name,
                timestamp = System.currentTimeMillis(),
                durationSec = durationSec,
                simSlot = 1,
                avatarColorIndex = avatarColorIndex,
                note = note,
                useStudioAvatar = useStudioAvatar
            )
        )
    }

    suspend fun deleteCallLog(id: Long) = db.callLogDao().deleteById(id)
    suspend fun clearCallLogs() = db.callLogDao().clearAll()

    suspend fun saveRecording(name: String, phone: String, durationSec: Int, note: String) {
        db.recordingDao().insert(
            RecordingEntity(
                contactName = name,
                phone = phone,
                durationSec = durationSec.coerceAtLeast(1),
                timestamp = System.currentTimeMillis(),
                note = note
            )
        )
    }

    suspend fun deleteRecording(id: Long) = db.recordingDao().deleteById(id)

    suspend fun addBlockedRule(pattern: String, label: String, category: SpamCategory) {
        db.blockedRuleDao().insert(
            BlockedRuleEntity(pattern = pattern.trim(), label = label.trim().ifEmpty { category.name }, category = category.name)
        )
    }

    suspend fun deleteBlockedRule(id: Long) = db.blockedRuleDao().deleteById(id)

    suspend fun updateBoolean(key: String, value: Boolean) = settingsStore.updateBoolean(key, value)
    suspend fun updateTheme(style: AppThemeStyle) = settingsStore.updateTheme(style)
    suspend fun updateAccent(accent: AccentPreset) = settingsStore.updateAccent(accent)
    suspend fun updateKeypadStyle(style: KeypadStyle) = settingsStore.updateKeypadStyle(style)
    suspend fun updateCallBgMode(mode: CallBackgroundMode) = settingsStore.updateCallBgMode(mode)
    suspend fun updateCustomPhotoUri(uri: String) = settingsStore.updateCustomPhotoUri(uri)
    suspend fun updateFontScale(scale: Float) = settingsStore.updateFontScale(scale)
    suspend fun updateLanguage(language: AppLanguage) = settingsStore.updateLanguage(language)
    suspend fun updateProtectionLevel(level: ProtectionLevel) = settingsStore.updateProtectionLevel(level)
    suspend fun markSpamDbUpdated() = settingsStore.markSpamDbUpdated()
    suspend fun updateFeedbackMode(mode: DialerFeedbackMode) = settingsStore.updateFeedbackMode(mode)
    suspend fun updateSmsTemplates(list: List<String>) = settingsStore.updateSmsTemplates(list)
    suspend fun updateRingtone(name: String) = settingsStore.updateRingtone(name)
    suspend fun updateSmsTone(name: String) = settingsStore.updateSmsTone(name)
    suspend fun updateMyPhone(phone: String) = settingsStore.updateMyPhone(phone)
    suspend fun updateCallBgConfig(config: CallBackgroundConfig) = settingsStore.updateCallBgConfig(config)
    suspend fun updateIncomingAnswerStyle(style: IncomingAnswerStyle) = settingsStore.updateIncomingAnswerStyle(style)
    suspend fun updateIncomingDisplayStyle(style: IncomingDisplayStyle) = settingsStore.updateIncomingDisplayStyle(style)
    suspend fun updateDefaultSimMode(mode: DefaultSimMode) = settingsStore.updateDefaultSimMode(mode)
    suspend fun updateCallForwardingNumber(number: String) = settingsStore.updateCallForwardingNumber(number)
    suspend fun updateNameDisplayFormat(format: NameDisplayFormat) = settingsStore.updateNameDisplayFormat(format)
    suspend fun updateContactSortOrder(order: ContactSortOrder) = settingsStore.updateContactSortOrder(order)
    suspend fun updateFlashAlertMode(mode: FlashAlertMode) = settingsStore.updateFlashAlertMode(mode)
    suspend fun updateAutoAnswerDelay(sec: Int) = settingsStore.updateAutoAnswerDelay(sec)
    suspend fun updateQuietHoursWindow(startHour: Int, endHour: Int) = settingsStore.updateQuietHoursWindow(startHour, endHour)
    suspend fun updateCallbackReminderMinutes(minutes: Int) = settingsStore.updateCallbackReminderMinutes(minutes)
    suspend fun resetQuickReplies() = settingsStore.resetQuickReplies()
    suspend fun updateSpeedDial(digit: String, phone: String) = settingsStore.updateSpeedDial(digit, phone)
    suspend fun resetAllSettings() = settingsStore.resetAll()

    private fun ContactEntity.toDomain() = ContactItem(
        id = id, name = name, phone = phone, subtitle = subtitle, isFavorite = isFavorite,
        avatarColorIndex = avatarColorIndex, isBlocked = isBlocked,
        spamCategory = runCatching { SpamCategory.valueOf(spamCategory) }.getOrDefault(SpamCategory.NONE),
        useStudioAvatar = useStudioAvatar
    )

    private fun CallLogEntity.toDomain() = CallLogItem(
        id = id, name = name, phone = phone,
        callType = runCatching { CallType.valueOf(callType) }.getOrDefault(CallType.INCOMING),
        spamCategory = runCatching { SpamCategory.valueOf(spamCategory) }.getOrDefault(SpamCategory.NONE),
        timestamp = timestamp, durationSec = durationSec, simSlot = simSlot,
        avatarColorIndex = avatarColorIndex, note = note, useStudioAvatar = useStudioAvatar
    )

    private fun RecordingEntity.toDomain() = CallRecordingItem(id, contactName, phone, durationSec, timestamp, note)

    private fun BlockedRuleEntity.toDomain() = BlockedRuleItem(
        id = id, pattern = pattern, label = label,
        category = runCatching { SpamCategory.valueOf(category) }.getOrDefault(SpamCategory.SPAM),
        createdAt = createdAt
    )
}
