package com.androidaccelerator.p21.ch14

import java.security.MessageDigest

data class User(val id: String, val country: String, val appVersion: Int)

/** Conditions are checked from top to bottom. The first one that fits decides. */
data class Rule(val variant: String, val percent: Int = 100, val countries: Set<String> = emptySet(), val minVersion: Int = 0)
data class Flag(val name: String, val rules: List<Rule>, val off: String = "off")

/** Name and user together, so that the same people aren't the test subjects every time. */
fun bucket(flag: String, userId: String): Int {
    val hash = MessageDigest.getInstance("SHA-256").digest("$flag:$userId".encodeToByteArray())
    val number = hash.take(4).fold(0L) { sum, byte -> (sum shl 8) or (byte.toLong() and 0xff) }
    return (number % 100).toInt()
}

fun evaluate(flag: Flag, user: User): String {
    val fits = flag.rules.firstOrNull { rule ->
        (rule.countries.isEmpty() || user.country in rule.countries) && user.appVersion >= rule.minVersion
    } ?: return flag.off
    return if (bucket(flag.name, user.id) < fits.percent) fits.variant else flag.off
}
