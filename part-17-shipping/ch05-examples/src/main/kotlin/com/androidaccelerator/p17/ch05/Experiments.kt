package com.androidaccelerator.p17.ch05

import java.security.MessageDigest
import kotlin.math.sqrt

/** 0 to 9,999. The same person always lands in the same bucket, and in another one for each experiment. */
fun bucket(experiment: String, user: String): Int {
    val hash = MessageDigest.getInstance("SHA-256").digest("$experiment:$user".toByteArray())
    val number = hash.take(4).fold(0L) { sum, byte -> sum * 256 + (byte.toInt() and 0xFF) }
    return (number % 10_000).toInt()
}

fun variant(experiment: String, user: String, variants: List<String> = listOf("control", "new")): String =
    variants[bucket(experiment, user) * variants.size / 10_000]

/** The chi-square value for "this should've been half and half". Above 10.83, chance is below 1 in 1,000. */
fun sampleRatio(control: Long, new: Long): Double {
    val expected = (control + new) / 2.0
    return ((control - expected) * (control - expected) + (new - expected) * (new - expected)) / expected
}

const val SRM_ALARM = 10.83

/** How far apart two conversion rates are, measured in "typical chance". Above 1.96, many people say "significant". */
fun z(buyersA: Int, usersA: Int, buyersB: Int, usersB: Int): Double {
    val together = (buyersA + buyersB).toDouble() / (usersA + usersB)
    val noise = sqrt(together * (1 - together) * (1.0 / usersA + 1.0 / usersB))
    return if (noise == 0.0) 0.0 else (buyersB.toDouble() / usersB - buyersA.toDouble() / usersA) / noise
}
