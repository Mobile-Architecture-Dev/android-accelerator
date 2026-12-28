package com.androidaccelerator.p02.ch06.s4_actor

import com.androidaccelerator.p02.ch06.s4_actor.Command.Add
import com.androidaccelerator.p02.ch06.s4_actor.Command.Take
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

private sealed interface Command {
    class Add(val item: String, val count: Int) : Command
    class Take(val item: String, val reply: CompletableDeferred<Boolean>) : Command
}

/** One coroutine owns the map. Everybody else sends letters. */
class Inventory(scope: CoroutineScope) {
    private val commands = Channel<Command>(capacity = 64)

    init {
        scope.launch {
            val stock = mutableMapOf<String, Int>()      // no lock: only this coroutine sees it
            for (command in commands) when (command) {
                is Add -> stock.merge(command.item, command.count, Int::plus)
                is Take -> {
                    val left = stock[command.item] ?: 0
                    if (left > 0) stock[command.item] = left - 1
                    command.reply.complete(left > 0)
                }
            }
        }
    }

    suspend fun add(item: String, count: Int) = commands.send(Add(item, count))

    suspend fun take(item: String): Boolean {
        val reply = CompletableDeferred<Boolean>()
        commands.send(Take(item, reply))
        return reply.await()
    }
}
