package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveCallSession
import com.example.data.CallBackgroundConfig
import com.example.data.IncomingAnswerStyle
import com.example.data.IncomingDisplayStyle
import com.example.data.SpamCategory
import com.example.telecom.CallerInfoResolver
import com.example.telecom.CallerTrustStatus
import com.example.ui.components.ContactAvatar
import com.example.ui.components.PocketGuardOverlay
import com.example.ui.components.SpamBadge
import com.example.ui.components.rememberProximityCovered
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.BorderWhite12
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CrispSilver
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteCardHigh
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun IncomingCallScreen(
    session: ActiveCallSession,
    callBgConfig: CallBackgroundConfig,
    answerStyle: IncomingAnswerStyle = IncomingAnswerStyle.SLIDER,
    displayStyle: IncomingDisplayStyle = IncomingDisplayStyle.FULLSCREEN,
    strings: AppStrings,
    smsTemplates: List<String> = emptyList(),
    showQuickReplies: Boolean = true,
    autoAnswerEnabled: Boolean = false,
    autoAnswerDelaySec: Int = 5,
    isQuietHoursActive: Boolean = false,
    pocketGuardEnabled: Boolean = true,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onToggleMuteRing: () -> Unit = {},
    onBlockCaller: () -> Unit = onDecline,
    onSmsReject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val glassCard = GraphiteCard.copy(alpha = 0.88f)
    val glassHigh = GraphiteCardHigh.copy(alpha = 0.90f)
    val onCallFg = PureWhite
    val onCallSubtle = CrispSilver

    var showSmsSheet by remember { mutableStateOf(false) }
    var pocketUnlockOverride by remember(session.phone, session.isIncoming) { mutableStateOf(false) }
    val isProximityCovered = rememberProximityCovered(enabled = pocketGuardEnabled && session.isIncoming)

    val callerProfile = remember(session.name, session.phone, session.spamCategory, session.isKnownContact, session.useStudioAvatar) {
        CallerInfoResolver.resolve(
            name = session.name,
            phone = session.phone,
            spamCategory = session.spamCategory,
            isKnownContact = session.isKnownContact,
            useStudioAvatar = session.useStudioAvatar
        )
    }

    val trustColor = when (callerProfile.status) {
        CallerTrustStatus.TRUSTED -> SuccessGreen
        CallerTrustStatus.ORGANIZATION -> SkyBlue
        CallerTrustStatus.SPAM_WARNING -> DangerRed
    }
    val trustIcon = when (callerProfile.status) {
        CallerTrustStatus.TRUSTED -> Icons.Rounded.VerifiedUser
        CallerTrustStatus.ORGANIZATION -> Icons.Rounded.Business
        CallerTrustStatus.SPAM_WARNING -> Icons.Rounded.Warning
    }

    val currentOnAnswer by rememberUpdatedState(onAnswer)
    var autoAnswerRemaining by remember(session.phone, session.isIncoming, autoAnswerEnabled, autoAnswerDelaySec) {
        mutableIntStateOf(if (autoAnswerEnabled && session.isIncoming) autoAnswerDelaySec.coerceAtLeast(1) else 0)
    }

    LaunchedEffect(session.phone, session.isIncoming, autoAnswerEnabled, autoAnswerDelaySec) {
        if (!autoAnswerEnabled || !session.isIncoming) return@LaunchedEffect
        var left = autoAnswerDelaySec.coerceAtLeast(1)
        while (left > 0) {
            autoAnswerRemaining = left
            delay(1000L)
            left--
        }
        autoAnswerRemaining = 0
        currentOnAnswer()
    }

    val pulse = rememberInfiniteTransition(label = "incoming_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.50f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Restart),
        label = "incoming_ring"
    )

    val resolvedTemplates = smsTemplates.filter { it.isNotBlank() }.ifEmpty {
        listOf(strings.quickSms1, strings.quickSms2, strings.quickSms3, strings.quickSms4)
    }

    val isEffectivelyMuted = session.isRingMuted || (isQuietHoursActive && !session.isFavoriteContact)

    // Floating Banner Mode («Входящий вызов — Кто звонит»)
    if (displayStyle == IncomingDisplayStyle.BANNER) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(GraphiteBg.copy(alpha = 0.56f))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = CornflowerBlue.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, CornflowerBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    LiveCallBackground(config = callBgConfig, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GraphiteCard.copy(alpha = 0.66f))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = trustColor, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Входящий вызов • ${callerProfile.status.ruLabel}",
                                color = trustColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ContactAvatar(
                                name = session.name,
                                colorIndex = session.avatarColorIndex,
                                size = 56.dp,
                                spamCategory = session.spamCategory,
                                useStudioAvatar = session.useStudioAvatar
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.name,
                                    fontFamily = RubikFamily,
                                    color = onCallFg,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = session.phone,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = onCallSubtle,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = callerProfile.regionCarrier,
                                    color = SkyBlue,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (autoAnswerEnabled && autoAnswerRemaining > 0) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "Автоответ через ${autoAnswerRemaining}с",
                                        color = SuccessGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isEffectivelyMuted) CornflowerBlue.copy(alpha = 0.35f) else glassHigh)
                                    .border(1.dp, BorderWhite12, RoundedCornerShape(14.dp))
                                    .clickable { onToggleMuteRing() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isEffectivelyMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Без звука",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DangerRed.copy(alpha = 0.2f))
                                    .border(1.dp, DangerRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clickable { onBlockCaller() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Block, contentDescription = "Заблокировать", tint = DangerRed, modifier = Modifier.size(20.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DangerRed)
                                    .clickable { onDecline() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Отклонить", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SuccessGreen)
                                    .clickable { onAnswer() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Ответить", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            PocketGuardOverlay(
                visible = isProximityCovered && !pocketUnlockOverride,
                onUnlockOverride = { pocketUnlockOverride = true }
            )
        }
        return
    }

    // Fullscreen Interactive «Входящий вызов — Кто звонит» Screen
    Box(modifier = modifier.fillMaxSize()) {
        LiveCallBackground(config = callBgConfig)

        // Subtle Graphite-Cornflower vignette so the caller card always pops cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GraphiteBg.copy(alpha = 0.35f),
                            GraphiteBg.copy(alpha = 0.18f),
                            GraphiteBg.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Pill: «Входящий вызов — Кто звонит»
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(glassCard)
                    .border(1.dp, BorderWhite12, RoundedCornerShape(22.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (callerProfile.status == CallerTrustStatus.SPAM_WARNING) DangerRed else CornflowerBlue)
                )
                Text(
                    text = "Входящий вызов — Кто звонит",
                    color = onCallFg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
            }

            if (isQuietHoursActive && !session.isFavoriteContact) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CornflowerBlue.copy(alpha = 0.22f))
                        .border(1.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(14.dp))
                    Text("Тихие часы • звук приглушён", color = SkyBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Elevated Graphite-Cornflower «Кто звонит» Caller ID Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(22.dp, RoundedCornerShape(30.dp), ambientColor = CornflowerBlue.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                GraphiteCard.copy(alpha = 0.86f),
                                GraphiteBg.copy(alpha = 0.82f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        if (callerProfile.status == CallerTrustStatus.SPAM_WARNING) DangerRed.copy(alpha = 0.55f)
                        else CornflowerBlue.copy(alpha = 0.38f),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulsing 3D Contact Avatar with Cornflower Blue halo
                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val haloColor = when (callerProfile.status) {
                        CallerTrustStatus.SPAM_WARNING -> DangerRed
                        CallerTrustStatus.TRUSTED -> CornflowerBlue
                        CallerTrustStatus.ORGANIZATION -> SkyBlue
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val a = (1.52f - ringScale).coerceIn(0f, 0.52f)
                        drawCircle(
                            color = haloColor.copy(alpha = a),
                            radius = (size.minDimension / 2f) * (ringScale / 1.5f)
                        )
                        drawCircle(
                            color = SkyBlue.copy(alpha = a * 0.45f),
                            radius = (size.minDimension / 2f) * ((ringScale * 0.78f) / 1.5f)
                        )
                    }
                    ContactAvatar(
                        name = session.name,
                        colorIndex = session.avatarColorIndex,
                        size = 118.dp,
                        spamCategory = session.spamCategory,
                        useStudioAvatar = session.useStudioAvatar
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = session.name,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = onCallFg,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = session.phone,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 15.sp,
                    color = onCallSubtle
                )
                Spacer(Modifier.height(6.dp))

                // Region / Carrier Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(15.dp))
                    Text(
                        text = callerProfile.regionCarrier,
                        color = onCallSubtle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(12.dp))

                // ORETM Shield Status Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(trustColor.copy(alpha = 0.18f))
                        .border(1.dp, trustColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(trustIcon, contentDescription = null, tint = trustColor, modifier = Modifier.size(16.dp))
                    Text(
                        text = "ORETM Shield: ${callerProfile.status.ruLabel}",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (session.spamCategory != SpamCategory.NONE) {
                    Spacer(Modifier.height(8.dp))
                    SpamBadge(category = session.spamCategory, strings = strings)
                }

                if (session.isVideoCallerId) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Video Caller ID • HD Voice",
                        color = SkyBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (autoAnswerEnabled && autoAnswerRemaining > 0) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SuccessGreen.copy(alpha = 0.22f))
                            .border(1.dp, SuccessGreen.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Автоответ через ${autoAnswerRemaining}с",
                            color = SuccessGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Quick SMS Reject Templates Drawer
            if (showQuickReplies) {
                AnimatedVisibility(visible = showSmsSheet) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(glassCard)
                            .border(1.dp, CornflowerBlue.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Выберите быстрый SMS-ответ",
                            color = SkyBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        resolvedTemplates.forEach { msg ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(glassHigh)
                                    .border(1.dp, BorderWhite12, RoundedCornerShape(14.dp))
                                    .clickable { onSmsReject(msg) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(text = msg, color = onCallFg, fontSize = 13.5.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // 3 Quick Actions Row: «Без звука», «Отклонить с SMS», «Заблокировать»
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IncomingQuickActionTile(
                    icon = if (isEffectivelyMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = if (isEffectivelyMuted) "Тишина" else "Без звука",
                    tint = if (isEffectivelyMuted) SkyBlue else onCallFg,
                    containerColor = if (isEffectivelyMuted) CornflowerBlue.copy(alpha = 0.32f) else glassCard,
                    borderColor = if (isEffectivelyMuted) SkyBlue.copy(alpha = 0.6f) else BorderWhite12,
                    tag = "incoming_mute_btn",
                    onClick = onToggleMuteRing,
                    modifier = Modifier.weight(1f)
                )
                if (showQuickReplies) {
                    IncomingQuickActionTile(
                        icon = Icons.AutoMirrored.Rounded.Message,
                        label = "С SMS",
                        tint = if (showSmsSheet) SkyBlue else onCallFg,
                        containerColor = if (showSmsSheet) CornflowerBlue.copy(alpha = 0.32f) else glassCard,
                        borderColor = if (showSmsSheet) SkyBlue.copy(alpha = 0.6f) else BorderWhite12,
                        tag = "incoming_sms_button",
                        onClick = { showSmsSheet = !showSmsSheet },
                        modifier = Modifier.weight(1f)
                    )
                }
                IncomingQuickActionTile(
                    icon = Icons.Rounded.Block,
                    label = "Блок",
                    tint = DangerRed,
                    containerColor = DangerRed.copy(alpha = 0.16f),
                    borderColor = DangerRed.copy(alpha = 0.45f),
                    tag = "incoming_block_btn",
                    onClick = onBlockCaller,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            if (answerStyle == IncomingAnswerStyle.SLIDER) {
                // Smooth Drag-to-Answer (Right) / Drag-to-Decline (Left) Slider
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .clip(RoundedCornerShape(38.dp))
                        .background(glassCard)
                        .border(1.dp, CornflowerBlue.copy(alpha = 0.35f), RoundedCornerShape(38.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val density = LocalDensity.current
                    val maxTravelPx = with(density) { (maxWidth - 66.dp).toPx() / 2f }
                    var dragOffset by remember { mutableFloatStateOf(0f) }
                    val animatedOffset by animateFloatAsState(
                        targetValue = dragOffset,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                        label = "slider_drag"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "← ${strings.slideToDecline}",
                            color = DangerRed.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.slideToAnswer} →",
                            color = SuccessGreen.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val thumbColor = when {
                        dragOffset > maxTravelPx * 0.28f -> SuccessGreen
                        dragOffset < -maxTravelPx * 0.28f -> DangerRed
                        else -> CornflowerBlue
                    }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(thumbColor)
                            .border(1.5.dp, PureWhite.copy(alpha = 0.35f), CircleShape)
                            .pointerInput(maxTravelPx) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        when {
                                            dragOffset > maxTravelPx * 0.58f -> onAnswer()
                                            dragOffset < -maxTravelPx * 0.58f -> onDecline()
                                            else -> dragOffset = 0f
                                        }
                                    },
                                    onDragCancel = { dragOffset = 0f },
                                    onHorizontalDrag = { _, delta ->
                                        dragOffset = (dragOffset + delta).coerceIn(-maxTravelPx, maxTravelPx)
                                    }
                                )
                            }
                            .testTag("incoming_slider_thumb"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (dragOffset < -maxTravelPx * 0.28f) Icons.Rounded.CallEnd else Icons.Rounded.Call,
                            contentDescription = strings.slideToAnswer,
                            tint = PureWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Quick tap accessible buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DangerRed.copy(alpha = 0.20f))
                            .border(1.dp, DangerRed, CircleShape)
                            .clickable { onDecline() }
                            .testTag("incoming_decline_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = strings.slideToDecline, tint = DangerRed)
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen.copy(alpha = 0.20f))
                            .border(1.dp, SuccessGreen, CircleShape)
                            .clickable { onAnswer() }
                            .testTag("incoming_answer_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = strings.slideToAnswer, tint = SuccessGreen)
                    }
                }
            } else {
                // Classic Two Big Buttons Answer Mode
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(DangerRed)
                                .clickable { onDecline() }
                                .testTag("incoming_decline_big"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = strings.slideToDecline, tint = PureWhite, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Отклонить", color = onCallFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                                .clickable { onAnswer() }
                                .testTag("incoming_answer_big"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = strings.slideToAnswer, tint = PureWhite, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Ответить", color = onCallFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        PocketGuardOverlay(
            visible = isProximityCovered && !pocketUnlockOverride,
            onUnlockOverride = { pocketUnlockOverride = true }
        )
    }
}

@Composable
private fun IncomingQuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    containerColor: Color,
    borderColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = if (tint == DangerRed) PureWhite else tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
