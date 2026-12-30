package com.androidaccelerator.p14.ch06.doctor

/** "Take two of these, and start again in the morning." */
class NightDoctor(private val notebook: Notebook, private val earlyMs: Long = 10_000) : Doctor {
    override fun starting(nowMs: Long) = StartMode.NORMAL // TODO: how did the last starts end?
    override fun healthy() { notebook.text = "" }
    override fun crashed(nowMs: Long) { notebook.text = "crashed" }
}
