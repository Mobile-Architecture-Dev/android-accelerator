package com.androidaccelerator.p08.ch02.receipt

import android.content.res.Resources
import android.icu.text.NumberFormat
import android.icu.util.Currency
import androidx.core.text.BidiFormatter
import java.math.BigDecimal
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** All the words on the receipt. Whole sentences from the resources, everything else from ICU. */
class ReceiptText(private val resources: Resources) {
    private val locale: Locale get() = resources.configuration.locales[0]

    fun title() = resources.getString(R.string.title)

    fun thanks(order: Order) = order.items.size.let { resources.getQuantityString(R.plurals.thanks, it, it, order.customer) }

    fun price(amount: BigDecimal, currency: String): String = NumberFormat.getCurrencyInstance(locale)
        .also { it.currency = Currency.getInstance(currency) }
        .format(amount)

    fun total(order: Order) = resources.getString(R.string.total, price(order.total, order.currency))

    fun ready(order: Order) = resources.getString(
        R.string.ready,
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale).withZone(order.cafeZone).format(order.ready),
    )

    fun call(order: Order) =
        resources.getString(R.string.call, BidiFormatter.getInstance(locale).unicodeWrap(order.cafePhone))

    /** Goes into the JSON for the payment. A machine reads it, so it has no language. */
    fun priceForServer(amount: BigDecimal): String = String.format(Locale.ROOT, "%.2f", amount)
}
