package com.androidaccelerator.p11.ch01

import android.app.AlarmManager
import android.content.Context
import android.os.PowerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowPowerManager

@RunWith(RobolectricTestRunner::class)
class RemindersTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val alarms = shadowOf(context.getSystemService(AlarmManager::class.java))
    private val soon = System.currentTimeMillis() + 60_000

    @Test fun `without the permission the reminder is still set, only not exact`() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        ReminderScheduler(context).schedule(Reminder(1, soon, "Water the plants"))

        val alarm = alarms.scheduledAlarms.single()
        assertTrue("the system may move it", alarm.windowLengthMs != 0L)
    }

    @Test fun `with the permission it is exact`() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        ReminderScheduler(context).schedule(Reminder(1, soon, "Water the plants"))

        assertEquals(0L, alarms.scheduledAlarms.single().windowLengthMs)
    }

    @Test fun `setting all again does not double them, and skips the past`() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val store = object : ReminderStore {
            override fun all() = listOf(
                Reminder(1, soon, "Water the plants"),
                Reminder(2, soon + 1, "Call grandma"),
                Reminder(3, 1_000, "Buy milk in 1970"),
            )
        }
        repeat(3) { ReminderScheduler(context).scheduleAll(store) }

        assertEquals(2, alarms.scheduledAlarms.size)
    }

    @Test fun `the wake lock is released even when the work fails`() {
        runCatching { context.keepCpuAwake("sync", 10_000) { error("no network") } }

        assertFalse(ShadowPowerManager.getLatestWakeLock().isHeld)
    }

    @Test fun `reasons read like words`() {
        assertEquals("the time for jobs is used up", reasonName(14))
        assertEquals("rare", bucketName(40))
    }
}
