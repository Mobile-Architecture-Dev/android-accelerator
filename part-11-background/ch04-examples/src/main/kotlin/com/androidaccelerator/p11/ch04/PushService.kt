package com.androidaccelerator.p11.ch04

import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import android.content.Context
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PushService : FirebaseMessagingService() {

    /** Called at start and whenever the id changes. Always send it on, with the time. */
    override fun onRegistered(installationId: String) {
        val request = OneTimeWorkRequestBuilder<SendAddressWorker>()
            .setInputData(workDataOf("installation" to installationId))
            .build()
        WorkManager.getInstance(this)
            .enqueueUniqueWork("send-address", ExistingWorkPolicy.REPLACE, request)
    }

    /** We have a few seconds. Show what we have. Fetch the rest later. */
    override fun onMessageReceived(message: RemoteMessage) {
        when (val push = parsePush(message.data)) {
            is Push.Chat -> ChatNotifier(this).show(push.message.chatId, listOf(push.message))
            is Push.SyncNow -> WorkManager.getInstance(this).enqueueUniqueWork(
                "sync", ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<SyncWorker>().build(),
            )
            Push.Unknown -> Unit // an old app must survive a new kind of message
        }
    }

    /** Too many messages waited, and FCM threw them away. Ask our own server for everything. */
    override fun onDeletedMessages() {
        WorkManager.getInstance(this).enqueueUniqueWork(
            "sync", ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<SyncWorker>().build(),
        )
    }
}

sealed interface Push {
    data class Chat(val message: ChatMessage) : Push
    data class SyncNow(val what: String) : Push
    data object Unknown : Push
}

/** No Android and no Firebase in here, so a test needs only a map. */
fun parsePush(data: Map<String, String>): Push = when (data["type"]) {
    "chat" -> Push.Chat(
        ChatMessage(
            chatId = data["chat"] ?: return Push.Unknown,
            from = data["from"] ?: return Push.Unknown,
            text = data["text"].orEmpty(),
            atMillis = data["at"]?.toLongOrNull() ?: 0L,
        ),
    )
    "sync" -> Push.SyncNow(data["what"].orEmpty())
    else -> Push.Unknown
}

class SendAddressWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success() // PUT /devices/{installation}
}

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success() // GET /changes?since=cursor
}
