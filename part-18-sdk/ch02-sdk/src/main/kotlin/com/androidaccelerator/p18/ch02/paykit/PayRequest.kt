package com.androidaccelerator.p18.ch02.paykit

/** Not a data class: then we can add a property next year without breaking anyone. */
public class PayRequest(
    /** The order on your server. The same id never charges twice. */
    public val orderId: String,
    public val amountMinor: Long,
    /** ISO 4217, for example "EUR". */
    public val currency: String,
) {
    init {
        require(amountMinor > 0) { "amountMinor must be positive, was $amountMinor" }
        require(currency.length == 3) { "currency must have 3 letters, was '$currency'" }
    }

    override fun equals(other: Any?): Boolean =
        other is PayRequest && orderId == other.orderId && amountMinor == other.amountMinor && currency == other.currency

    override fun hashCode(): Int = orderId.hashCode()
    override fun toString(): String = "PayRequest(orderId=$orderId, $amountMinor $currency)"
}
