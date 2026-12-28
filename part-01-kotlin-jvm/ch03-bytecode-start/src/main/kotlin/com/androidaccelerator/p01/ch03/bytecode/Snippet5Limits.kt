package com.androidaccelerator.p01.ch03.bytecode

class Limits {
    companion object {
        const val MAX_ITEMS = 20
        val MAX_RETRIES = 3
    }
}

fun totalLimit(): Int = Limits.MAX_ITEMS + Limits.MAX_RETRIES
