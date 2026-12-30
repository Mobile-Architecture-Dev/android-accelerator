package com.androidaccelerator.p13.ch03

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.textAsString
import androidx.test.uiautomator.uiAutomator
import androidx.test.uiautomator.watcher.PermissionDialog
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

/** Leaves the app: a dialog of the system, and the notification shade. Only a real Android has them. */
@RunWith(AndroidJUnit4::class)
class ReminderFlowTest {
    @Test fun fromTheButtonToTheShade() = uiAutomator {
        startActivity(TeaActivity::class.java)
        watchFor(PermissionDialog) { clickAllow() }
        onElement { textAsString() == "Remind me" }.click()
        onElement { textAsString() == "Reminder is set" } // 👈 while it's searching, the watcher does its work

        device.openNotification()
        onElement { textAsString() == "Don't forget your tea" } // waits up to 10 seconds, otherwise it fails
    }

    /** Also after a red test. An open shade would make all the tests after this one red. */
    @After fun closeTheShade() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("cmd statusbar collapse").close()
    }
}
