package com.androidaccelerator.p06.ch10.bridge

import android.content.Context
import android.widget.TextView

/** The old dial. Written in 2014, tested by ten million thumbs. Don't change it. */
class VolumeDial(context: Context) : TextView(context) {
    fun interface Listener { fun onVolume(volume: Int) }

    private var listener: Listener? = null
    var volume = 0
        private set

    init {
        created++
        setOnClickListener { setVolume((volume + 10) % 110) }
        setVolume(0)
    }

    fun setListener(l: Listener?) { listener = l }

    /** Calls the listener each time, also if the code has set the volume, not the user. */
    fun setVolume(v: Int) {
        volume = v
        text = "Volume $v"
        listener?.onVolume(v)
    }

    companion object { var created = 0 }
}
