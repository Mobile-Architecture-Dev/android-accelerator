package com.androidaccelerator.p09.ch06.diy

/** What Dagger would write for a scoped Oven, an unscoped Baker, and a child component per shift. */
class BakeryComponent private constructor() {
    private val ovenProvider: Provider<Oven> = DoubleCheck.of { Oven() }                 // scoped
    private val bakerProvider: Provider<Baker> = Provider { Baker(ovenProvider.get()) }  // not scoped

    fun oven(): Oven = ovenProvider.get()
    fun baker(): Baker = bakerProvider.get()
    fun shift(name: String) = ShiftComponent(name)

    /** `inner`: the child holds its parent, and asks it for what it doesn't have itself. */
    inner class ShiftComponent internal constructor(name: String) {
        private val apronProvider = DoubleCheck.of { Apron(name) }
        fun apron(): Apron = apronProvider.get()
        fun baker(): Baker = this@BakeryComponent.baker()
    }

    companion object { fun create() = BakeryComponent() }
}
