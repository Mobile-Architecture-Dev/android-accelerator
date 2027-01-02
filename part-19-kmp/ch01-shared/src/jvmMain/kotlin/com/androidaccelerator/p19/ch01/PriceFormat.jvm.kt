package com.androidaccelerator.p19.ch01

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

actual fun formatPrice(price: Cents, currency: String, localeTag: String): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag(localeTag))
        .apply {
            this.currency = Currency.getInstance(currency)
            // Setting the currency doesn't set its digits. Without this, Japan sees 1,234.50 euros as 1,234.
            minimumFractionDigits = this.currency.defaultFractionDigits
            maximumFractionDigits = this.currency.defaultFractionDigits
        }
        .format(BigDecimal.valueOf(price.value, 2))
