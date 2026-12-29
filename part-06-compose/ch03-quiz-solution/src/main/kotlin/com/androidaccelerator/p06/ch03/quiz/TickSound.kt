package com.androidaccelerator.p06.ch03.quiz

/** Plays a tick each second, until it's released. */
interface TickSound {
    fun start()
    fun release()
}

object NoSound : TickSound {
    override fun start() = Unit
    override fun release() = Unit
}
