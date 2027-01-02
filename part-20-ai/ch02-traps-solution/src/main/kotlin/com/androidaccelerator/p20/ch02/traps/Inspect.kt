package com.androidaccelerator.p20.ch02.traps

/** Your traps. Return null if [make] behaves, or one sentence that says what's wrong. */
fun inspect(make: Maker): String? {
    fun after(vararg queries: String, limit: Int = 3) = make(limit).apply { queries.forEach(::add) }.all()

    val traps = listOf(
        "The latest search comes first." to (after("soup", "fish") == listOf("fish", "soup")),
        "A repeated search moves to the top, once." to (after("soup", "fish", "soup") == listOf("soup", "fish")),
        "Upper and lower case are the same search." to (after("Soup", "fish", "soup") == listOf("soup", "fish")),
        "Spaces don't count." to (after(" soup ", "  ", "soup") == listOf("soup")),
        "The oldest one goes when it's full." to (after("a", "b", "c", "d") == listOf("d", "c", "b")),
        "Repeating in a full list loses nothing." to (after("a", "b", "c", "b") == listOf("b", "c", "a")),
        "A list that I was given doesn't change later." to run {
            val searches = make(3).apply { add("soup") }
            val seen = searches.all()
            searches.add("fish")
            seen == listOf("soup")
        },
    )
    return traps.firstOrNull { (_, holds) -> !holds }?.first
}
