package com.androidaccelerator.p16.loft

import java.lang.reflect.Modifier

/** Everything that an old app has in its loft. R8 comes tomorrow. Do we know what we still need? */
object Loft {
    @JvmStatic
    fun run(what: String): String = when {
        what.startsWith("pay ") -> payment(what.removePrefix("pay ")).pay(1999)
        what == "order" -> Fields.write(Order("A-17", 1999, "please ring twice"))
        what == "event" -> EventBus().apply { register(Badge) }.post("basket").let { Badge.text }
        what == "checkout" -> CheckoutController(OrderValidator()).confirm(Order("A-18", 0, ""))
        what == "log" -> { DebugLog.verbose("opened"); "ok" }
        else -> error("unknown: $what")
    }

    /** The server sends the name of the payment method, for example "Card". */
    private fun payment(method: String): PaymentMethod =
        Class.forName("com.androidaccelerator.p16.loft.payment.${method}Payment").getDeclaredConstructor().newInstance() as PaymentMethod

    interface PaymentMethod { fun pay(cents: Int): String }
}

/** Our server expects exactly these names. Written by an old JSON class with reflection. */
class Order(val orderId: String, val totalCents: Int, val note: String)

object Fields {
    fun write(value: Any): String = value.javaClass.declaredFields
        .filter { !Modifier.isStatic(it.modifiers) }.sortedBy { it.name }
        .joinToString(",", "{", "}") { it.isAccessible = true; "\"${it.name}\":\"${it.get(value)}\"" }
}

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Subscribe

/** Finds the methods with @Subscribe, and calls them. */
class EventBus {
    private val listeners = mutableListOf<Any>()
    fun register(listener: Any) { listeners += listener }
    fun post(event: String) = listeners.forEach { listener ->
        listener.javaClass.declaredMethods.filter { it.isAnnotationPresent(Subscribe::class.java) }.forEach { it.invoke(listener, event) }
    }
}

object Badge {
    var text = "empty"
    @Subscribe fun onEvent(event: String) { text = "1 in $event" }
    fun neverUsed() = "dust"
}

class OrderValidator {
    fun validate(order: Order) = require(order.totalCents > 0) { "Order ${order.orderId} is empty" }
}

class CheckoutController(private val validator: OrderValidator) {
    fun confirm(order: Order): String { validator.validate(order); return "confirmed" }
}

object DebugLog {
    val lines = mutableListOf<String>()
    @JvmStatic fun verbose(message: String) { lines += "debug: $message" }
}
