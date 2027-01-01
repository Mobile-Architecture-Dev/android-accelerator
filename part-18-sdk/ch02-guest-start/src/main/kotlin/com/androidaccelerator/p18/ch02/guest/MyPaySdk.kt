package com.androidaccelerator.p18.ch02.guest

class MyPaySdk(private val host: Host, private val bank: Bank) : PaySdk {
    init { bank.hello() } // So that the first payment is faster.

    override fun start(order: Order, listener: (Result) -> Unit): Session {
        host.log("start ${order.id} with ${order.card}")
        val answer = bank.charge(order.id, order.cents, order.card)
        listener(if (answer.startsWith("approved:")) Result.Paid(answer.removePrefix("approved:")) else Result.Declined)
        return object : Session { override fun cancel() = Unit }
    }
}
