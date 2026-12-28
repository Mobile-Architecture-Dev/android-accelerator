package com.androidaccelerator.p03.ch08

import android.app.Service
import android.content.Intent
import java.io.File

/** Runs in an isolated process, and tries to get into our diary. */
class StrangerService : Service() {
    override fun onBind(intent: Intent) = object : IStranger.Stub() {
        override fun whoAreYou() = badges()
        override fun tryToRead(diary: IDiary) = attempt { diary.read() }
        override fun tryToOpen(path: String) = attempt { File(path).readText() }
    }

    private fun attempt(action: () -> String) = try { action() } catch (e: Exception) { "${e.javaClass.simpleName}: ${e.message}" }
}
