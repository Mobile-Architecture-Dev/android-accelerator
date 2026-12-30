package com.androidaccelerator.p13.ch05

/** From 3 books on, every book is 10 % cheaper. Members always save 5 euros, but nobody gets money back. */
fun total(books: Int, priceInCents: Int, member: Boolean): Int {
    var total = books * priceInCents
    if (books >= 3) total -= total / 10
    if (member) total -= 500
    return maxOf(total, 0)
}
