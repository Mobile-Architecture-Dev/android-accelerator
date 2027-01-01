package com.androidaccelerator.p18.ch02

import com.androidaccelerator.p18.ch02.Bench.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals

private const val MISSING = "NoSuchMethodError"
private const val RED = "doesn't compile"

/** 18.2.3: each test is one row of the table in the chapter. The second value: new library, old app. The third: compiled again. */
class CompatibilityTest {
    private fun check(expected: Outcome, from: String, to: String, app: String) {
        val found = Bench.update(from, to, app)
        println(found)
        assertEquals(expected, found)
    }

    @Test
    fun `a new function`() = check(
        Outcome("paid 5", "paid 5", "paid 5"),
        from = $$"""class Till { fun pay(cents: Int) = "paid $cents" }""",
        to = $$"""class Till { fun pay(cents: Int) = "paid $cents"; fun refund(cents: Int) = "back $cents" }""",
        app = $$"""fun app() = Till().pay(5)""",
    )

    @Test
    fun `a new parameter with a default`() = check(
        Outcome("paid 5", MISSING, "paid 5 EUR"),
        from = $$"""class Till { fun pay(cents: Int) = "paid $cents" }""",
        to = $$"""class Till { fun pay(cents: Int, currency: String = "EUR") = "paid $cents $currency" }""",
        app = $$"""fun app() = Till().pay(5)""",
    )

    @Test
    fun `the same with JvmOverloads`() = check(
        Outcome("paid 5", "paid 5 EUR", "paid 5 EUR"),
        from = $$"""class Till { fun pay(cents: Int) = "paid $cents" }""",
        to = $$"""class Till { @JvmOverloads fun pay(cents: Int, currency: String = "EUR") = "paid $cents $currency" }""",
        app = $$"""fun app() = Till().pay(5)""",
    )

    @Test
    fun `JvmOverloads doesn't help if there was a default before`() = check(
        Outcome("paid 5 EUR", MISSING, "paid 5 EUR, tip 0"),
        from = $$"""class Till { @JvmOverloads fun pay(cents: Int, currency: String = "EUR") = "paid $cents $currency" }""",
        to = $$"""class Till { @JvmOverloads fun pay(cents: Int, currency: String = "EUR", tip: Int = 0) = "paid $cents $currency, tip $tip" }""",
        app = $$"""fun app() = Till().pay(5)""",
    )

    @Test
    fun `the same with IntroducedAt`() = check(
        Outcome("paid 5 EUR", "paid 5 EUR, tip 0", "paid 5 EUR, tip 0"),
        from = $$"""class Till { fun pay(cents: Int, currency: String = "EUR") = "paid $cents $currency" }""",
        to = $$"""class Till { fun pay(cents: Int, currency: String = "EUR", @IntroducedAt("1.1") tip: Int = 0) = "paid $cents $currency, tip $tip" }""",
        app = $$"""fun app() = Till().pay(5)""",
    )

    @Test
    fun `a new property in a data class`() = check(
        Outcome("Receipt(id=2, cents=5)", MISSING, "Receipt(id=2, cents=5, tip=0)"),
        from = $$"""data class Receipt(val id: Int, val cents: Int); fun receipt() = Receipt(1, 5)""",
        to = $$"""data class Receipt(val id: Int, val cents: Int, val tip: Int = 0); fun receipt() = Receipt(1, 5)""",
        app = $$"""fun app() = receipt().copy(id = 2)""",
    )

    @Test
    fun `two properties of a data class change places`() = check(
        Outcome("receipt 1, 500 cents", "receipt 500, 1 cents", "receipt 500, 1 cents"), // 😱
        from = $$"""data class Receipt(val id: Int, val cents: Int); fun receipt() = Receipt(id = 1, cents = 500)""",
        to = $$"""data class Receipt(val cents: Int, val id: Int); fun receipt() = Receipt(id = 1, cents = 500)""",
        app = $$"""fun app(): String { val (id, cents) = receipt(); return "receipt $id, $cents cents" }""",
    )

    @Test
    fun `a more precise return type`() = check(
        Outcome("2", MISSING, "2"),
        from = $$"""fun cards(): Collection<String> = listOf("a", "b")""",
        to = $$"""fun cards(): List<String> = listOf("a", "b")""",
        app = $$"""fun app() = cards().size""",
    )

    @Test
    fun `a more generous parameter type`() = check(
        Outcome("2", MISSING, "2"),
        from = $$"""fun count(cards: List<String>) = cards.size""",
        to = $$"""fun count(cards: Collection<String>) = cards.size""",
        app = $$"""fun app() = count(listOf("a", "b"))""",
    )

    @Test
    fun `another name for a parameter`() = check(
        Outcome("paid 5", "paid 5", RED),
        from = $$"""fun pay(cents: Int) = "paid $cents" """,
        to = $$"""fun pay(amount: Int) = "paid $amount" """,
        app = $$"""fun app() = pay(cents = 5)""",
    )

    @Test
    fun `a function moves to another file`() = check(
        Outcome("paid 5", "NoClassDefFoundError", "paid 5"),
        from = $$"""fun pay(cents: Int) = "paid $cents" """,
        to = $$"""//// Payments.kt
fun pay(cents: Int) = "paid $cents" """,
        app = $$"""fun app() = pay(5)""",
    )

    @Test
    fun `a new subtype of a sealed class`() = check(
        Outcome("paid", "NoWhenBranchMatchedException", RED),
        from = $$"""sealed interface Result; object Paid : Result; object Failed : Result; fun pay(): Result = Paid""",
        to = $$"""sealed interface Result; object Paid : Result; object Failed : Result; object Pending : Result; fun pay(): Result = Pending""",
        app = $$"""fun app() = when (pay()) { Paid -> "paid"; Failed -> "failed" }""",
    )

    @Test
    fun `a new function in an interface that the app implements`() = check(
        Outcome("logged", "AbstractMethodError", RED),
        from = $$"""interface Log { fun line(text: String): String }; fun start(log: Log) = log.line("hi")""",
        to = $$"""interface Log { fun line(text: String): String; fun error(text: String): String }; fun start(log: Log) = log.error("hi")""",
        app = $$"""class MyLog : Log { override fun line(text: String) = "logged" }; fun app() = start(MyLog())""",
    )

    @Test
    fun `the same with a default body`() = check(
        Outcome("logged", "logged", "logged"),
        from = $$"""interface Log { fun line(text: String): String }; fun start(log: Log) = log.line("hi")""",
        to = $$"""interface Log { fun line(text: String): String; fun error(text: String) = line(text) }; fun start(log: Log) = log.error("hi")""",
        app = $$"""class MyLog : Log { override fun line(text: String) = "logged" }; fun app() = start(MyLog())""",
    )

    @Test
    fun `another value for a constant`() = check(
        Outcome("limit 100", "limit 100", "limit 200"), // 😱 The old number lives in the app.
        from = $$"""const val LIMIT = 100""",
        to = $$"""const val LIMIT = 200""",
        app = $$"""fun app() = "limit $LIMIT" """,
    )

    @Test
    fun `a value that may be missing from now on`() = check(
        Outcome("4", "NullPointerException", RED),
        from = $$"""fun name(): String = "Mina" """,
        to = $$"""fun name(): String? = null""",
        app = $$"""fun app() = name().length""",
    )

    @Test
    fun `a function becomes a suspend function`() = check(
        Outcome("paid", MISSING, RED),
        from = $$"""fun pay() = "paid" """,
        to = $$"""suspend fun pay() = "paid" """,
        app = $$"""fun app() = pay()""",
    )
}
