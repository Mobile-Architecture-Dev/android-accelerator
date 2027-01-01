package com.androidaccelerator.p18.ch02.guest

class MyPaySdk(private val host: Host, private val bank: Bank) : PaySdk {
    private class Running(val listeners: MutableList<Listener>)
    private class Listener(val call: (Result) -> Unit) : Session {
        var open = true // Only touched on the main thread.
        override fun cancel() { open = false }
    }

    private val running = mutableMapOf<String, Running>() // Also only on the main thread, so it needs no lock.

    override fun start(order: Order, listener: (Result) -> Unit): Session {
        val mine = Listener(listener)
        running[order.id]?.let { it.listeners += mine; return mine }
        running[order.id] = Running(mutableListOf(mine))
        host.log("start ${order.id}")
        host.worker.execute {
            val result = ask(order)
            host.main.execute {
                running.remove(order.id)?.listeners.orEmpty().filter { it.open }.forEach { it.open = false; it.call(result) }
            }
        }
        return mine
    }

    private fun ask(order: Order): Result = try {
        val answer = bank.charge(order.id, order.cents, order.card)
        when {
            answer.startsWith("approved:") -> Result.Paid(answer.removePrefix("approved:"))
            answer == "declined" -> Result.Declined
            else -> Result.Unknown
        }
    } catch (e: Exception) {
        host.log("no answer for ${order.id}: ${e.javaClass.simpleName}") // Not the message. Who knows what's in there?
        Result.Unknown
    }
}
