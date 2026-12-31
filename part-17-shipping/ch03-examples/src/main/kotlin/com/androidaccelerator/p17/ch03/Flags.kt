package com.androidaccelerator.p17.ch03

import java.time.LocalDate

/** A flag with a type, a default, an owner, and a date on which it has to be gone. */
class Flag<T : Any>(
    val key: String,
    val default: T,
    val owner: String,
    val removeBy: LocalDate?,   // null: lives as long as the app. Kill switches and settings.
    private val parse: (String) -> T?,
) {
    fun read(raw: String?): T = raw?.let(parse) ?: default
}

object ShopFlags {
    val newCheckout = Flag("new_checkout", false, "team-pay", LocalDate.of(2027, 3, 1), String::toBooleanStrictOrNull)
    val pageSize = Flag("page_size", 20, "team-search", null) { it.toIntOrNull()?.takeIf { size -> size in 5..100 } }
    val mapsEnabled = Flag("maps_enabled", true, "team-delivery", null, String::toBooleanStrictOrNull)

    val all = listOf(newCheckout, pageSize, mapsEnabled)
}

/** The values of one session. They can't change while somebody is using the app. */
class Snapshot(private val raw: Map<String, String>) {
    operator fun <T : Any> get(flag: Flag<T>): T = flag.read(raw[flag.key])
}

/** Flags that should've been deleted by now. A test in CI calls this. */
fun rotten(flags: List<Flag<*>>, today: LocalDate) = flags.filter { it.removeBy?.isBefore(today) == true }
