package com.androidaccelerator.p09.ch05

/** One interface, and three patterns that all look alike: something with the same shape around something else. */
interface Quotes { fun of(symbol: String): Int }

class RemoteQuotes : Quotes {
    var calls = 0
        private set
    override fun of(symbol: String): Int { calls++; return symbol.length * 100 }
}

/** Decorator: adds something. `by` writes all the methods that we don't change. */
class LoggingQuotes(private val inner: Quotes, private val log: (String) -> Unit) : Quotes by inner {
    override fun of(symbol: String) = inner.of(symbol).also { log("$symbol = $it") }
}

/** Proxy: stands in front, and decides whether the real one is needed at all. */
class CachingQuotes(private val real: Quotes) : Quotes {
    private val known = mutableMapOf<String, Int>()
    override fun of(symbol: String) = known.getOrPut(symbol) { real.of(symbol) }
}

/** Facade: one simple door, and behind it three parts that nobody has to know. */
class QuotesFacade(log: (String) -> Unit) {
    private val quotes: Quotes = LoggingQuotes(CachingQuotes(RemoteQuotes()), log)
    fun pricesOf(vararg symbols: String) = symbols.map(quotes::of)
}

/** Strategy: the same question, with an interchangeable answer. In Kotlin, a function is often enough. */
fun interface RetryPolicy { fun waitMillis(attempt: Int): Long? }
val never = RetryPolicy { null }
val doubling = RetryPolicy { attempt -> if (attempt > 3) null else 500L shl (attempt - 1) }
