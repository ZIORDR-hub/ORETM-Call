package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.MainTab
import com.example.data.SpamCategory
import com.example.messaging.OretmMessageHub
import com.example.telecom.CallerInfoResolver
import com.example.telecom.SystemPhoneDataSource
import com.example.ui.components.AfterCallDialog
import com.example.ui.components.DefaultDialerPromptCard
import com.example.ui.components.DeveloperMenuDialog
import com.example.ui.components.FpsOverlayBadge
import com.example.ui.components.HyperOsBottomBar
import com.example.ui.components.PermissionsOnboardingDialog
import com.example.ui.i18n.Localization
import com.example.ui.screens.CallBackgroundEditorScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.InCallScreen
import com.example.ui.screens.IncomingCallScreen
import com.example.ui.screens.KeypadScreen
import com.example.ui.screens.MessagesHubScreen
import com.example.ui.screens.RecentsScreen
import com.example.ui.screens.settings.SettingsHubScreen
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.OretmCallTheme
import com.example.ui.viewmodel.DialerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialPhone = extractTelUri(intent)
        setContent { OretmCallApp(initialDialNumber = initialPhone) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun extractTelUri(intent: Intent?): String? {
        val data: Uri = intent?.data ?: return null
        return if (data.scheme.equals("tel", ignoreCase = true)) data.schemeSpecificPart else null
    }
}

