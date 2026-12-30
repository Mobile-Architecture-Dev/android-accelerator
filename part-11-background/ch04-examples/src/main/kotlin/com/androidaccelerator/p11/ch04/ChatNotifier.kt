package com.androidaccelerator.p11.ch04

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput

data class ChatMessage(val chatId: String, val from: String, val text: String, val atMillis: Long)

class ChatNotifier(private val context: Context) {
    private val me = Person.Builder().setName("You").build()

    /** All messages of one chat live in one notification. The chat id decides which one. */
    @SuppressLint("MissingPermission") // canShow() checks it
    fun show(chatId: String, messages: List<ChatMessage>) {
        if (!canShow(context, Channel.MESSAGES)) return
        NotificationManagerCompat.from(context).notify(chatId, CHAT, build(chatId, messages))
    }

    fun build(chatId: String, messages: List<ChatMessage>): Notification {
        val style = NotificationCompat.MessagingStyle(me)
        messages.takeLast(6).forEach { message ->
            val person = Person.Builder().setName(message.from).setKey(message.from).build()
            style.addMessage(message.text, message.atMillis, person)
        }
        return NotificationCompat.Builder(context, Channel.MESSAGES.id)
            .setSmallIcon(R.drawable.ic_note)
            .setStyle(style)
            .setShortcutId(chatId) // links the notification to a conversation shortcut
            .addAction(replyAction(chatId))
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .build()
    }

    private fun replyAction(chatId: String): NotificationCompat.Action {
        val intent = Intent(context, ReplyReceiver::class.java).putExtra("chat", chatId)
        // MUTABLE, because the system must put the typed text into this intent.
        val pending = PendingIntent.getBroadcast(
            context, chatId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
        return NotificationCompat.Action.Builder(R.drawable.ic_reply, "Reply", pending)
            .addRemoteInput(RemoteInput.Builder(REPLY).setLabel("Your answer").build())
            .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
            .setAllowGeneratedReplies(true)
            .build()
    }

    companion object {
        const val REPLY = "reply"
        const val CHAT = 1
    }
}

class ReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val chatId = intent.getStringExtra("chat") ?: return
        val text = RemoteInput.getResultsFromIntent(intent)?.getCharSequence(ChatNotifier.REPLY) ?: return
        // 1. Hand the text to WorkManager, so that it is sent even if the process dies now.
        // 2. Post the notification again. Without that, the spinner next to the text never stops.
        val mine = ChatMessage(chatId, "You", text.toString(), System.currentTimeMillis())
        ChatNotifier(context).show(chatId, listOf(mine))
    }
}
