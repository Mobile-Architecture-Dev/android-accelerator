package com.androidaccelerator.p16.shop

import java.lang.reflect.Modifier

/** The entry point. In an app, that's an activity from the manifest. Here, a keep rule says so. */
object Shop {
    @JvmStatic
    fun run(what: String): String = when (what) {
        "price" -> PriceFormatter(LocalPrices()).format(1999)
        "pay" -> payments("CardPayment").pay(1999)
        "pay-constant" -> (Class.forName("com.androidaccelerator.p16.shop.CashPayment").getDeclaredConstructor().newInstance() as Payment).pay(1999)
        "json" -> TinyJson.write(Customer("Ada", 36))
        "size" -> Size.valueOf("LARGE").name
        "size-server" -> Size.entries.joinToString { it.name }
        "log" -> { Log.d("Somebody bought something for " + System.nanoTime()); "ok" }
        "crash" -> Checkout().confirm(0)
        else -> error("unknown: $what")
    }

    /** The name comes from the server. No tool can see that `CardPayment` is needed. */
    private fun payments(nameFromServer: String): Payment =
        Class.forName("com.androidaccelerator.p16.shop.$nameFromServer").getDeclaredConstructor().newInstance() as Payment
}

interface Prices { fun currency(): String }
class LocalPrices : Prices { override fun currency() = "EUR" }

class PriceFormatter(private val prices: Prices) {
    fun format(cents: Int) = "${prices.currency()} ${cents / 100}.${cents % 100}"
}

interface Payment { fun pay(cents: Int): String }
class CardPayment : Payment { override fun pay(cents: Int) = "card $cents" }
class CashPayment : Payment { override fun pay(cents: Int) = "cash $cents" }

class Customer(val name: String, val age: Int)

/** What many old JSON libraries do: the names of the fields become the names in the JSON. */
object TinyJson {
    fun write(value: Any): String = value.javaClass.declaredFields
        .filter { !Modifier.isStatic(it.modifiers) }
        .sortedBy { it.name }
        .joinToString(",", "{", "}") { it.isAccessible = true; "\"${it.name}\":\"${it.get(value)}\"" }
}

enum class Size { SMALL, LARGE }

object Log {
    @JvmStatic fun d(message: String) { lines += message }
    val lines = mutableListOf<String>()
}

class Checkout {
    fun confirm(items: Int): String {
        check(items > 0) { "The basket is empty" }
        return "confirmed"
    }
}

/** Nobody calls this. */
class ChristmasSale2019 { fun discount() = "🎄 10%" }
