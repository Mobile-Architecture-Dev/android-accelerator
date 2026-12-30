package com.androidaccelerator.p14.macrobenchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

const val APP = "com.androidaccelerator.p14"

class StartupBenchmark {
    @get:Rule val rule = MacrobenchmarkRule()

    @Test fun slow() = start("SLOW", CompilationMode.None())
    @Test fun later() = start("LATER", CompilationMode.None())
    @Test fun early() = start("EARLY", CompilationMode.None())
    @Test fun earlyWithProfile() = start("EARLY", CompilationMode.Partial(BaselineProfileMode.Require))
    @Test fun earlyFullyCompiled() = start("EARLY", CompilationMode.Full())
    @Test fun warm() = start("EARLY", CompilationMode.Partial(), StartupMode.WARM)
    @Test fun hot() = start("EARLY", CompilationMode.Partial(), StartupMode.HOT)

    private fun start(how: String, compiled: CompilationMode, mode: StartupMode = StartupMode.COLD) = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = compiled,
        startupMode = mode,
        iterations = 10,
        setupBlock = {
            device.executeShellCommand("am broadcast -n $APP/.ch02.StartModeReceiver --es mode $how")
            pressHome()
        },
    ) {
        startActivityAndWait()
        device.wait(Until.hasObject(By.textStartsWith("Cake")), 10_000) // or the recording stops too early
    }
}
