package com.androidaccelerator.p01.ch01.s8_extensions

// ✅ Option A: you own the types → use a real member
interface Badge { fun label(): String }
class SaleBadge : Badge { override fun label() = "sale" }

// ✅ Option B: closed hierarchy → one extension that checks the runtime type
sealed interface Payment
data class Card(val last4: String) : Payment
data object Cash : Payment

fun Payment.label(): String = when (this) {
    is Card -> "Card •••• $last4"
    Cash -> "Cash"
}
