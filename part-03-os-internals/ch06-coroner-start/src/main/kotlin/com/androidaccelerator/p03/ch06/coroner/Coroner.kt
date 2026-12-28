package com.androidaccelerator.p03.ch06.coroner

/** Remembers up to which death everything has been reported. In the app, that's a SharedPreferences file. */
interface Notebook { var lastSeen: Long }

class Coroner(private val notebook: Notebook) {
    /** Android returns the same old deaths at each start. Report each one only once, the oldest first. */
    fun newDeaths(all: List<Death>): List<Death> = TODO("Step 2")
}
