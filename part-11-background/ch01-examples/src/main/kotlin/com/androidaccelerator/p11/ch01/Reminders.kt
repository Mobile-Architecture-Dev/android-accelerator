package com.androidaccelerator.p11.ch01

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

data class Reminder(val id: Int, val atMillis: Long, val text: String)

/** The truth lives here, on disk. An alarm is only a copy that the system can throw away. */
interface ReminderStore {
    fun all(): List<Reminder>
}

class ReminderScheduler(private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun canBeExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    /** Exact when we are allowed to, about right when we are not. Never a crash. */
    fun schedule(reminder: Reminder) {
        val intent = pendingIntent(reminder)
        if (canBeExact()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.atMillis, intent)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.atMillis, intent)
        }
    }

    /** Safe to call as often as you like: the same id replaces the old alarm. */
    fun scheduleAll(store: ReminderStore, now: Long = System.currentTimeMillis()) {
        store.all().filter { it.atMillis > now }.forEach(::schedule)
    }

    private fun pendingIntent(reminder: Reminder) = PendingIntent.getBroadcast(
        context,
        reminder.id,
        Intent(context, ReminderReceiver::class.java).putExtra("text", reminder.text),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i("Reminder", intent.getStringExtra("text").orEmpty())
    }
}

/** The phone restarted, the app was updated, or the user changed the permission. */
class SetRemindersAgainReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val store = (context.applicationContext as? HasReminders)?.reminders ?: return
        ReminderScheduler(context).scheduleAll(store)
    }
}

interface HasReminders {
    val reminders: ReminderStore
}
