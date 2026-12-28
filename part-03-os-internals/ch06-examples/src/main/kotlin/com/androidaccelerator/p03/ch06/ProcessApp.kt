package com.androidaccelerator.p03.ch06

import android.app.Application
import android.util.Log
import java.io.File

/** 0 is the app on the screen. The higher the number, the sooner the process has to go. */
fun oomScoreAdj(): Int = File("/proc/self/oom_score_adj").readText().trim().toInt()

class ProcessApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.i("Process", "Application.onCreate, pid ${android.os.Process.myPid()}")
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Log.i("Process", "onTrimMemory($level), oom_score_adj ${oomScoreAdj()}")
    }
}
