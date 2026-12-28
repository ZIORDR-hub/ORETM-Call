package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CallLogItem
import com.example.data.CallType
import com.example.data.SpamCategory
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallLogItemCard(
    item: CallLogItem,
    strings: AppStrings,
    onCallNative: () -> Unit,
    onCallDemo: () -> Unit,
    onSms: () -> Unit,
    onBlock: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    var menuOpen by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        when (dismissState.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                onCallNative()
                dismissState.reset()
            }
            SwipeToDismissBoxValue.EndToStart -> {
                onSms()
                dismissState.reset()
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .testTag("call_log_${item.id}"),
        backgroundContent = {
            val dir = dismissState.targetValue
            val bgColor by animateColorAsState(
                targetValue = when (dir) {
                    SwipeToDismissBoxValue.StartToEnd -> SuccessGreen.copy(alpha = 0.25f)
                    SwipeToDismissBoxValue.EndToStart -> InfoBlue.copy(alpha = 0.25f)
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                label = "swipe_bg"
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = when (dir) {
                    SwipeToDismissBoxValue.EndToStart -> Arrangement.End
                    else -> Arrangement.Start
                }
            ) {
                if (dir == SwipeToDismissBoxValue.StartToEnd) {
                    Icon(Icons.Rounded.Call, contentDescription = strings.callNative, tint = SuccessGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.callNative, color = SuccessGreen, fontWeight = FontWeight.Bold)
                } else if (dir == SwipeToDismissBoxValue.EndToStart) {
                    Text(strings.smsAction, color = InfoBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = strings.smsAction, tint = InfoBlue)
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(extra.glassCard)
                .border(1.dp, extra.glassBorder.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .clickable { onCallDemo() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                name = item.name,
                colorIndex = item.avatarColorIndex,
                size = 48.dp,
                spamCategory = item.spamCategory,
                useStudioAvatar = item.useStudioAvatar
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.callType == CallType.MISSED || item.callType == CallType.BLOCKED) {
                            DangerRed
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.spamCategory != SpamCategory.NONE) {
                        Spacer(Modifier.width(6.dp))
                        SpamBadge(category = item.spamCategory, strings = strings)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val (icon, tint) = when (item.callType) {
                        CallType.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived to SuccessGreen
                        CallType.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade to MaterialTheme.colorScheme.primary
                        CallType.MISSED -> Icons.AutoMirrored.Rounded.CallMissed to DangerRed
                        CallType.BLOCKED -> Icons.Rounded.Block to WarningAmber
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = item.phone,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.durationSec > 0) {
                        Text(
                            text = "• ${formatDuration(item.durationSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.subtleText
                        )
                    }
                }
                if (item.note.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StickyNote2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = item.note,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCallTime(item.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.subtleText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onCallNative() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = strings.callNative,
                            tint = SuccessGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = null,
                                tint = extra.subtleText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.callDemo) },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null) },
                                onClick = {
                                    menuOpen = false
                                    onCallDemo()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.smsAction) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Message, null) },
                                onClick = {
                                    menuOpen = false
                                    onSms()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.block) },
                                leadingIcon = { Icon(Icons.Rounded.Block, null) },
                                onClick = {
                                    menuOpen = false
                                    onBlock()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.delete, color = DangerRed) },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = DangerRed) },
                                onClick = {
                                    menuOpen = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpamBadge(category: SpamCategory, strings: AppStrings) {
    val (label, color) = when (category) {
        SpamCategory.SPAM -> strings.spamTag to DangerRed
        SpamCategory.BANK -> strings.bankTag to WarningAmber
        SpamCategory.ADS -> strings.adsTag to InfoBlue
        SpamCategory.HIDDEN -> strings.hiddenTag to DangerRed
        SpamCategory.NONE -> return
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.18f))
            .border(0.75.dp, color.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
