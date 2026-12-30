package com.androidaccelerator.p14.macrobenchmark

import android.content.Intent
import android.os.SystemClock
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.TraceSectionMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMetricApi::class)
class ScrollBenchmark {
    @get:Rule val rule = MacrobenchmarkRule()

    @Test fun janky() = scroll(janky = true)
    @Test fun smooth() = scroll(janky = false)

    private fun scroll(janky: Boolean) = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(FrameTimingMetric(), TraceSectionMetric("sort comments"), TraceSectionMetric("feed row")),
        compilationMode = CompilationMode.Partial(),
        iterations = 5,
        setupBlock = {
            startActivityAndWait(Intent().setClassName(APP, "$APP.ch01.FeedActivity").putExtra("janky", janky))
            device.wait(Until.hasObject(By.text("Post number 0")), 20_000)
        },
    ) {
        repeat(4) { device.scrollDown() }
    }
}

/** Always the same finger: same way, same speed. */
fun UiDevice.scrollDown() {
    swipe(displayWidth / 2, displayHeight * 3 / 4, displayWidth / 2, displayHeight / 4, 20)
    SystemClock.sleep(600) // the feed is still rolling, and we want to measure that, too
}
