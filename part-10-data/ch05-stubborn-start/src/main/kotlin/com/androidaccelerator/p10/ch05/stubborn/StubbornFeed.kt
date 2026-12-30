package com.androidaccelerator.p10.ch05.stubborn

import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StubbornFeed(private val line: Line, private val random: Random = Random, private var last: Long = 0) {
    // TODO 1: reconnect after an IOException, and after a normal end. But not after a bug
    // TODO 2: wait before that: 1, 2, 4 … 60 seconds at most, with jitter: random.nextLong(limit + 1)
    // TODO 3: go on after [last]. Swallow doubles, notice gaps
    // TODO 4: only be connected while [visible] is true
    fun events(visible: Flow<Boolean>): Flow<Event> = line.connect(after = 0).map { Event.Received(it) }
}
