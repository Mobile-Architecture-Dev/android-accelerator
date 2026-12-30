package com.androidaccelerator.p11.ch04

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class NotificationsTest {
    private val app = RuntimeEnvironment.getApplication()
    private val context: Context = app
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val hello = ChatMessage("mia", "Mia", "Hello!", 1_000)

    @Before fun setUp() {
        createChannels(context)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @Test fun `without the permission nothing is shown, and nothing crashes`() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ChatNotifier(context).show("mia", listOf(hello))

        assertEquals(0, manager.activeNotifications.size)
    }

    @Test fun `a second message updates the chat, it does not add a notification`() {
        ChatNotifier(context).show("mia", listOf(hello))
        ChatNotifier(context).show("mia", listOf(hello, hello.copy(text = "Are you there?")))
        ChatNotifier(context).show("tom", listOf(hello.copy(chatId = "tom", from = "Tom")))

        assertEquals(2, manager.activeNotifications.size)
        val mia = manager.activeNotifications.single { it.tag == "mia" }.notification
        val style = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(mia)!!
        assertEquals(listOf("Hello!", "Are you there?"), style.messages.map { it.text })
    }

    @Test fun `the reply receiver reads the typed text`() {
        val intent = Intent().putExtra("chat", "mia")
        val input = RemoteInput.Builder(ChatNotifier.REPLY).build()
        RemoteInput.addResultsToIntent(
            arrayOf(input), intent, android.os.Bundle().apply { putCharSequence(ChatNotifier.REPLY, "Yes!") },
        )
        ReplyReceiver().onReceive(context, intent)

        val shown = manager.activeNotifications.single().notification
        val style = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(shown)!!
        assertEquals("Yes!", style.messages.single().text)
    }

    @Test fun `the code cannot make a channel loud again after the user made it quiet`() {
        manager.getNotificationChannel(Channel.IDEAS.id).importance = NotificationManager.IMPORTANCE_NONE
        createChannels(context)

        assertFalse(canShow(context, Channel.IDEAS))
        assertTrue(canShow(context, Channel.MESSAGES))
    }

    @Config(sdk = [37]) // the rules for Live Updates changed after Android 16.0
    @Test fun `the delivery has everything that a Live Update needs`() {
        val notification = deliveryNotification(context, Delivery("Pasta Nonna", 12, 55))

        assertTrue(notification.hasPromotableCharacteristics())
        assertEquals("12 min", NotificationCompat.getShortCriticalText(notification))
        assertTrue(NotificationManagerCompat.from(context).areNotificationsEnabled())
        assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT != 0)
    }

    @Test fun `an unknown push is ignored`() {
        assertEquals(Push.Unknown, parsePush(mapOf("type" to "hologram")))
        assertEquals(Push.Unknown, parsePush(mapOf("type" to "chat")))
        val chat = mapOf("type" to "chat", "chat" to "mia", "from" to "Mia", "text" to "Hello!", "at" to "1000")
        assertEquals(Push.Chat(hello), parsePush(chat))
    }
}
