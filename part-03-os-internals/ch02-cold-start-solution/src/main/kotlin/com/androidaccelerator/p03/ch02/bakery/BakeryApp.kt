package com.androidaccelerator.p03.ch02.bakery

import android.app.Application
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future

class BakeryApp : Application() {
    private val background = Executors.newSingleThreadExecutor()
    lateinit var menu: Future<List<String>>

    override fun onCreate() {
        super.onCreate()
        CrashReporter.start()                                  // has to see the crashes of all the others
        menu = background.submit(Callable { Menu.load() })     // needed soon: start now, but not here
    }

    /** Nobody waits for it, so it comes after the first screen. */
    fun startTheRest() = background.execute { Analytics.start() }

    fun whenMenuIsReady(show: (List<String>) -> Unit) = background.execute {
        val dishes = menu.get()
        mainExecutor.execute { show(dishes) }
    }
}
