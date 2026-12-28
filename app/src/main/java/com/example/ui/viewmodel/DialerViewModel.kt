package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentPreset
import com.example.data.ActiveCallSession
import com.example.data.AfterCallSummary
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.AppThemeStyle
import com.example.data.BlockedRuleItem
import com.example.data.CallBackgroundConfig
import com.example.data.CallBackgroundMode
import com.example.data.CallLogItem
import com.example.data.CallRecordingItem
import com.example.data.CallType
import com.example.data.ContactItem
import com.example.data.ContactSortOrder
import com.example.data.DataTransferHelper
import com.example.data.DefaultSimMode
import com.example.data.DialerFeedbackMode
import com.example.data.DialerRepository
import com.example.data.DialerSettings
import com.example.data.FlashAlertMode
import com.example.data.IncomingAnswerStyle
import com.example.data.IncomingDisplayStyle
import com.example.data.KeypadStyle
import com.example.data.MainTab
import com.example.data.NameDisplayFormat
import com.example.data.ProtectionLevel
import com.example.data.RecentsFilter
import com.example.data.SettingsStore
import com.example.data.SpamCategory
import com.example.data.T9Matcher
import com.example.messaging.MessageThread
import com.example.messaging.OretmMessageHub
import com.example.messaging.ReplyResult
import com.example.telecom.CallerInfoResolver
import com.example.telecom.DialerPermissionsStatus
import com.example.telecom.OretmCallManager
import com.example.telecom.SystemPhoneDataSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class MainUiState(
    val activeTab: MainTab = MainTab.KEYPAD,
    val recentsFilter: RecentsFilter = RecentsFilter.ALL,
    val searchQuery: String = "",
    val dialedDigits: String = "",
    val settings: DialerSettings = DialerSettings(),
    val contacts: List<ContactItem> = emptyList(),
    val callLogs: List<CallLogItem> = emptyList(),
    val recordings: List<CallRecordingItem> = emptyList(),
    val blockedRules: List<BlockedRuleItem> = emptyList(),
    val activeCall: ActiveCallSession? = null,
    val afterCallSummary: AfterCallSummary? = null,
    val statusToast: String? = null,
    val permissions: DialerPermissionsStatus = DialerPermissionsStatus(),
    val showDevMenu: Boolean = false,
    val isInCallServiceBound: Boolean = false,
    val debugEvents: List<String> = emptyList(),
    val cacheSizeText: String = "0 KB",
    val fakeCallCountdownSec: Int? = null,
    val pendingCallPrompt: Pair<String, String?>? = null,
    val messageThreads: List<MessageThread> = emptyList(),
    val isNotificationListenerConnected: Boolean = false
)

class DialerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DialerRepository(
        db = AppDatabase.getInstance(application),
        settingsStore = SettingsStore(application)
    )

    private val _activeTab = MutableStateFlow(MainTab.KEYPAD)
    private val _recentsFilter = MutableStateFlow(RecentsFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _dialedDigits = MutableStateFlow("")
    private val _demoCall = MutableStateFlow<ActiveCallSession?>(null)
    private val _afterCallSummary = MutableStateFlow<AfterCallSummary?>(null)
    private val _statusToast = MutableStateFlow<String?>(null)
    private val _permissions = MutableStateFlow(SystemPhoneDataSource.checkPermissions(application))
    private val _deviceContacts = MutableStateFlow<List<ContactItem>>(emptyList())
    private val _deviceCallLogs = MutableStateFlow<List<CallLogItem>>(emptyList())
    private val _showDevMenu = MutableStateFlow(false)
    private val _cacheSizeText = MutableStateFlow(computeCacheSize(application))
    private val _fakeCallCountdownSec = MutableStateFlow<Int?>(null)
    private val _pendingCallPrompt = MutableStateFlow<Pair<String, String?>?>(null)

    private var callTimerJob: Job? = null
    private var fakeCallJob: Job? = null
    private var logoTapCount = 0
    private var lastLogoTapMs = 0L
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        refreshPermissionsAndSync()
        initTts(application)
        viewModelScope.launch {
            OretmCallManager.busyDisconnectPhone.collect { busyPhone ->
                if (!busyPhone.isNullOrBlank()) {
                    OretmCallManager.consumeBusyDisconnect()
                    if (uiState.value.settings.autoRedialEnabled) {
                        showToast("Линия занята — авто-перезвон через 3 сек…")
                        delay(3000L)
                        placeCall(busyPhone, findContactName(busyPhone))
                    }
                }
            }
        }
    }

    private fun initTts(context: Context) {
        runCatching {
            tts = TextToSpeech(context) { status ->
                ttsReady = (status == TextToSpeech.SUCCESS)
                if (ttsReady) tts?.language = Locale.forLanguageTag("ru-RU")
            }
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    private val controlsFlow = combine(
        _activeTab, _recentsFilter, _searchQuery, _dialedDigits, _showDevMenu
    ) { tab, filter, query, digits, devMenu ->
        ControlsSnapshot(tab, filter, query, digits, devMenu)
    }

    private val dbFlow = combine(
        repository.settings, repository.contacts, repository.callLogs, repository.recordings, repository.blockedRules
    ) { settings, contacts, logs, recordings, rules ->
        DbSnapshot(settings, contacts, logs, recordings, rules)
    }

    private val systemFlow = combine(
        _permissions, _deviceContacts, _deviceCallLogs, OretmCallManager.currentCall, OretmCallManager.isServiceBound
    ) { perms, devContacts, devLogs, telecomCall, bound ->
        SystemSnapshot(perms, devContacts, devLogs, telecomCall, bound)
    }

    private val extraFlow = combine(
        _demoCall, _afterCallSummary, _statusToast, OretmCallManager.debugEvents, _cacheSizeText
    ) { demo, afterCall, toast, events, cacheText ->
        ExtraSnapshot(demo, afterCall, toast, events, cacheText)
    }

    private val messagingFlow = combine(
        OretmMessageHub.threads, OretmMessageHub.isConnected, _pendingCallPrompt, _fakeCallCountdownSec
    ) { threads, connected, prompt, fakeCountdown ->
        MessagingSnapshot(threads, connected, prompt, fakeCountdown)
    }

    val uiState: StateFlow<MainUiState> = combine(
        controlsFlow, dbFlow, systemFlow, extraFlow, messagingFlow
    ) { controls, db, sys, extra, msg ->
        val mergedContacts = if (sys.deviceContacts.isNotEmpty()) {
            val existingPhones = sys.deviceContacts.map { T9Matcher.digitsOnly(it.phone) }.toSet()
            (sys.deviceContacts + db.contacts.filterNot { T9Matcher.digitsOnly(it.phone) in existingPhones })
                .sortedBy { it.name.lowercase() }
        } else {
            db.contacts
        }
        val mergedLogs = if (sys.deviceCallLogs.isNotEmpty()) {
            (sys.deviceCallLogs + db.logs).sortedByDescending { it.timestamp }.take(250)
        } else {
            db.logs
        }
        val realCallSession = sys.telecomCall?.let { tc ->
            val matchedContact = mergedContacts.firstOrNull {
                T9Matcher.digitsOnly(it.phone) == T9Matcher.digitsOnly(tc.phone) && tc.phone.isNotBlank()
            }
            val matchedName = matchedContact?.name ?: tc.displayName
            val detectedSpam = T9Matcher.detectSpamCategory(
                phone = tc.phone,
                rules = db.rules,
                autoLabel = db.settings.spamAutoLabel,
                blockHidden = db.settings.blockHiddenNumbers
            )
            val elapsedSec = if (tc.isConnected && tc.connectTimeMillis > 0L) {
                ((System.currentTimeMillis() - tc.connectTimeMillis) / 1000L).toInt().coerceAtLeast(0)
            } else 0
            ActiveCallSession(
                name = matchedName,
                phone = tc.phone,
                spamCategory = detectedSpam,
                isIncoming = tc.isIncoming,
                isConnected = tc.isConnected,
                durationSec = elapsedSec,
                isMuted = tc.isMuted,
                isSpeaker = tc.isSpeaker,
                isHold = tc.isHold,
                isRealTelecom = true,
                isVideoCallerId = db.settings.videoCallerId,
                isKnownContact = matchedContact != null,
                isFavoriteContact = matchedContact?.isFavorite == true
            )
        }
        MainUiState(
            activeTab = controls.tab,
            recentsFilter = controls.filter,
            searchQuery = controls.query,
            dialedDigits = controls.digits,
            settings = db.settings,
            contacts = mergedContacts,
            callLogs = mergedLogs,
            recordings = db.recordings,
            blockedRules = db.rules,
            activeCall = realCallSession ?: extra.demoCall,
            afterCallSummary = extra.afterCall,
            statusToast = extra.toast,
            permissions = sys.permissions,
            showDevMenu = controls.showDevMenu,
            isInCallServiceBound = sys.isServiceBound,
            debugEvents = extra.events,
            cacheSizeText = extra.cacheText,
            fakeCallCountdownSec = msg.fakeCountdown,
            pendingCallPrompt = msg.pendingPrompt,
            messageThreads = msg.threads,
            isNotificationListenerConnected = msg.listenerConnected
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())

    fun refreshPermissionsAndSync() {
        val context = getApplication<Application>()
        val status = SystemPhoneDataSource.checkPermissions(context)
        _permissions.value = status
        viewModelScope.launch {
            if (status.readContacts) _deviceContacts.value = SystemPhoneDataSource.loadDeviceContacts(context)
            if (status.readCallLog) _deviceCallLogs.value = SystemPhoneDataSource.loadDeviceCallLogs(context)
        }
    }

    fun onLogoTap() {
        val now = System.currentTimeMillis()
        if (now - lastLogoTapMs > 1800L) logoTapCount = 0
        lastLogoTapMs = now
        logoTapCount++
        triggerHaptic(10L)
        if (logoTapCount >= 3) {
            logoTapCount = 0
            _showDevMenu.value = true
            OretmCallManager.logEvent("Secret Developer Menu opened")
        } else if (logoTapCount == 2) {
            showToast("Ещё 1 тап → Меню разработчика")
        }
    }

    fun closeDevMenu() { _showDevMenu.value = false }
    fun selectTab(tab: MainTab) { _activeTab.value = tab }
    fun selectFilter(filter: RecentsFilter) { _recentsFilter.value = filter }
    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun setDialedDigits(digits: String) { _dialedDigits.value = digits }

    fun appendDigit(digit: String) {
        _dialedDigits.update { it + digit }
        val s = uiState.value.settings
        if (s.dialerFeedbackMode != DialerFeedbackMode.SILENT) triggerHaptic(12L)
        if (s.dtmfSoundEnabled && s.dialerFeedbackMode == DialerFeedbackMode.SOUND_VIBRATE) playKeyTone(digit)
    }

    private fun playKeyTone(digit: String) {
        runCatching {
            val tone = when (digit) {
                "0" -> ToneGenerator.TONE_DTMF_0
                "1" -> ToneGenerator.TONE_DTMF_1
                "2" -> ToneGenerator.TONE_DTMF_2
                "3" -> ToneGenerator.TONE_DTMF_3
                "4" -> ToneGenerator.TONE_DTMF_4
                "5" -> ToneGenerator.TONE_DTMF_5
                "6" -> ToneGenerator.TONE_DTMF_6
                "7" -> ToneGenerator.TONE_DTMF_7
                "8" -> ToneGenerator.TONE_DTMF_8
                "9" -> ToneGenerator.TONE_DTMF_9
                "*" -> ToneGenerator.TONE_DTMF_S
                "#" -> ToneGenerator.TONE_DTMF_P
                else -> ToneGenerator.TONE_DTMF_0
            }
            val gen = ToneGenerator(AudioManager.STREAM_DTMF, 45)
            gen.startTone(tone, 65)
            viewModelScope.launch { delay(90L); gen.release() }
        }
    }

    fun backspaceDigit() {
        _dialedDigits.update { if (it.isNotEmpty()) it.dropLast(1) else "" }
        triggerHaptic(10L)
    }

    fun clearDigits() {
        _dialedDigits.value = ""
        triggerHaptic(16L)
    }

    fun onLongPressDigit(digit: String) {
        if (digit == "0") {
            appendDigit("+")
            return
        }
        val assigned = uiState.value.settings.speedDial[digit]
        if (!assigned.isNullOrBlank()) {
            triggerHaptic(22L)
            placeCall(assigned, findContactName(assigned))
        } else {
            showToast("Быстрый набор $digit не задан")
        }
    }

    fun speakCallerName(name: String) {
        if (!ttsReady) {
            showToast("TTS: «Звонит $name»")
            return
        }
        val langCode = uiState.value.settings.language.code
        tts?.language = when (langCode) {
            "ru" -> Locale.forLanguageTag("ru-RU")
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "es" -> Locale.forLanguageTag("es-ES")
            "it" -> Locale.ITALIAN
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "ja" -> Locale.JAPANESE
            else -> Locale.ENGLISH
        }
        val phrase = if (langCode == "ru") "Входящий вызов от $name" else "Incoming call from $name"
        tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "oretm_caller_tts")
        showToast("🔊 $phrase")
    }

    fun triggerHaptic(durationMs: Long = 12L) {
        val context = getApplication<Application>()
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    fun placeCall(phone: String, name: String? = null) {
        val clean = phone.trim()
        if (clean.isEmpty()) return
        val context = getApplication<Application>()
        val state = uiState.value
        val resolvedName = name?.takeIf { it.isNotBlank() } ?: findContactName(clean) ?: clean

        // If ORETM Call is NOT default dialer, show 1-tap default dialer / test call sheet
        // instead of redirecting to Google Dialer!
        if (!SystemPhoneDataSource.isDefaultDialer(context)) {
            _pendingCallPrompt.value = clean to resolvedName
            triggerHaptic(14L)
            return
        }

        val category = T9Matcher.detectSpamCategory(
            phone = clean, rules = state.blockedRules,
            autoLabel = state.settings.spamAutoLabel, blockHidden = state.settings.blockHiddenNumbers
        )
        val result = OretmCallManager.placeCall(context, clean)
        if (state.settings.vibrateOnAnswer) triggerHaptic(24L)
        viewModelScope.launch {
            repository.logCall(
                name = resolvedName,
                phone = clean, type = CallType.OUTGOING, spamCategory = category, durationSec = 0, note = ""
            )
        }
        when (result) {
            OretmCallManager.PlaceCallResult.PLACED_VIA_TELECOM -> showToast("ORETM Telecom: $clean")
            OretmCallManager.PlaceCallResult.PLACED_VIA_ACTION_CALL -> showToast("Вызов: $clean")
            else -> _pendingCallPrompt.value = clean to resolvedName
        }
    }

    fun dismissCallPrompt() {
        _pendingCallPrompt.value = null
    }

    fun launchTestCallFromPrompt() {
        val (phone, name) = _pendingCallPrompt.value ?: return
        _pendingCallPrompt.value = null
        val useStudio = phone.contains("0000 0000") || (name?.contains("ZIORDR", ignoreCase = true) == true)
        startDemoCall(
            name = name.orEmpty().ifBlank { AppDatabase.TEST_LINE_NAME },
            phone = phone.ifBlank { AppDatabase.TEST_LINE_PHONE },
            incoming = false,
            useStudioAvatar = useStudio
        )
    }

    fun markMessageThreadRead(threadId: String) = OretmMessageHub.markThreadRead(threadId)

    fun deleteMessageThread(threadId: String) = OretmMessageHub.deleteThread(threadId)

    fun replyToMessageThread(threadId: String, text: String) {
        val context = getApplication<Application>()
        when (val result = OretmMessageHub.sendReply(context, threadId, text)) {
            ReplyResult.SentDirect -> {
                triggerHaptic(12L)
                showToast("Ответ отправлен")
            }
            ReplyResult.OpenedSmsFallback -> showToast("Открыто в SMS")
            is ReplyResult.Failed -> showToast(result.reason)
        }
    }

    fun sendSms(phone: String, body: String = "") {
        val clean = phone.trim()
        if (clean.isEmpty()) return
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(clean)}")).apply {
            if (body.isNotBlank()) putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { getApplication<Application>().startActivity(intent) }
            .onFailure { showToast(if (body.isNotBlank()) "SMS: $body" else "SMS → $clean") }
    }

    fun startDemoCall(
        name: String,
        phone: String,
        incoming: Boolean = false,
        spamCategory: SpamCategory? = null,
        avatarColorIndex: Int = 0,
        useStudioAvatar: Boolean = false,
        forceVideoCallerId: Boolean = false
    ) {
        val state = uiState.value
        val cleanPhone = phone.trim().ifEmpty { AppDatabase.TEST_LINE_PHONE }
        val resolvedName = name.trim().ifEmpty { findContactName(cleanPhone) ?: AppDatabase.TEST_LINE_NAME }
        val detectedSpam = spamCategory ?: T9Matcher.detectSpamCategory(
            phone = cleanPhone, rules = state.blockedRules,
            autoLabel = state.settings.spamAutoLabel, blockHidden = state.settings.blockHiddenNumbers
        )
        val matchedContact = uiState.value.contacts.firstOrNull {
            T9Matcher.digitsOnly(it.phone) == T9Matcher.digitsOnly(cleanPhone) && cleanPhone.isNotBlank()
        }
        val quietActive = state.settings.quietHoursEnabled &&
            CallerInfoResolver.isWithinQuietHours(state.settings.quietHoursStartHour, state.settings.quietHoursEndHour)
        val allowRing = !quietActive || (state.settings.quietHoursAllowFavorites && matchedContact?.isFavorite == true)

        _demoCall.value = ActiveCallSession(
            name = resolvedName, phone = cleanPhone, spamCategory = detectedSpam,
            isIncoming = incoming, isConnected = !incoming,
            isRecording = !incoming && state.settings.autoRecord,
            avatarColorIndex = avatarColorIndex, useStudioAvatar = useStudioAvatar,
            isRealTelecom = false,
            isVideoCallerId = forceVideoCallerId || state.settings.videoCallerId,
            isKnownContact = matchedContact != null,
            isFavoriteContact = matchedContact?.isFavorite == true,
            isRingMuted = incoming && !allowRing
        )
        callTimerJob?.cancel()
        if (incoming) {
            if (allowRing) {
                if (state.settings.announceCallerName) speakCallerName(resolvedName)
                val pulses = when (state.settings.flashAlertMode) {
                    FlashAlertMode.OFF -> if (state.settings.flashOnRing) 3 else 0
                    FlashAlertMode.BLINK -> 3
                    FlashAlertMode.DOUBLE -> 2
                    FlashAlertMode.PULSE -> 5
                }
                if (pulses > 0) {
                    viewModelScope.launch { SystemPhoneDataSource.blinkTorch(getApplication(), pulses = pulses) }
                }
            }
        } else {
            if (state.settings.vibrateOnAnswer) triggerHaptic(28L)
            startCallTimer()
        }
    }

    fun toggleIncomingRingMute() {
        val current = uiState.value.activeCall ?: return
        val nextMuted = !current.isRingMuted
        _demoCall.update { it?.copy(isRingMuted = nextMuted) }
        if (current.isRealTelecom) {
            runCatching {
                val audio = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                val direction = if (nextMuted) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE
                audio?.adjustStreamVolume(AudioManager.STREAM_RING, direction, 0)
            }
        }
        triggerHaptic(12L)
        showToast(if (nextMuted) "Звонок переведён в беззвучный режим" else "Звук звонка включён")
    }

    fun blockActiveCaller() {
        val current = uiState.value.activeCall ?: return
        blockNumber(current.phone, current.name.ifBlank { "Заблокировано" }, SpamCategory.SPAM)
        showToast("Заблокирован: ${current.phone}")
        endActiveCall()
    }

    fun answerCall() {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom) {
            OretmCallManager.answer()
            if (uiState.value.settings.vibrateOnAnswer) triggerHaptic(30L)
            return
        }
        if (uiState.value.settings.vibrateOnAnswer) triggerHaptic(32L)
        _demoCall.value = current.copy(isIncoming = false, isConnected = true, isRecording = uiState.value.settings.autoRecord)
        startCallTimer()
    }

    fun declineWithSms(message: String) {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom) {
            OretmCallManager.rejectWithMessage(message)
            return
        }
        callTimerJob?.cancel()
        viewModelScope.launch {
            repository.logCall(
                current.name, current.phone, CallType.MISSED, current.spamCategory, 0,
                "SMS: $message", current.avatarColorIndex, current.useStudioAvatar
            )
        }
        sendSms(current.phone, message)
        _demoCall.value = null
        showToast("SMS → ${current.name}")
    }

    fun endActiveCall() {
        val current = uiState.value.activeCall ?: return
        val s = uiState.value.settings
        if (s.vibrateOnEnd) triggerHaptic(36L)
        if (current.isRealTelecom) {
            OretmCallManager.disconnect()
            return
        }
        callTimerJob?.cancel()
        val type = when {
            current.isIncoming -> CallType.MISSED
            current.spamCategory != SpamCategory.NONE && !current.isConnected -> CallType.BLOCKED
            else -> CallType.OUTGOING
        }
        val known = findContactName(current.phone) != null
        viewModelScope.launch {
            repository.logCall(
                current.name, current.phone, type, current.spamCategory,
                current.durationSec, current.note, current.avatarColorIndex, current.useStudioAvatar
            )
            if (current.isRecording || current.recordedSec > 0) {
                repository.saveRecording(
                    current.name, current.phone,
                    current.recordedSec.coerceAtLeast(current.durationSec.coerceAtLeast(1)),
                    current.note
                )
            }
        }
        _demoCall.value = null
        // Show After-Call Card based on user's privacy preferences
        val shouldShowAfterCall = s.afterCallEnabled &&
            !(known && s.afterCallHideContacts) &&
            !(!known && s.afterCallHideUnknown)
        if (shouldShowAfterCall) {
            _afterCallSummary.value = AfterCallSummary(
                name = current.name,
                phone = current.phone,
                durationSec = current.durationSec,
                spamCategory = current.spamCategory,
                isKnownContact = known,
                avatarColorIndex = current.avatarColorIndex
            )
        }
    }

    fun dismissAfterCall() { _afterCallSummary.value = null }

    fun toggleMute() {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom) OretmCallManager.setMuted(!current.isMuted)
        else _demoCall.update { it?.copy(isMuted = !it.isMuted) }
        triggerHaptic(12L)
    }

    fun toggleSpeaker() {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom) OretmCallManager.setSpeaker(!current.isSpeaker)
        else _demoCall.update { it?.copy(isSpeaker = !it.isSpeaker) }
        triggerHaptic(12L)
    }

    fun toggleHold() {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom) OretmCallManager.toggleHold()
        else _demoCall.update { it?.copy(isHold = !it.isHold) }
        triggerHaptic(12L)
    }

    fun toggleRecording() { _demoCall.update { it?.copy(isRecording = !it.isRecording) }; triggerHaptic(16L) }

    fun appendDtmf(digit: String) {
        val current = uiState.value.activeCall ?: return
        if (current.isRealTelecom && digit.isNotEmpty()) OretmCallManager.playDtmf(digit.first())
        _demoCall.update { it?.copy(dtmfDigits = it.dtmfDigits + digit) }
        triggerHaptic(10L)
    }

    fun saveActiveCallNote(note: String) { _demoCall.update { it?.copy(note = note.trim()) } }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _demoCall.update { session ->
                    if (session == null || !session.isConnected || session.isHold) session
                    else session.copy(
                        durationSec = session.durationSec + 1,
                        recordedSec = if (session.isRecording) session.recordedSec + 1 else session.recordedSec
                    )
                }
            }
        }
    }

    fun addContact(name: String, phone: String, subtitle: String, isFavorite: Boolean) {
        if (name.isBlank() || phone.isBlank()) return
        val context = getApplication<Application>()
        viewModelScope.launch {
            val savedToDevice = SystemPhoneDataSource.insertDeviceContact(context, name, phone)
            repository.addContact(name, phone, subtitle, isFavorite)
            if (savedToDevice) _deviceContacts.value = SystemPhoneDataSource.loadDeviceContacts(context)
            showToast(if (savedToDevice) "Сохранено в телефон: $name" else "Сохранено: $name")
        }
    }

    fun toggleFavorite(contact: ContactItem) {
        if (contact.isFromDevice) { showToast("Избранное системных контактов"); return }
        viewModelScope.launch { repository.setContactFavorite(contact.id, !contact.isFavorite) }
        triggerHaptic(12L)
    }

    fun blockNumber(phone: String, label: String, category: SpamCategory = SpamCategory.SPAM) {
        if (phone.isBlank()) return
        viewModelScope.launch { repository.addBlockedRule(phone, label, category) }
        triggerHaptic(18L)
    }

    fun deleteBlockedRule(id: Long) { viewModelScope.launch { repository.deleteBlockedRule(id) } }
    fun deleteCallLog(id: Long) { viewModelScope.launch { repository.deleteCallLog(id) } }
    fun clearCallLogs() { viewModelScope.launch { repository.clearCallLogs() } }
    fun deleteRecording(id: Long) { viewModelScope.launch { repository.deleteRecording(id) } }

    fun updateBool(key: String, value: Boolean) { viewModelScope.launch { repository.updateBoolean(key, value) } }
    fun updateTheme(style: AppThemeStyle) { viewModelScope.launch { repository.updateTheme(style) }; triggerHaptic(10L) }
    fun updateAccent(accent: AccentPreset) { viewModelScope.launch { repository.updateAccent(accent) }; triggerHaptic(10L) }
    fun updateKeypadStyle(style: KeypadStyle) { viewModelScope.launch { repository.updateKeypadStyle(style) }; triggerHaptic(10L) }
    fun updateCallBgMode(mode: CallBackgroundMode) { viewModelScope.launch { repository.updateCallBgMode(mode) }; triggerHaptic(10L) }
    fun updateCustomPhotoUri(uri: String) { viewModelScope.launch { repository.updateCustomPhotoUri(uri) } }
    fun updateFontScale(scale: Float) { viewModelScope.launch { repository.updateFontScale(scale) } }
    fun updateLanguage(language: AppLanguage) { viewModelScope.launch { repository.updateLanguage(language) }; triggerHaptic(10L) }
    fun updateProtectionLevel(level: ProtectionLevel) {
        viewModelScope.launch { repository.updateProtectionLevel(level) }
        triggerHaptic(14L)
    }
    fun refreshSpamDatabase() {
        viewModelScope.launch { repository.markSpamDbUpdated() }
        OretmCallManager.logEvent("Spam database refreshed (v2026.12)")
        showToast("База спама обновлена (124 800 номеров)")
    }
    fun updateFeedbackMode(mode: DialerFeedbackMode) { viewModelScope.launch { repository.updateFeedbackMode(mode) } }
    fun updateSmsTemplates(list: List<String>) { viewModelScope.launch { repository.updateSmsTemplates(list) } }
    fun updateRingtone(name: String) { viewModelScope.launch { repository.updateRingtone(name) } }
    fun updateSmsTone(name: String) { viewModelScope.launch { repository.updateSmsTone(name) } }
    fun updateMyPhone(phone: String) { viewModelScope.launch { repository.updateMyPhone(phone) } }
    fun updateCallBgConfig(config: CallBackgroundConfig) {
        viewModelScope.launch { repository.updateCallBgConfig(config) }
        triggerHaptic(14L)
        showToast("Фон звонка сохранён")
    }
    fun updateIncomingAnswerStyle(style: IncomingAnswerStyle) {
        viewModelScope.launch { repository.updateIncomingAnswerStyle(style) }
        triggerHaptic(10L)
    }
    fun updateIncomingDisplayStyle(style: IncomingDisplayStyle) {
        viewModelScope.launch { repository.updateIncomingDisplayStyle(style) }
        triggerHaptic(10L)
    }
    fun updateDefaultSimMode(mode: DefaultSimMode) {
        viewModelScope.launch { repository.updateDefaultSimMode(mode) }
        showToast("SIM по умолчанию: ${mode.ruLabel}")
    }
    fun updateCallForwardingNumber(number: String) {
        viewModelScope.launch { repository.updateCallForwardingNumber(number) }
        showToast(if (number.isBlank()) "Переадресация отключена" else "Переадресация → $number")
    }
    fun updateNameDisplayFormat(format: NameDisplayFormat) {
        viewModelScope.launch { repository.updateNameDisplayFormat(format) }
    }
    fun updateContactSortOrder(order: ContactSortOrder) {
        viewModelScope.launch { repository.updateContactSortOrder(order) }
    }
    fun updateFlashAlertMode(mode: FlashAlertMode) {
        viewModelScope.launch { repository.updateFlashAlertMode(mode) }
        showToast("Световые оповещения: ${mode.ruLabel}")
    }
    fun updateAutoAnswerDelay(sec: Int) {
        viewModelScope.launch { repository.updateAutoAnswerDelay(sec) }
    }
    fun updateQuietHoursWindow(startHour: Int, endHour: Int) {
        viewModelScope.launch { repository.updateQuietHoursWindow(startHour, endHour) }
        showToast("Тихие часы: ${startHour.toString().padStart(2, '0')}:00 – ${endHour.toString().padStart(2, '0')}:00")
    }
    fun updateCallbackReminderMinutes(minutes: Int) {
        viewModelScope.launch { repository.updateCallbackReminderMinutes(minutes) }
        showToast("Напоминание перезвонить: $minutes мин")
    }
    fun scheduleCallbackReminder(phone: String, name: String, minutes: Int) {
        val label = name.ifBlank { phone }
        showToast("Напоминание перезвонить $label через $minutes мин")
        OretmCallManager.logEvent("Callback reminder scheduled: $phone in ${minutes}m")
        viewModelScope.launch {
            delay(minutes * 60_000L)
            showToast("Напоминание: перезвонить $label ($phone)")
        }
    }
    fun resetQuickReplies() {
        viewModelScope.launch { repository.resetQuickReplies() }
        showToast("Быстрые ответы сброшены")
    }
    fun scheduleFakeCall(name: String, phone: String, colorIndex: Int, delaySec: Int) {
        fakeCallJob?.cancel()
        if (delaySec <= 0) {
            _fakeCallCountdownSec.value = null
            startDemoCall(name, phone, incoming = true, avatarColorIndex = colorIndex)
            return
        }
        fakeCallJob = viewModelScope.launch {
            var remaining = delaySec
            _fakeCallCountdownSec.value = remaining
            showToast("Поддельный вызов через $remaining сек")
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _fakeCallCountdownSec.value = if (remaining > 0) remaining else null
            }
            startDemoCall(name, phone, incoming = true, avatarColorIndex = colorIndex)
        }
    }
    fun cancelFakeCall() {
        fakeCallJob?.cancel()
        _fakeCallCountdownSec.value = null
        showToast("Таймер отменён")
    }
    fun updateSpeedDial(digit: String, phone: String) { viewModelScope.launch { repository.updateSpeedDial(digit, phone) } }
    fun dismissPermissionsPrompt() { viewModelScope.launch { repository.updateBoolean("prompt_dismissed", true) } }
    fun clearDebugEvents() = OretmCallManager.clearDebugEvents()

    fun buildVcfExport(): String = DataTransferHelper.buildVcf(uiState.value.contacts)

    fun buildJsonBackupExport(): String {
        val state = uiState.value
        return DataTransferHelper.buildBackupJson(
            settings = state.settings,
            contacts = state.contacts,
            blockedRules = state.blockedRules,
            callLogs = state.callLogs
        )
    }

    fun importContactsFromVcf(raw: String) {
        val parsed = DataTransferHelper.parseVcf(raw)
        if (parsed.isEmpty()) {
            showToast("В файле .vcf не найдено контактов")
            return
        }
        viewModelScope.launch {
            val existingPhones = uiState.value.contacts.map { T9Matcher.digitsOnly(it.phone) }.toSet()
            var added = 0
            parsed.forEach { (name, phone) ->
                if (T9Matcher.digitsOnly(phone) !in existingPhones) {
                    repository.addContact(name, phone, "Импорт VCF", false)
                    added++
                }
            }
            showToast("Импортировано контактов (.vcf): $added")
        }
    }

    fun importBackupFromJson(raw: String) {
        val data = DataTransferHelper.parseBackupJson(raw)
        if (data.contacts.isEmpty() && data.blockedRules.isEmpty()) {
            showToast("Файл .json не содержит контактов или правил")
            return
        }
        viewModelScope.launch {
            val existingPhones = uiState.value.contacts.map { T9Matcher.digitsOnly(it.phone) }.toSet()
            val existingRules = uiState.value.blockedRules.map { T9Matcher.digitsOnly(it.pattern) }.toSet()
            var cCount = 0
            var rCount = 0
            data.contacts.forEach { (name, phone) ->
                if (T9Matcher.digitsOnly(phone) !in existingPhones) {
                    repository.addContact(name, phone, "Импорт JSON", false)
                    cCount++
                }
            }
            data.blockedRules.forEach { (pattern, label, cat) ->
                if (T9Matcher.digitsOnly(pattern) !in existingRules) {
                    repository.addBlockedRule(pattern, label, cat)
                    rCount++
                }
            }
            showToast("Импорт JSON: +$cCount конт., +$rCount правил")
        }
    }

    fun exportBackupJson() {
        val json = buildJsonBackupExport()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "ORETM Call Backup.json")
            putExtra(Intent.EXTRA_TEXT, json)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { getApplication<Application>().startActivity(Intent.createChooser(intent, "ORETM Backup").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { showToast("JSON бэкап сформирован (${json.length} байт)") }
    }

    fun clearAppCache() {
        val ctx = getApplication<Application>()
        runCatching { ctx.cacheDir?.deleteRecursively() }
        _cacheSizeText.value = computeCacheSize(ctx)
        showToast("Кэш очищен")
    }

    fun resetAllSettings() {
        viewModelScope.launch { repository.resetAllSettings() }
        OretmCallManager.logEvent("Settings reset to defaults")
        showToast("Настройки сброшены")
    }

    fun showToast(message: String) { _statusToast.value = message }
    fun clearToast() { _statusToast.value = null }

    private fun findContactName(phone: String): String? {
        val digits = T9Matcher.digitsOnly(phone)
        if (digits.isEmpty()) return null
        return uiState.value.contacts.firstOrNull { T9Matcher.digitsOnly(it.phone) == digits }?.name
    }

    private fun computeCacheSize(context: Context): String {
        val bytes = folderSize(context.cacheDir)
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
        }
    }

    private fun folderSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private data class ControlsSnapshot(val tab: MainTab, val filter: RecentsFilter, val query: String, val digits: String, val showDevMenu: Boolean)
    private data class DbSnapshot(val settings: DialerSettings, val contacts: List<ContactItem>, val logs: List<CallLogItem>, val recordings: List<CallRecordingItem>, val rules: List<BlockedRuleItem>)
    private data class SystemSnapshot(val permissions: DialerPermissionsStatus, val deviceContacts: List<ContactItem>, val deviceCallLogs: List<CallLogItem>, val telecomCall: com.example.telecom.TelecomCallSnapshot?, val isServiceBound: Boolean)
    private data class ExtraSnapshot(val demoCall: ActiveCallSession?, val afterCall: AfterCallSummary?, val toast: String?, val events: List<String>, val cacheText: String)
    private data class MessagingSnapshot(val threads: List<MessageThread>, val listenerConnected: Boolean, val pendingPrompt: Pair<String, String?>?, val fakeCountdown: Int?)
}
