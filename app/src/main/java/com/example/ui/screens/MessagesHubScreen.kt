package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.messaging.MessageSourceApp
import com.example.messaging.MessageThread
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SourceFilter(val label: String) {
    ALL("Все"),
    SMS("SMS"),
    TELEGRAM("Telegram"),
    WHATSAPP("WhatsApp")
}

@Composable
fun MessagesHubScreen(
    threads: List<MessageThread>,
    hasNotificationAccess: Boolean,
    isListenerConnected: Boolean,
    onRequestNotificationAccess: () -> Unit,
    onOpenThread: (String) -> Unit,
    onSendReply: (threadId: String, text: String) -> Unit,
    onCall: (phone: String, name: String) -> Unit,
    onNewSms: (phone: String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onActiveChatChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    var selectedThreadId by remember { mutableStateOf<String?>(null) }
    var activeFilter by remember { mutableStateOf(SourceFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val selectedThread = remember(threads, selectedThreadId) {
        selectedThreadId?.let { id -> threads.firstOrNull { it.id == id } }
    }

    LaunchedEffect(selectedThread != null) {
        onActiveChatChanged(selectedThread != null)
    }

    BackHandler(enabled = selectedThread != null) {
        selectedThreadId = null
    }

    AnimatedContent(
        targetState = selectedThread,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier.fillMaxSize(),
        label = "messages_hub_content"
    ) { openThread ->
        if (openThread != null) {
            ChatDetailScreen(
                thread = openThread,
                onBack = { selectedThreadId = null },
                onCall = {
                    val target = openThread.senderPhoneOrHandle.ifBlank { openThread.senderName }
                    onCall(target, openThread.senderName)
                },
                onSendReply = { text -> onSendReply(openThread.id, text) },
                onDelete = {
                    onDeleteThread(openThread.id)
                    selectedThreadId = null
                }
            )
        } else {
            val filteredThreads = remember(threads, activeFilter, searchQuery) {
                val q = searchQuery.trim().lowercase()
                threads.filter { t ->
                    val matchesFilter = when (activeFilter) {
                        SourceFilter.ALL -> true
                        SourceFilter.SMS -> t.sourceApp == MessageSourceApp.SMS || t.sourceApp == MessageSourceApp.GOOGLE_MESSAGES
                        SourceFilter.TELEGRAM -> t.sourceApp == MessageSourceApp.TELEGRAM
                        SourceFilter.WHATSAPP -> t.sourceApp == MessageSourceApp.WHATSAPP
                    }
                    val matchesSearch = q.isEmpty() ||
                        t.senderName.lowercase().contains(q) ||
                        t.lastPreview.lowercase().contains(q) ||
                        t.senderPhoneOrHandle.lowercase().contains(q)
                    matchesFilter && matchesSearch
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Сообщения",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (hasNotificationAccess && isListenerConnected) SuccessGreen else extra.skyAccent)
                            )
                            Text(
                                text = when {
                                    hasNotificationAccess && isListenerConnected -> "Живой хаб уведомлений активен"
                                    hasNotificationAccess -> "Ожидание подключения сервиса…"
                                    else -> "SMS • Telegram • WhatsApp"
                                },
                                fontSize = 11.sp,
                                color = extra.subtleText
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CornflowerBlue)
                            .clickable { onNewSms("") }
                            .padding(horizontal = 14.dp)
                            .testTag("messages_new_sms_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Sms, contentDescription = "Новое SMS", tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SMS", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск по чатам и сообщениям…", color = extra.subtleText, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = extra.skyAccent) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = extra.glassCard,
                        unfocusedContainerColor = extra.glassCard,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = extra.glassBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("messages_search_input")
                )

                Spacer(Modifier.height(10.dp))

                // Source app filter chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SourceFilter.entries, key = { it.name }) { filter ->
                        val selected = activeFilter == filter
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) CornflowerBlue else extra.glassCard)
                                .border(1.dp, if (selected) SkyBlue.copy(alpha = 0.7f) else extra.glassBorder, RoundedCornerShape(16.dp))
                                .clickable { activeFilter = filter }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Notification Access Banner (when not yet granted)
                if (!hasNotificationAccess) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(CornflowerBlue.copy(alpha = 0.24f), extra.glassCard)
                                )
                            )
                            .border(1.dp, CornflowerBlue.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CornflowerBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = PureWhite, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Единый хаб сообщений",
                                    fontFamily = RubikFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Собирает уведомления SMS, Telegram и WhatsApp с быстрыми ответами прямо здесь.",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = extra.subtleText
                                )
                            }
                        }

                        Button(
                            onClick = onRequestNotificationAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("grant_notification_access_btn")
                        ) {
                            Icon(Icons.Rounded.MarkChatRead, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Разрешить доступ к уведомлениям",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Threads list or clean empty state
                if (filteredThreads.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp)
                            .padding(bottom = 120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(CornflowerBlue.copy(alpha = 0.14f))
                                    .border(1.dp, extra.skyAccent.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (hasNotificationAccess) Icons.Rounded.CheckCircle else Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (hasNotificationAccess) SuccessGreen else extra.skyAccent,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (hasNotificationAccess) "Входящих уведомлений пока нет" else "Нет подключённых диалогов",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (hasNotificationAccess) {
                                    "Как только придёт SMS, сообщение в Telegram или WhatsApp, оно появится здесь для мгновенного ответа."
                                } else {
                                    "Выдайте доступ к уведомлениям кнопкой выше или отправьте новое SMS."
                                },
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = extra.subtleText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredThreads, key = { it.id }) { thread ->
                            MessageThreadCard(
                                thread = thread,
                                onClick = {
                                    onOpenThread(thread.id)
                                    selectedThreadId = thread.id
                                },
                                onCall = {
                                    val target = thread.senderPhoneOrHandle.ifBlank { thread.senderName }
                                    onCall(target, thread.senderName)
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
private fun MessageThreadCard(
    thread: MessageThread,
    onClick: () -> Unit,
    onCall: () -> Unit
) {
    val extra = LocalOretmColors.current
    val badgeColor = Color(thread.sourceApp.colorHex)
    val timeText = remember(thread.lastTimestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(thread.lastTimestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(extra.glassCard)
            .border(
                1.dp,
                if (thread.unreadCount > 0) badgeColor.copy(alpha = 0.55f) else extra.glassBorder,
                RoundedCornerShape(22.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("message_thread_${thread.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            ContactAvatar(
                name = thread.senderName,
                colorIndex = (thread.senderName.hashCode() and 0x7FFFFFFF) % 6,
                size = 50.dp
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor)
                    .border(1.dp, Color(0xFF1E222B), RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = thread.sourceApp.badge,
                    color = PureWhite,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = thread.senderName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (thread.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = timeText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = if (thread.unreadCount > 0) extra.skyAccent else extra.subtleText
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = thread.lastPreview,
                    fontSize = 12.5.sp,
                    color = if (thread.unreadCount > 0) MaterialTheme.colorScheme.onSurface else extra.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (thread.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(CornflowerBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.unreadCount.coerceAtMost(99).toString(),
                            color = PureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        IconButton(onClick = onCall) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Позвонить",
                tint = SuccessGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ChatDetailScreen(
    thread: MessageThread,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onSendReply: (String) -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalOretmColors.current
    val badgeColor = Color(thread.sourceApp.colorHex)
    var draftText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Chat top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(extra.glassCard)
                .border(1.dp, extra.glassBorder)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад", tint = MaterialTheme.colorScheme.onSurface)
            }
            ContactAvatar(
                name = thread.senderName,
                colorIndex = (thread.senderName.hashCode() and 0x7FFFFFFF) % 6,
                size = 40.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = thread.senderName,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(thread.sourceApp.label, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (thread.canDirectReply) "Прямой ответ" else "Через SMS",
                        fontSize = 10.sp,
                        color = extra.subtleText
                    )
                }
            }
            IconButton(onClick = onCall, modifier = Modifier.testTag("chat_call_btn")) {
                Icon(Icons.Rounded.Call, contentDescription = "Позвонить", tint = SuccessGreen)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить чат", tint = extra.subtleText)
            }
        }

        // Messages history
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                val time = remember(msg.timestamp) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 286.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (msg.isOutgoing) 20.dp else 6.dp,
                                    bottomEnd = if (msg.isOutgoing) 6.dp else 20.dp
                                )
                            )
                            .background(if (msg.isOutgoing) CornflowerBlue else extra.glassCardElevated)
                            .border(
                                1.dp,
                                if (msg.isOutgoing) SkyBlue.copy(alpha = 0.4f) else extra.glassBorder,
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (msg.isOutgoing) 20.dp else 6.dp,
                                    bottomEnd = if (msg.isOutgoing) 6.dp else 20.dp
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = if (msg.isOutgoing) PureWhite else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = time,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp,
                            color = if (msg.isOutgoing) PureWhite.copy(alpha = 0.78f) else extra.subtleText,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }

        // Composer bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(extra.glassCard)
                .border(1.dp, extra.glassBorder)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftText,
                onValueChange = { draftText = it },
                placeholder = {
                    Text(
                        text = if (thread.canDirectReply) "Ответить в ${thread.sourceApp.label}…" else "Написать SMS…",
                        fontSize = 14.sp,
                        color = extra.subtleText
                    )
                },
                shape = RoundedCornerShape(24.dp),
                singleLine = false,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extra.glassCardElevated,
                    unfocusedContainerColor = extra.glassCardElevated,
                    focusedBorderColor = CornflowerBlue,
                    unfocusedBorderColor = extra.glassBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_reply_input")
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (draftText.isNotBlank()) CornflowerBlue else extra.glassCardElevated)
                    .clickable(enabled = draftText.isNotBlank()) {
                        onSendReply(draftText)
                        draftText = ""
                    }
                    .testTag("chat_send_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Отправить",
                    tint = if (draftText.isNotBlank()) PureWhite else extra.subtleText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
