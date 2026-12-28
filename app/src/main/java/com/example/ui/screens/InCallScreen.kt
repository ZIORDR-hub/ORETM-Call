package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveCallSession
import com.example.data.CallBackgroundConfig
import com.example.data.SpamCategory
import com.example.ui.components.ContactAvatar
import com.example.ui.components.PocketGuardOverlay
import com.example.ui.components.SpamBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.rememberProximityCovered
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.RubikFamily

@Composable
fun InCallScreen(
    session: ActiveCallSession,
    callBgConfig: CallBackgroundConfig,
    strings: AppStrings,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onToggleRecord: () -> Unit,
    onAppendDtmf: (String) -> Unit,
    onSaveNote: (String) -> Unit,
    onEndCall: () -> Unit,
    pocketGuardEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    val onCallFg = Color.White
    val onCallSubtle = Color(0xFFD6DEEC)
    val glassCircle = Color.White.copy(alpha = 0.14f)

    var showKeypad by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var pocketUnlockOverride by remember(session.phone) { mutableStateOf(false) }
    val isProximityCovered = rememberProximityCovered(enabled = pocketGuardEnabled)

    val pulseTransition = rememberInfiniteTransition(label = "avatar_sonar")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_scale"
    )
    val recBlink by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "rec_blink"
    )

    Box(modifier = modifier.fillMaxSize()) {
        LiveCallBackground(config = callBgConfig)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Status Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (session.isRecording) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(DangerRed.copy(alpha = 0.24f))
                            .border(1.dp, DangerRed.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FiberManualRecord,
                            contentDescription = strings.recording,
                            tint = DangerRed.copy(alpha = recBlink),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${strings.recording} ${formatDuration(session.recordedSec)}",
                            color = onCallFg,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = if (session.isHold) strings.onHold else "ORETM HD Voice",
                        color = onCallSubtle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    if (session.isVideoCallerId) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(extra.skyAccent.copy(alpha = 0.2f))
                                .border(1.dp, extra.skyAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Video Caller ID",
                                color = extra.skyAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // 3D Avatar + Sonar Pulse Rings
            Box(
                modifier = Modifier.size(170.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringColor = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val alpha = (1.45f - ringScale).coerceIn(0f, 0.45f)
                    drawCircle(
                        color = ringColor.copy(alpha = alpha),
                        radius = (size.minDimension / 2f) * (ringScale / 1.45f)
                    )
                    drawCircle(
                        color = ringColor.copy(alpha = alpha * 0.55f),
                        radius = (size.minDimension / 2f) * ((ringScale * 0.82f) / 1.45f)
                    )
                }
                ContactAvatar(
                    name = session.name,
                    colorIndex = session.avatarColorIndex,
                    size = 116.dp,
                    spamCategory = session.spamCategory,
                    useStudioAvatar = session.useStudioAvatar
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = session.name,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = onCallFg,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = session.phone,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 14.sp,
                color = onCallSubtle
            )
            if (session.spamCategory != SpamCategory.NONE) {
                Spacer(Modifier.height(8.dp))
                SpamBadge(category = session.spamCategory, strings = strings)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (session.isHold) strings.onHold else formatDuration(session.durationSec),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (session.note.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(glassCircle)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.StickyNote2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = session.note,
                        color = onCallFg,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // In-call DTMF pad OR 6 large control buttons
            AnimatedVisibility(visible = showKeypad) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(glassCircle)
                        .border(1.dp, onCallFg.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = session.dtmfDigits.ifEmpty { "DTMF" },
                        fontFamily = JetBrainsMonoFamily,
                        color = onCallFg,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("*", "0", "#")
                    ).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { d ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(onCallFg.copy(alpha = 0.1f))
                                        .clickable { onAppendDtmf(d) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = d,
                                        color = onCallFg,
                                        fontFamily = RubikFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            AnimatedVisibility(visible = !showKeypad) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallControlButton(
                            icon = if (session.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            label = strings.mute,
                            active = session.isMuted,
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_mute",
                            onClick = onToggleMute
                        )
                        CallControlButton(
                            icon = Icons.Rounded.Dialpad,
                            label = strings.keypad,
                            active = showKeypad,
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_keypad",
                            onClick = { showKeypad = !showKeypad }
                        )
                        CallControlButton(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = strings.speaker,
                            active = session.isSpeaker,
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_speaker",
                            onClick = onToggleSpeaker
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallControlButton(
                            icon = if (session.isHold) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            label = strings.hold,
                            active = session.isHold,
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_hold",
                            onClick = onToggleHold
                        )
                        CallControlButton(
                            icon = Icons.Rounded.FiberManualRecord,
                            label = strings.record,
                            active = session.isRecording,
                            activeColor = DangerRed,
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_record",
                            onClick = onToggleRecord
                        )
                        CallControlButton(
                            icon = Icons.Rounded.StickyNote2,
                            label = strings.note,
                            active = session.note.isNotBlank(),
                            fgColor = onCallFg,
                            bgColor = glassCircle,
                            tag = "incall_note",
                            onClick = { showNoteDialog = true }
                        )
                    }
                }
            }

            if (showKeypad) {
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { showKeypad = false }) {
                    Text(strings.cancel, color = onCallFg)
                }
            }

            Spacer(Modifier.height(28.dp))

            // Hang-up red button
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(DangerRed)
                    .clickable { onEndCall() }
                    .testTag("incall_end_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CallEnd,
                    contentDescription = strings.endCall,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(text = strings.endCall, color = onCallSubtle, fontSize = 12.sp)
        }

        PocketGuardOverlay(
            visible = isProximityCovered && !pocketUnlockOverride,
            onUnlockOverride = { pocketUnlockOverride = true }
        )
    }

    if (showNoteDialog) {
        var noteText by remember { mutableStateOf(session.note) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(strings.addNoteTitle, fontFamily = RubikFamily) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text(strings.noteHint) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("incall_note_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(noteText)
                        showNoteDialog = false
                    },
                    modifier = Modifier.testTag("incall_note_save")
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    fgColor: Color,
    bgColor: Color,
    tag: String,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else bgColor)
                .border(1.dp, if (active) activeColor else fgColor.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else fgColor,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (active) activeColor else fgColor.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
