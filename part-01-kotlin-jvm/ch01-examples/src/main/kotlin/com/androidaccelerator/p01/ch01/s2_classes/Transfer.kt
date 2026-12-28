package com.androidaccelerator.p01.ch01.s2_classes

@JvmInline
value class AccountId(val raw: String)

@JvmInline
value class Cents(val amount: Long)

fun transfer(from: AccountId, to: AccountId, amount: Cents): String =
    "Moving ${amount.amount} from ${from.raw} to ${to.raw}"
