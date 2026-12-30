package com.androidaccelerator.p14.microbenchmark

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Rule
import org.junit.Test

class SmallThings {
    @get:Rule val rule = BenchmarkRule()
    private val time = 1_798_000_000_000

    @Test fun newFormatterEveryTime() = rule.measureRepeated {
        SimpleDateFormat("EEEE, d MMMM yyyy HH:mm", Locale.US).format(Date(time))
    }

    @Test fun oneFormatterForAll() {
        val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy HH:mm", Locale.US).withZone(ZoneOffset.UTC)
        rule.measureRepeated { formatter.format(Instant.ofEpochMilli(time)) }
    }

    // How expensive are coroutines? The table from chapter 2.3, this time on Android.
    @Test fun launchOneCoroutine() = runBlocking { rule.measureRepeated { runBlocking { launch { } } } }
    @Test fun launchHundred() = rule.measureRepeated { runBlocking { repeat(100) { launch { } } } }
    @Test fun switchToDefaultAndBack() = runBlocking {
        val state = rule.getState()
        while (state.keepRunning()) withContext(Dispatchers.Default) { }
    }
    @Test fun flowOfHundred() = runBlocking {
        val numbers = flow { repeat(100) { emit(it) } }.map { it + 1 }
        val state = rule.getState()
        while (state.keepRunning()) numbers.collect { }
    }
}
