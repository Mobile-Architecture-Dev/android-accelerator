package com.androidaccelerator.p01.ch01.s6_lazy

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.runBlocking

/** ❌ Waits for another thread while holding the lazy lock. This one can deadlock. */
class SettingsStore(private val mainDispatcher: CoroutineDispatcher) {
    val theme: String by lazy {
        runBlocking(mainDispatcher) { readThemeOnMain() }   // 👈 waits while holding the lock
    }

    private fun readThemeOnMain(): String = "dark"
}
