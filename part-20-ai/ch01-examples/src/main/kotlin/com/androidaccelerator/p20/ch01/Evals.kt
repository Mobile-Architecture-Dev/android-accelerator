package com.androidaccelerator.p20.ch01

/** One example with rules that the answer has to keep. Not one exact text. */
class Example(val input: String, val mustContain: List<String>, val mustNotContain: List<String> = emptyList())

data class Report(val passed: Int, val total: Int, val failures: List<String>) {
    val rate: Double get() = passed.toDouble() / total
}

suspend fun evaluate(examples: List<Example>, model: suspend (String) -> String): Report {
    val failures = examples.mapNotNull { example ->
        val answer = model(example.input)
        val missing = example.mustContain.filterNot { it.lowercase() in answer.lowercase() }
        val invented = example.mustNotContain.filter { it.lowercase() in answer.lowercase() }
        if (missing.isEmpty() && invented.isEmpty()) null
        else "${example.input.take(30)}: missing $missing, invented $invented"
    }
    return Report(examples.size - failures.size, examples.size, failures)
}

/** A new prompt or a new model goes out only if it isn't worse than the one in production. */
fun mayShip(new: Report, current: Report, minimum: Double = 0.9): Boolean =
    new.rate >= minimum && new.rate >= current.rate