@Composable
fun OretmCallApp(
    initialDialNumber: String? = null,
    viewModel: DialerViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.settings.language) { Localization.getStrings(state.settings.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val tabs = remember { MainTab.entries }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })

    var showCallBgEditor by remember { mutableStateOf(false) }
    var isChatDetailOpen by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionsAndSync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.refreshPermissionsAndSync() }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { viewModel.refreshPermissionsAndSync() }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { viewModel.refreshPermissionsAndSync() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.updateCustomPhotoUri(uri.toString())
            viewModel.showToast("Фон вызова обновлён")
        }
    }

    val exportVcfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/vcard")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.buildVcfExport().toByteArray(Charsets.UTF_8))
                }
                viewModel.showToast("Контакты экспортированы (.vcf)")
            }.onFailure { viewModel.showToast("Не удалось сохранить .vcf") }
        }
    }

    val importVcfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                viewModel.importContactsFromVcf(raw)
            }.onFailure { viewModel.showToast("Не удалось прочитать .vcf") }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.buildJsonBackupExport().toByteArray(Charsets.UTF_8))
                }
                viewModel.showToast("Бэкап сохранён (.json)")
            }.onFailure { viewModel.showToast("Не удалось сохранить .json") }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                viewModel.importBackupFromJson(raw)
            }.onFailure { viewModel.showToast("Не удалось прочитать .json") }
        }
    }

    val requestDefaultDialer: () -> Unit = {
        val intent = SystemPhoneDataSource.createRequestDefaultDialerIntent(context)
        if (intent != null) defaultDialerLauncher.launch(intent)
        else viewModel.showToast("Системный запрос роли недоступен")
    }

    val requestRuntimePermissions: () -> Unit = {
        permissionsLauncher.launch(SystemPhoneDataSource.requiredRuntimePermissions)
    }

    val requestOverlayPermission: () -> Unit = {
        runCatching {
            overlayPermissionLauncher.launch(SystemPhoneDataSource.createOverlayPermissionIntent(context))
        }.onFailure {
            viewModel.showToast("Настройка «Поверх других окон» недоступна")
        }
    }

    val requestNotificationAccess: () -> Unit = {
        runCatching {
            context.startActivity(OretmMessageHub.createNotificationSettingsIntent())
        }.onFailure {
            viewModel.showToast("Настройка доступа к уведомлениям недоступна")
        }
    }

    LaunchedEffect(initialDialNumber) {
        if (!initialDialNumber.isNullOrBlank()) viewModel.setDialedDigits(initialDialNumber)
    }
    LaunchedEffect(pagerState.currentPage) { viewModel.selectTab(tabs[pagerState.currentPage]) }
    LaunchedEffect(state.statusToast) {
        state.statusToast?.let { msg -> snackbarHostState.showSnackbar(msg); viewModel.clearToast() }
    }

    BackHandler(enabled = state.pendingCallPrompt != null) { viewModel.dismissCallPrompt() }
    BackHandler(enabled = state.activeCall != null) { viewModel.endActiveCall() }
    BackHandler(enabled = state.activeCall == null && state.pendingCallPrompt == null && !showCallBgEditor && !isChatDetailOpen && pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    OretmCallTheme(
        style = state.settings.themeStyle,
        accentPreset = state.settings.accentPreset,
        fontScale = state.settings.fontScale,
        liquidGlassEnabled = state.settings.liquidGlassEnabled
    ) {
        val extra = LocalOretmColors.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Subtle Graphite ambient glow in Cornflower/Sky Blue
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = extra.heroGlow,
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.85f, size.height * 0.06f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1
                ) { pageIndex ->
                    when (tabs[pageIndex]) {
                        MainTab.KEYPAD -> KeypadScreen(
                            digits = state.dialedDigits,
                            contacts = state.contacts,
                            keypadStyle = state.settings.keypadStyle,
                            speedDial = state.settings.speedDial,
                            isDefaultDialer = state.permissions.isDefaultDialer,
                            strings = strings,
                            onLogoTap = viewModel::onLogoTap,
                            onDigit = viewModel::appendDigit,
                            onLongPressDigit = viewModel::onLongPressDigit,
                            onBackspace = viewModel::backspaceDigit,
                            onClear = viewModel::clearDigits,
                            onCall = { phone, name -> viewModel.placeCall(phone, name) },
                            onDemoCall = { name, phone, colorIdx, studio ->
                                viewModel.startDemoCall(name, phone, incoming = false, avatarColorIndex = colorIdx, useStudioAvatar = studio)
                            },
                            onSms = { phone -> viewModel.sendSms(phone) },
                            onCreateContact = { name, phone -> viewModel.addContact(name, phone, "", false) },
                            onRequestDefault = requestDefaultDialer
                        )
                        MainTab.RECENTS -> RecentsScreen(
                            callLogs = state.callLogs,
                            filter = state.recentsFilter,
                            searchQuery = state.searchQuery,
                            strings = strings,
                            onFilterChange = viewModel::selectFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onCallNative = { phone, name -> viewModel.placeCall(phone, name) },
                            onCallDemo = { log ->
                                viewModel.startDemoCall(log.name, log.phone, false, log.spamCategory, log.avatarColorIndex, log.useStudioAvatar)
                            },
                            onSms = { phone -> viewModel.sendSms(phone) },
                            onBlock = { log -> viewModel.blockNumber(log.phone, log.name, SpamCategory.SPAM) },
                            onDelete = viewModel::deleteCallLog,
                            onClearAll = viewModel::clearCallLogs,
                            onTestIncoming = {
                                viewModel.startDemoCall(AppDatabase.TEST_LINE_NAME, AppDatabase.TEST_LINE_PHONE, incoming = true, useStudioAvatar = true)
                            }
                        )
                        MainTab.MESSAGES -> MessagesHubScreen(
                            threads = state.messageThreads,
                            hasNotificationAccess = state.permissions.notificationAccess,
                            isListenerConnected = state.isNotificationListenerConnected,
                            onRequestNotificationAccess = requestNotificationAccess,
                            onOpenThread = viewModel::markMessageThreadRead,
                            onSendReply = viewModel::replyToMessageThread,
                            onCall = { phone, name -> viewModel.placeCall(phone, name) },
                            onNewSms = { phone -> viewModel.sendSms(phone) },
                            onDeleteThread = viewModel::deleteMessageThread,
                            onActiveChatChanged = { isChatDetailOpen = it }
                        )
                        MainTab.CONTACTS -> ContactsScreen(
                            contacts = state.contacts,
                            searchQuery = state.searchQuery,
                            strings = strings,
                            nameFormat = state.settings.nameDisplayFormat,
                            sortOrder = state.settings.contactSortOrder,
                            showPhotos = state.settings.showContactPhotos,
                            compactMode = state.settings.compactContactList,
                            onSearchChange = viewModel::updateSearchQuery,
                            onAddContact = viewModel::addContact,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCallNative = { c -> viewModel.placeCall(c.phone, c.name) },
                            onCallDemo = { c -> viewModel.startDemoCall(c.name, c.phone, false, c.spamCategory, c.avatarColorIndex, c.useStudioAvatar) },
                            onSms = { c -> viewModel.sendSms(c.phone) }
                        )
                        MainTab.SHIELD -> SettingsHubScreen(
                            settings = state.settings,
                            permissions = state.permissions,
                            blockedRules = state.blockedRules,
                            cacheSizeText = state.cacheSizeText,
                            fakeCallCountdownSec = state.fakeCallCountdownSec,
                            strings = strings,
                            onLogoTap = viewModel::onLogoTap,
                            onOpenCallBgEditor = { showCallBgEditor = true },
                            onRequestDefaultDialer = requestDefaultDialer,
                            onRequestPermissions = requestRuntimePermissions,
                            onRequestOverlayPermission = requestOverlayPermission,
                            onRequestNotificationAccess = requestNotificationAccess,
                            onPickGalleryPhoto = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onToggle = viewModel::updateBool,
                            onProtectionLevel = viewModel::updateProtectionLevel,
                            onRefreshSpamDb = viewModel::refreshSpamDatabase,
                            onAddRule = viewModel::blockNumber,
                            onDeleteRule = viewModel::deleteBlockedRule,
                            onFeedbackMode = viewModel::updateFeedbackMode,
                            onSpeedDialChange = viewModel::updateSpeedDial,
                            onTestTts = { viewModel.speakCallerName(AppDatabase.TEST_LINE_NAME) },
                            onSaveSmsTemplates = viewModel::updateSmsTemplates,
                            onResetQuickReplies = viewModel::resetQuickReplies,
                            onFlashAlertMode = viewModel::updateFlashAlertMode,
                            onAutoAnswerDelay = viewModel::updateAutoAnswerDelay,
                            onAnswerStyle = viewModel::updateIncomingAnswerStyle,
                            onDisplayStyle = viewModel::updateIncomingDisplayStyle,
                            onDefaultSim = viewModel::updateDefaultSimMode,
                            onForwardingChange = viewModel::updateCallForwardingNumber,
                            onNameFormat = viewModel::updateNameDisplayFormat,
                            onSortOrder = viewModel::updateContactSortOrder,
                            onScheduleFakeCall = viewModel::scheduleFakeCall,
                            onCancelFakeCall = viewModel::cancelFakeCall,
                            onTheme = viewModel::updateTheme,
                            onAccent = viewModel::updateAccent,
                            onCallBg = viewModel::updateCallBgMode,
                            onKeypadStyle = viewModel::updateKeypadStyle,
                            onFontScale = viewModel::updateFontScale,
                            onLanguage = viewModel::updateLanguage,
                            onRingtone = viewModel::updateRingtone,
                            onSmsTone = viewModel::updateSmsTone,
                            onUpdateMyPhone = viewModel::updateMyPhone,
                            onClearCache = viewModel::clearAppCache,
                            onExportBackup = viewModel::exportBackupJson,
                            onExportVcf = { runCatching { exportVcfLauncher.launch("ORETM_Contacts.vcf") } },
                            onImportVcf = { runCatching { importVcfLauncher.launch(arrayOf("text/vcard", "text/x-vcard", "*/*")) } },
                            onExportJsonFile = { runCatching { exportJsonLauncher.launch("ORETM_Backup.json") } },
                            onImportJsonFile = { runCatching { importJsonLauncher.launch(arrayOf("application/json", "*/*")) } },
                            onQuietHoursWindow = viewModel::updateQuietHoursWindow,
                            onCallbackReminderMinutes = viewModel::updateCallbackReminderMinutes,
                            onShowMessage = viewModel::showToast
                        )
                    }
                }
            }

            // HyperOS Floating Bottom Navigation Bar
            val unreadCount = remember(state.messageThreads) { state.messageThreads.sumOf { it.unreadCount } }
            if (state.activeCall == null && !showCallBgEditor && !(tabs[pagerState.currentPage] == MainTab.MESSAGES && isChatDetailOpen)) {
                HyperOsBottomBar(
                    activeTab = tabs[pagerState.currentPage],
                    strings = strings,
                    unreadMessagesCount = unreadCount,
                    onSelectTab = { tab -> scope.launch { pagerState.animateScrollToPage(tabs.indexOf(tab)) } },
                    modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 600.dp)
                )
            }

            // Live FPS Overlay when toggled in Developer Menu
            if (state.settings.showFpsCounter) {
                FpsOverlayBadge(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 12.dp, top = 6.dp)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars).padding(top = 8.dp)
            )

            // First-launch Onboarding Dialog
            if (!state.settings.permissionsPromptDismissed &&
                (!state.permissions.isDefaultDialer || !state.permissions.allCoreGranted) &&
                state.activeCall == null
            ) {
                PermissionsOnboardingDialog(
                    status = state.permissions,
                    strings = strings,
                    onRequestDefaultDialer = requestDefaultDialer,
                    onRequestPermissions = requestRuntimePermissions,
                    onDismiss = viewModel::dismissPermissionsPrompt
                )
            }

            // After-Call Summary Card
            state.afterCallSummary?.let { summary ->
                AfterCallDialog(
                    summary = summary,
                    strings = strings,
                    onSaveContact = { viewModel.addContact(summary.name, summary.phone, "", false) },
                    onBlock = { viewModel.blockNumber(summary.phone, summary.name, SpamCategory.SPAM) },
                    onSendSms = { viewModel.sendSms(summary.phone) },
                    onScheduleReminder = { min -> viewModel.scheduleCallbackReminder(summary.phone, summary.name, min) },
                    onDismiss = viewModel::dismissAfterCall
                )
            }

            // Secret Developer Menu (3 taps on logo)
            if (state.showDevMenu) {
                DeveloperMenuDialog(
                    permissions = state.permissions,
                    isServiceBound = state.isInCallServiceBound,
                    showFpsCounter = state.settings.showFpsCounter,
                    events = state.debugEvents,
                    onToggleFps = { viewModel.updateBool("show_fps", it) },
                    onTestSpamCall = {
                        viewModel.startDemoCall("Spam Test Line", "+49 151 0000 0001", true, SpamCategory.SPAM)
                    },
                    onTestVideoCallerId = {
                        viewModel.startDemoCall(AppDatabase.TEST_LINE_NAME, AppDatabase.TEST_LINE_PHONE, true, useStudioAvatar = true, forceVideoCallerId = true)
                    },
                    onTestHdCall = {
                        viewModel.startDemoCall(AppDatabase.TEST_LINE_NAME, AppDatabase.TEST_LINE_PHONE, false, useStudioAvatar = true)
                    },
                    onResetSettings = viewModel::resetAllSettings,
                    onClearLogs = viewModel::clearDebugEvents,
                    onDismiss = viewModel::closeDevMenu
                )
            }

            // 1-Tap Default Dialer / Test Call bottom prompt card (when Call tapped without ROLE_DIALER)
            AnimatedVisibility(
                visible = state.pendingCallPrompt != null,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                val (promptPhone, promptName) = state.pendingCallPrompt ?: return@AnimatedVisibility
                DefaultDialerPromptCard(
                    targetName = promptName.orEmpty(),
                    targetPhone = promptPhone,
                    onSetDefaultDialer = {
                        viewModel.dismissCallPrompt()
                        requestDefaultDialer()
                    },
                    onTestCall = viewModel::launchTestCallFromPrompt,
                    onDismiss = viewModel::dismissCallPrompt
                )
            }

            // Fullscreen Interactive Call Background Constructor Overlay
            AnimatedVisibility(
                visible = showCallBgEditor,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 4 }) + fadeOut()
            ) {
                CallBackgroundEditorScreen(
                    initialConfig = state.settings.callBackgroundConfig,
                    onCancel = { showCallBgEditor = false },
                    onSave = { config ->
                        viewModel.updateCallBgConfig(config)
                        showCallBgEditor = false
                    }
                )
            }

            // Fullscreen Incoming / Active Call UI Overlay
            AnimatedVisibility(
                visible = state.activeCall != null,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                val session = state.activeCall ?: return@AnimatedVisibility
                if (session.isIncoming) {
                    val quietActive = state.settings.quietHoursEnabled &&
                        CallerInfoResolver.isWithinQuietHours(
                            state.settings.quietHoursStartHour,
                            state.settings.quietHoursEndHour
                        )
                    IncomingCallScreen(
                        session = session,
                        callBgConfig = state.settings.callBackgroundConfig,
                        answerStyle = state.settings.incomingAnswerStyle,
                        displayStyle = state.settings.incomingDisplayStyle,
                        strings = strings,
                        smsTemplates = state.settings.smsTemplates,
                        showQuickReplies = state.settings.quickRepliesEnabled,
                        autoAnswerEnabled = state.settings.autoAnswerEnabled,
                        autoAnswerDelaySec = state.settings.autoAnswerDelaySec,
                        isQuietHoursActive = quietActive,
                        pocketGuardEnabled = state.settings.pocketGuardEnabled,
                        onAnswer = viewModel::answerCall,
                        onDecline = viewModel::endActiveCall,
                        onToggleMuteRing = viewModel::toggleIncomingRingMute,
                        onBlockCaller = viewModel::blockActiveCaller,
                        onSmsReject = viewModel::declineWithSms
                    )
                } else {
                    InCallScreen(
                        session = session,
                        callBgConfig = state.settings.callBackgroundConfig,
                        strings = strings,
                        onToggleMute = viewModel::toggleMute,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onToggleHold = viewModel::toggleHold,
                        onToggleRecord = viewModel::toggleRecording,
                        onAppendDtmf = viewModel::appendDtmf,
                        onSaveNote = viewModel::saveActiveCallNote,
                        onEndCall = viewModel::endActiveCall,
                        pocketGuardEnabled = state.settings.pocketGuardEnabled
                    )
                }
            }
        }
    }
}
