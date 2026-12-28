package com.androidaccelerator.p03.ch06.coroner

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.app.ApplicationExitInfo
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import java.util.concurrent.Executors

class CoronerApp : Application(), Application.ActivityLifecycleCallbacks {
    private val watcher = ReturnWatcher()
    val arrivals = mutableListOf<Arrival>()

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Executors.newSingleThreadExecutor().execute { reportDeaths() }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        val arrival = watcher.onActivityCreated(hasSavedState = savedInstanceState != null)
        arrivals += arrival
        Log.i("Coroner", "${activity.javaClass.simpleName}: $arrival")
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun reportDeaths() {
        val prefs = getSharedPreferences("coroner", MODE_PRIVATE)
        val notebook = object : Notebook {
            override var lastSeen: Long
                get() = prefs.getLong("lastSeen", 0)
                set(value) = prefs.edit().putLong("lastSeen", value).apply()
        }
        val all = getSystemService(ActivityManager::class.java).getHistoricalProcessExitReasons(null, 0, 0).map { it.toDeath() }
        Coroner(notebook).newDeaths(all).forEach { Log.i("Coroner", "${it.verdict()}, user was looking: ${it.userWasLooking}, $it") }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun ApplicationExitInfo.toDeath() = Death(timestamp, reason, status, importance, description.orEmpty())

    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
