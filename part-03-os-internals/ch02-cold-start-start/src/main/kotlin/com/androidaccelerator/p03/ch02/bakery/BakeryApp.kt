package com.androidaccelerator.p03.ch02.bakery

import android.app.Application

class BakeryApp : Application() {
    lateinit var menu: List<String>

    override fun onCreate() {
        super.onCreate()
        CrashReporter.start()
        menu = Menu.load()
    }
}
