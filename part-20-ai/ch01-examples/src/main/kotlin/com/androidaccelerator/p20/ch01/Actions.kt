package com.androidaccelerator.p20.ch01

/** What the model would like to do. It's a wish, and not an order. */
data class Wish(val action: String, val argument: String)

enum class Decision { DO, ASK_THE_USER, REFUSE }

/**
 * [readForeignText] is true as soon as anything in the prompt was written by somebody else:
 * a sign, a web page, an email, a review.
 */
fun decide(wish: Wish, readForeignText: Boolean): Decision = when (wish.action) {
    "search_diary", "show_map" -> Decision.DO
    "add_note" -> if (readForeignText) Decision.ASK_THE_USER else Decision.DO
    "share_trip" -> Decision.ASK_THE_USER
    else -> Decision.REFUSE
}
