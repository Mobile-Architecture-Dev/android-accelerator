package com.androidaccelerator.p12.ch03.cinema

/** A projector is expensive: it holds a decoder and a lot of memory. */
interface Projector {
    /** Gets everything ready, up to the first picture. Does not play yet. */
    fun load(video: String)
    fun play()
    fun pause()
    /** Gives everything back. After that, it is scrap. */
    fun release()
}
