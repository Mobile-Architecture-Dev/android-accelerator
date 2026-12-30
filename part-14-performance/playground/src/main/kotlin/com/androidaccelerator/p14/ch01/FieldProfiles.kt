package com.androidaccelerator.p14.ch01

import android.content.Context
import android.os.ProfilingManager
import android.os.ProfilingResult
import android.os.ProfilingTrigger
import android.util.Log
import androidx.annotation.RequiresApi
import java.util.concurrent.Executors

/** Asks the system for a trace of the moments when something went wrong. Android 16 and newer. */
@RequiresApi(36)
class FieldProfiles(context: Context, private val upload: (path: String, trigger: Int) -> Unit) {
    private val profiler = context.getSystemService(ProfilingManager::class.java)
    private val background = Executors.newSingleThreadExecutor()

    /** The triggers survive a restart. The listener doesn't, so call this after every start. */
    fun start() {
        profiler.registerForAllProfilingResults(background) { result ->
            if (result.errorCode == ProfilingResult.ERROR_NONE) upload(result.resultFilePath!!, result.triggerType)
            else Log.w("FieldProfiles", "no profile: ${result.errorCode} ${result.errorMessage}")
        }
        profiler.addProfilingTriggers(
            listOf(ProfilingTrigger.TRIGGER_TYPE_ANR, ProfilingTrigger.TRIGGER_TYPE_APP_FULLY_DRAWN).map {
                ProfilingTrigger.Builder(it).setRateLimitingPeriodHours(24).build()
            },
        )
    }

    /** When this phone isn't in the sample any more. Otherwise, it goes on forever. */
    fun stop() = profiler.clearProfilingTriggers()
}
