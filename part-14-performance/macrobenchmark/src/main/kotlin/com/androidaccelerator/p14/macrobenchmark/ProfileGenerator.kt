package com.androidaccelerator.p14.macrobenchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import android.content.Intent
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

/** ./gradlew :part-14-performance:playground:generateReleaseBaselineProfile */
class ProfileGenerator {
    @get:Rule val rule = BaselineProfileRule()

    /** Also decides which classes come first in the DEX file. So: only the start. */
    @Test fun start() = rule.collect(APP, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        device.waitForIdle()
    }

    @Test fun scrollTheFeed() = rule.collect(APP) {
        startActivityAndWait(Intent().setClassName(APP, "$APP.ch01.FeedActivity"))
        device.wait(Until.hasObject(By.text("Post number 0")), 20_000)
        repeat(3) { device.scrollDown() }
    }
}
