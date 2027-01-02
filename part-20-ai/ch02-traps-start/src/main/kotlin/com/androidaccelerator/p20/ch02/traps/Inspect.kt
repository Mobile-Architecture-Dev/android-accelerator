package com.androidaccelerator.p20.ch02.traps

/** Your traps. Return null if [make] behaves, or one sentence that says what's wrong. */
fun inspect(make: Maker): String? {
    // TODO: This is the test that the assistant has written. It's green for all nine.
    val searches = make(3)
    searches.add("soup")
    if (searches.all() != listOf("soup")) return "A search isn't stored."
    return null
}
