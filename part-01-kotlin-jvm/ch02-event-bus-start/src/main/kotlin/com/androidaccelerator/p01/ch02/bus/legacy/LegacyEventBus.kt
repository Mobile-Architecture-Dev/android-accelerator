package com.androidaccelerator.p01.ch02.bus.legacy

import com.androidaccelerator.p01.ch02.bus.AppEvent

/** One bus for everything. The handler's type is a promise that nobody checks. */
class LegacyEventBus {
    private val handlers = mutableListOf<(AppEvent) -> Unit>()

    @Suppress("UNCHECKED_CAST")
    fun <T : AppEvent> subscribe(handler: (T) -> Unit) {
        handlers += handler as (AppEvent) -> Unit      // gets every event, whatever T is
    }

    fun publish(event: AppEvent) = handlers.forEach { it(event) }
}
