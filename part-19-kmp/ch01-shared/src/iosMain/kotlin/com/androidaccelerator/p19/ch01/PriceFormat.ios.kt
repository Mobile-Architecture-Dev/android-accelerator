package com.androidaccelerator.p19.ch01

import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSLocale
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

actual fun formatPrice(price: Cents, currency: String, localeTag: String): String {
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        locale = NSLocale(localeIdentifier = localeTag)
        currencyCode = currency
    }
    val amount = NSDecimalNumber(mantissa = price.value.toULong(), exponent = (-2).toShort(), isNegative = false)
    return formatter.stringFromNumber(amount)!!
}
