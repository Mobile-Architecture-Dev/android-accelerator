package com.androidaccelerator.p02.ch01.s2_suspend.buggy

import java.io.File

class SettingsStore(private val file: File) {
    /** `suspend` alone changes nothing: this reads the file on the caller's thread. */
    suspend fun load(): String = file.readText()
}
