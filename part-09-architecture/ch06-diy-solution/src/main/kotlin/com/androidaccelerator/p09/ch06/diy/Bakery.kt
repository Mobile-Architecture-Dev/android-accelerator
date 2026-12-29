package com.androidaccelerator.p09.ch06.diy

/** Heating up is expensive. One per bakery is enough. */
class Oven { init { heated++ }; companion object { var heated = 0 } }
class Baker(val oven: Oven)
class Apron(val shift: String)
