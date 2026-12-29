package com.androidaccelerator.p06.ch02.pizza

enum class Topping(val price: Int) { Cheese(100), Olives(80), Truffle(450) }

const val BASE_PRICE = 700           // in cents
const val MAX_COUNT = 5

/** 1230 -> "12.30" */
fun euros(cents: Int) = "%d.%02d".format(cents / 100, cents % 100)
