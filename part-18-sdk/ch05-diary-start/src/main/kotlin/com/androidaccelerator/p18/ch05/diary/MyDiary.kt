package com.androidaccelerator.p18.ch05.diary

class MyDiary(private val home: String, private val version: String, private val next: Handler) : Diary {
    private val entries = mutableListOf<Entry>()

    override fun onCrash(crash: Crash) {
        entries += Entry("${crash.type}: ${crash.message}", crash.frames.map { it.className }, version, 1)
    }

    override fun consent(given: Boolean) = Unit

    override fun takeEntries(max: Int): List<Entry> = entries
}
