package com.androidaccelerator.p03.ch02

import android.app.Application
import android.content.Context

class LaunchApp : Application() {
    init { Launch.step("Application constructor") }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        Launch.step("Application.attachBaseContext")
    }

    override fun onCreate() {
        super.onCreate()
        Launch.step("Application.onCreate")
    }
}
