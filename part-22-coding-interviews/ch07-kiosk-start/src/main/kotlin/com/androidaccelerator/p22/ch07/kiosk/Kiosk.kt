package com.androidaccelerator.p22.ch07.kiosk

/**
 * Four parts. Do them one after the other, and don't read ahead. (Yes, you've already seen the next one. Everybody does.)
 *
 * Part 1: 100 cents for each started half hour. [bill] returns what each user has to pay for everything they've RETURNED.
 * Part 2: never more than 600 within 24 hours after taking it. The next 24 hours start from zero again.
 * Part 3: members pay nothing for the first half hour of each rental. The cap stays the same.
 * Part 4: whoever keeps a power bank for more than 7 days, has bought it: 3000 in total, and that's it.
 *         That also counts for the ones that are still out at the time [now].
 */
class Kiosk(private val members: Set<String> = emptySet()) {
    fun bill(events: List<Event>, now: Int): Map<String, Int> = TODO()
}
