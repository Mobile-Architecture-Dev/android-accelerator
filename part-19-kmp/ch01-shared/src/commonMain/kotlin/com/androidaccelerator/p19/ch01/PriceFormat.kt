package com.androidaccelerator.p19.ch01

/** Each platform knows how its users write a price. */
expect fun formatPrice(price: Cents, currency: String, localeTag: String): String
