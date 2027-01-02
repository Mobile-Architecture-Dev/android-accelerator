package com.androidaccelerator.p19.ch03

/** Scores from 1 (bad for us) to 5 (good for us). */
data class Option(val name: String, val scores: Map<String, Int>)

data class Ranking(val winner: String, val total: Double, val lead: Double)

fun rank(options: List<Option>, weights: Map<String, Int>): Ranking {
    val sum = weights.values.sum().toDouble()
    val sorted = options
        .associate { o -> o.name to weights.entries.sumOf { (k, w) -> o.scores.getValue(k) * w } / sum }
        .entries.sortedByDescending { it.value }
    return Ranking(sorted[0].key, sorted[0].value, sorted[0].value - sorted[1].value)
}

/** Which single weight, one step up or down, would change the winner? */
fun shakyWeights(options: List<Option>, weights: Map<String, Int>): List<String> {
    val winner = rank(options, weights).winner
    return weights.flatMap { (name, weight) ->
        listOf(weight - 1, weight + 1).filter { it >= 0 }
            .filter { rank(options, weights + (name to it)).winner != winner }
            .map { "$name $weight -> $it" }
    }
}
