package com.androidaccelerator.p17.ch06.cashier

class MyCashier(private val play: Play, private val books: Books) : Cashier {
    override fun onPurchase(account: String, token: String): Boolean = sync(token, account)?.let { it.account == account && it.isOpen() } ?: false

    override fun onNotification(messageId: String, token: String) {
        if (messageId in books.messages) return
        sync(token, account = null)
        books.messages += messageId // Only now. If something goes wrong before, Google sends it again.
    }

    override fun mayEnter(account: String, now: Long): Boolean =
        books.entries.values.any { it.account == account && it.isOpen() && now < it.expiresAt }

    /** The one way in: ask Google, write it down, then acknowledge. */
    private fun sync(token: String, account: String?): Entry? {
        val truth = play.get(token) ?: return null
        val owner = books.entries[token]?.account ?: truth.account ?: account ?: return null
        val entry = Entry(owner, truth.state, truth.expiresAt)
        books.entries[token] = entry
        if (entry.isOpen()) truth.replaces?.let { books.entries.remove(it) } // Not while the new one is pending.
        if (entry.isOpen() && !truth.acknowledged) play.acknowledge(token)
        return entry
    }

    private fun Entry.isOpen() = when (state) {
        PlayState.ACTIVE, PlayState.IN_GRACE_PERIOD, PlayState.CANCELED -> true // Canceled: paid until the end.
        PlayState.PENDING, PlayState.ON_HOLD, PlayState.PAUSED, PlayState.EXPIRED -> false
    }
}
