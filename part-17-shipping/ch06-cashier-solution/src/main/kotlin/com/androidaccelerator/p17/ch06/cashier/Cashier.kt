package com.androidaccelerator.p17.ch06.cashier

/** What Google Play knows about a subscription. */
enum class PlayState { PENDING, ACTIVE, IN_GRACE_PERIOD, ON_HOLD, PAUSED, CANCELED, EXPIRED }

data class PlaySubscription(
    val state: PlayState,
    val expiresAt: Long,
    /** The account id that our app attached to the purchase, or null. */
    val account: String?,
    val acknowledged: Boolean = false,
    /** The purchase that this one replaces, for example after an upgrade. */
    val replaces: String? = null,
)

/** The Google Play Developer API. Each call costs quota. */
interface Play {
    fun get(token: String): PlaySubscription?
    fun acknowledge(token: String)
}

data class Entry(val account: String, val state: PlayState, val expiresAt: Long)

/** Our database. */
interface Books {
    val entries: MutableMap<String, Entry>   // by purchase token
    val messages: MutableSet<String>         // notifications that are done
}

/** Runs on our server, and not in the app. */
interface Cashier {
    /** The app says: this account has bought something. True if they may come in. */
    fun onPurchase(account: String, token: String): Boolean
    /** Google says: something has changed. It doesn't say reliably what. */
    fun onNotification(messageId: String, token: String)
    fun mayEnter(account: String, now: Long): Boolean
}
