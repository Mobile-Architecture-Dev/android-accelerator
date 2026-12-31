package com.androidaccelerator.p17.ch06.cashier

class MyCashier(private val play: Play, private val books: Books) : Cashier {
    override fun onPurchase(account: String, token: String): Boolean {
        play.acknowledge(token)
        books.entries[token] = Entry(account, PlayState.ACTIVE, Long.MAX_VALUE)
        return true
    }

    override fun onNotification(messageId: String, token: String) {
        val found = play.get(token) ?: return
        val entry = books.entries[token] ?: return
        books.entries[token] = entry.copy(state = found.state)
    }

    override fun mayEnter(account: String, now: Long): Boolean =
        books.entries.values.any { it.account == account && it.state == PlayState.ACTIVE }
}
