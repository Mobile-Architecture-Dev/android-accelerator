package com.androidaccelerator.p01.ch02.bus

import java.util.concurrent.CopyOnWriteArrayList

fun interface EventHandler<in E> { fun handle(event: E) }

fun interface Subscription { fun cancel() }

interface EventSource<out E> {
    fun subscribe(handler: EventHandler<E>): Subscription
}

interface EventSink<in E> { fun publish(event: E) }

class EventBus<E : Any> : EventSource<E>, EventSink<E> {
    private val handlers = CopyOnWriteArrayList<EventHandler<E>>()

    override fun subscribe(handler: EventHandler<E>): Subscription {
        handlers += handler
        return Subscription { handlers -= handler }
    }

    override fun publish(event: E) = handlers.forEach { it.handle(event) }
}

inline fun <reified T : Any> EventSource<Any>.on(crossinline action: (T) -> Unit): Subscription =
    subscribe { event -> if (event is T) action(event) }
