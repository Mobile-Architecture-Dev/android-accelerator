package com.androidaccelerator.p01.ch01.s2_classes

enum class DeliverySpeed(val label: String, private val feePerKg: Int) {
    STANDARD("3 to 5 days", 0),
    EXPRESS("Tomorrow", 200),
    DRONE("Within the hour", 900) {
        override fun canCarry(weightKg: Int) = weightKg <= 2   // 👈 one constant, own rule
    };

    open fun canCarry(weightKg: Int): Boolean = weightKg <= 30
    fun feeFor(weightKg: Int): Int = feePerKg * weightKg
}
