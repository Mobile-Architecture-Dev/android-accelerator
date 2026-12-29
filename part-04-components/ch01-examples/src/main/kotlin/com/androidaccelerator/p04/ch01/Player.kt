package com.androidaccelerator.p04.ch01

/** A stand-in for a video player. It only counts. */
class Player {
    var isPlaying = false; private set
    var released = false; private set
    fun play() { check(!released) { "play() after release()" }; isPlaying = true }
    fun pause() { isPlaying = false }
    fun release() { isPlaying = false; released = true }
}
