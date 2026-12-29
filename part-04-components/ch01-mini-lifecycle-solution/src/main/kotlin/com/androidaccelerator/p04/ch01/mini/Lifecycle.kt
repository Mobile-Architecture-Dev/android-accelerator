package com.androidaccelerator.p04.ch01.mini

import com.androidaccelerator.p04.ch01.mini.State.*

/** The places. Their order matters: a later one is "higher". */
enum class State { DESTROYED, INITIALIZED, CREATED, STARTED, RESUMED }

/** The steps between the places. */
enum class Event(val from: State, val to: State) {
    ON_CREATE(INITIALIZED, CREATED), ON_START(CREATED, STARTED), ON_RESUME(STARTED, RESUMED),
    ON_PAUSE(RESUMED, STARTED), ON_STOP(STARTED, CREATED), ON_DESTROY(CREATED, DESTROYED);

    companion object {
        /** The one step that leads up from [state], or null at the top. */
        fun upFrom(state: State): Event? = entries.firstOrNull { it.from == state && it.to > state }
        /** The one step that leads down from [state], or null at the bottom. */
        fun downFrom(state: State): Event? = entries.firstOrNull { it.from == state && it.to < state }
    }
}

fun interface Observer { fun onEvent(event: Event) }
