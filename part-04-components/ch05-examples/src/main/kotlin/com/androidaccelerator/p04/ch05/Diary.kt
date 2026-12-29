package com.androidaccelerator.p04.ch05

import android.app.Activity
import android.app.Application
import android.util.Log
import java.util.concurrent.CopyOnWriteArrayList

/** Everybody writes here, so that the tests can read what happened and in which order. */
object Diary {
    val lines = CopyOnWriteArrayList<String>()
    fun write(line: String) { lines += line; Log.i("Backstage", line) }
}

class DiaryApp : Application() {
    override fun attachBaseContext(base: android.content.Context) { super.attachBaseContext(base); Diary.write("Application.attachBaseContext") }
    override fun onCreate() { super.onCreate(); Diary.write("Application.onCreate") }
}

class MainActivity : Activity()
