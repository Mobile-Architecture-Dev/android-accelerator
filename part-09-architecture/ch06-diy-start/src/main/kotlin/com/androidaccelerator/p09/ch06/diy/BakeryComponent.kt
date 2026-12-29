package com.androidaccelerator.p09.ch06.diy

/** What Dagger would write for a scoped Oven, an unscoped Baker, and a child component per shift. */
class BakeryComponent private constructor() {
    // TODO 2: one oven per component, built when the first one asks for it
    fun oven(): Oven = Oven()
    fun baker(): Baker = Baker(Oven())
    fun shift(name: String) = ShiftComponent(name)

    // TODO 3: one apron per shift, and the oven of the bakery
    inner class ShiftComponent internal constructor(private val name: String) {
        fun apron(): Apron = Apron(name)
        fun baker(): Baker = Baker(Oven())
    }

    companion object { fun create() = BakeryComponent() }
}
