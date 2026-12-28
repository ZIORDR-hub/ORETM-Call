package com.example.messaging

import android.app.Notification
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

enum class MessageSourceApp(
    val label: String,
    val badge: String,
    val colorHex: Long
) {
    GOOGLE_MESSAGES("Google Сообщения", "SMS", 0xFF38BDF8),
    SMS("SMS", "SMS", 0xFF5B8DEF),
    TELEGRAM("Telegram", "TG", 0xFF2AABEE),
    WHATSAPP("WhatsApp", "WA", 0xFF25D366),
    OTHER("Сообщение", "MSG", 0xFF818CF8);

    companion object {
        fun fromPackage(pkg: String): MessageSourceApp = when {
            pkg == "com.google.android.apps.messaging" -> GOOGLE_MESSAGES
            pkg.contains("telegram", ignoreCase = true) -> TELEGRAM
            pkg.contains("whatsapp", ignoreCase = true) -> WHATSAPP
            pkg == "com.android.mms" ||
                pkg == "com.samsung.android.messaging" ||
                pkg.contains("messaging", ignoreCase = true) -> SMS
            else -> OTHER
        }
    }
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isOutgoing: Boolean = false
)

data class MessageThread(
    val id: String,
    val senderName: String,
    val senderPhoneOrHandle: String,
    val sourceApp: MessageSourceApp,
    val packageName: String,
    val lastPreview: String,
    val lastTimestamp: Long,
    val unreadCount: Int = 0,
    val messages: List<ChatMessage> = emptyList(),
    val canDirectReply: Boolean = false
)

sealed interface ReplyResult {
    data object SentDirect : ReplyResult
    data object OpenedSmsFallback : ReplyResult
    data class Failed(val reason: String) : ReplyResult
}

object OretmMessageHub {
    private val trackedPackages = setOf(
        "com.google.android.apps.messaging",
        "com.android.mms",
        "com.samsung.android.messaging",
        "org.telegram.messenger",
        "org.telegram.plus",
        "com.whatsapp",
        "com.whatsapp.w4b"
    )

    private val replyActions = ConcurrentHashMap<String, Notification.Action>()

    private val _threads = MutableStateFlow<List<MessageThread>>(emptyList())
    val threads: StateFlow<List<MessageThread>> = _threads.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    fun hasNotificationAccess(context: Context): Boolean {
        return runCatching {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            val expected = ComponentName(context, OretmNotificationListenerService::class.java).flattenToString()
            flat.split(":").any { it.equals(expected, ignoreCase = true) }
        }.getOrDefault(false)
    }

    fun createNotificationSettingsIntent(): Intent =
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun shouldTrack(sbn: StatusBarNotification): Boolean {
        val pkg = sbn.packageName ?: return false
        if (pkg in trackedPackages) return true
        return sbn.notification?.category == Notification.CATEGORY_MESSAGE
    }

    fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!shouldTrack(sbn)) return
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return
        val pkg = sbn.packageName ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                ?.takeIf { it.isNotBlank() }
            ?: return

        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?.takeIf { it.isNotBlank() }
            ?: return

        val sourceApp = MessageSourceApp.fromPackage(pkg)
        val threadId = "${sourceApp.name}_${title.trim().lowercase()}"
        val timestamp = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()

        val directReplyAction = notification.actions?.firstOrNull { action ->
            action.remoteInputs?.isNotEmpty() == true && action.actionIntent != null
        }
        if (directReplyAction != null) {
            replyActions[threadId] = directReplyAction
        }

        val possiblePhone = extractPhoneCandidate(title, extras)

        _threads.update { current ->
            val existing = current.firstOrNull { it.id == threadId }
            val newMessage = ChatMessage(text = text, timestamp = timestamp, isOutgoing = false)
            val updatedThread = if (existing != null) {
                val duplicate = existing.messages.lastOrNull()?.let {
                    it.text == text && !it.isOutgoing && kotlin.math.abs(timestamp - it.timestamp) < 5_000L
                } == true
                val nextMessages = if (duplicate) existing.messages else (existing.messages + newMessage).takeLast(60)
                existing.copy(
                    senderName = title,
                    senderPhoneOrHandle = possiblePhone.ifBlank { existing.senderPhoneOrHandle },
                    lastPreview = text,
                    lastTimestamp = timestamp,
                    unreadCount = if (duplicate) existing.unreadCount else existing.unreadCount + 1,
                    messages = nextMessages,
                    canDirectReply = replyActions.containsKey(threadId)
                )
            } else {
                MessageThread(
                    id = threadId,
                    senderName = title,
                    senderPhoneOrHandle = possiblePhone,
                    sourceApp = sourceApp,
                    packageName = pkg,
                    lastPreview = text,
                    lastTimestamp = timestamp,
                    unreadCount = 1,
                    messages = listOf(newMessage),
                    canDirectReply = directReplyAction != null
                )
            }
            (listOf(updatedThread) + current.filterNot { it.id == threadId })
                .sortedByDescending { it.lastTimestamp }
        }
    }

    fun markThreadRead(threadId: String) {
        _threads.update { list ->
            list.map { if (it.id == threadId) it.copy(unreadCount = 0) else it }
        }
    }

    fun deleteThread(threadId: String) {
        replyActions.remove(threadId)
        _threads.update { list -> list.filterNot { it.id == threadId } }
    }

    fun sendReply(context: Context, threadId: String, rawText: String): ReplyResult {
        val text = rawText.trim()
        if (text.isEmpty()) return ReplyResult.Failed("Пустое сообщение")
        val thread = _threads.value.firstOrNull { it.id == threadId }
            ?: return ReplyResult.Failed("Диалог не найден")

        // 1) Try native RemoteInput direct reply captured from the notification
        val action = replyActions[threadId]
        val remoteInput = action?.remoteInputs?.firstOrNull()
        val pendingIntent = action?.actionIntent
        if (action != null && remoteInput != null && pendingIntent != null) {
            val sent = runCatching {
                val fillIn = Intent()
                val bundle = Bundle().apply {
                    putCharSequence(remoteInput.resultKey, text)
                }
                RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillIn, bundle)
                pendingIntent.send(context, 0, fillIn)
            }.isSuccess

            if (sent) {
                appendOutgoingMessage(threadId, text)
                return ReplyResult.SentDirect
            }
        }

        // 2) Safe Play-Policy fallback: open native SMS composer via ACTION_SENDTO smsto:
        val recipient = thread.senderPhoneOrHandle.ifBlank { thread.senderName }
        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(recipient)}")).apply {
            putExtra("sms_body", text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(smsIntent)
            appendOutgoingMessage(threadId, text)
            ReplyResult.OpenedSmsFallback
        }.getOrElse {
            ReplyResult.Failed("Не удалось открыть SMS")
        }
    }

    private fun appendOutgoingMessage(threadId: String, text: String) {
        val now = System.currentTimeMillis()
        _threads.update { list ->
            list.map { thread ->
                if (thread.id == threadId) {
                    thread.copy(
                        lastPreview = "Вы: $text",
                        lastTimestamp = now,
                        unreadCount = 0,
                        messages = (thread.messages + ChatMessage(text = text, timestamp = now, isOutgoing = true)).takeLast(60)
                    )
                } else thread
            }.sortedByDescending { it.lastTimestamp }
        }
    }

    private fun extractPhoneCandidate(title: String, extras: Bundle): String {
        val sub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val digitsTitle = title.filter { it.isDigit() || it == '+' }
        if (digitsTitle.count { it.isDigit() } >= 6) return title.trim()
        val digitsSub = sub.filter { it.isDigit() || it == '+' }
        if (digitsSub.count { it.isDigit() } >= 6) return sub.trim()
        return ""
    }
}

class OretmNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        OretmMessageHub.setConnected(true)
        // Hydrate currently active messaging notifications right after connecting
        runCatching {
            activeNotifications?.forEach { sbn ->
                OretmMessageHub.onNotificationPosted(sbn)
            }
        }
    }

    override fun onListenerDisconnected() {
        OretmMessageHub.setConnected(false)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            OretmMessageHub.onNotificationPosted(sbn)
        }
    }
}
