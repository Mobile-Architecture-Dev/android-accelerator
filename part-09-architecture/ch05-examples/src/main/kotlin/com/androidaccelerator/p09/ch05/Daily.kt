package com.androidaccelerator.p09.ch05

/** Builder. In Kotlin, you mostly need one if the building takes several steps, or if Java is calling. */
class Alarm private constructor(val hour: Int, val label: String, val days: Set<String>) {
    class Builder(private val hour: Int) {
        private var label = "Alarm"
        private val days = linkedSetOf<String>()
        fun label(text: String) = apply { label = text }
        fun on(day: String) = apply { days += day }
        fun build(): Alarm { require(hour in 0..23) { "No such hour: $hour" }; return Alarm(hour, label, days.toSet()) }
    }
}

/** What the same thing looks like as Kotlin: named arguments with defaults. */
data class KotlinAlarm(val hour: Int, val label: String = "Alarm", val days: Set<String> = emptySet()) {
    init { require(hour in 0..23) { "No such hour: $hour" } }
}

/** Factory: the caller says what it needs, and somebody else decides which class that is. */
interface Player { val name: String }
private object LocalPlayer : Player { override val name = "local" }
private object StreamPlayer : Player { override val name = "stream" }
fun playerFor(url: String): Player = if (url.startsWith("file:")) LocalPlayer else StreamPlayer

/** Adapter: two shapes that don't fit, and a small part in between. Like RecyclerView.Adapter: a list goes in, views come out. */
interface Thermometer { fun celsius(): Double }
class OldAmericanSensor { fun readFahrenheit() = 68.0 }
class SensorAdapter(private val sensor: OldAmericanSensor) : Thermometer {
    override fun celsius() = (sensor.readFahrenheit() - 32) * 5 / 9
}
