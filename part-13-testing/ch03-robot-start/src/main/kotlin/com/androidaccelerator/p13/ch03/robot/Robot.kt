package com.androidaccelerator.p13.ch03.robot

/** Says whether something is still going on that the main queue doesn't know about. */
interface IdlingResource {
    val name: String
    val isIdle: Boolean
}

/** Up when work starts, down when it's done. */
class CountingIdlingResource(override val name: String) : IdlingResource {
    // TODO: count
    override val isIdle = true
    fun increment() = Unit
    fun decrement() = Unit
}

class AppNotIdleException(message: String) : RuntimeException(message)

/** A tiny Espresso. It never looks at the screen while the app is still busy. */
class Robot(private val phone: PaperPhone, private val timeoutMs: Long = 60_000) {

    fun register(resource: IdlingResource) = Unit

    /** Waits until the app is idle, and then looks or taps. */
    // TODO: when is an app idle? What do you do until then?
    fun <T> onScreen(look: () -> T): T = look()

    /** Doesn't care about idle. It asks again and again until it's true. */
    fun waitUntil(timeoutMs: Long = 1_000, condition: () -> Boolean) = Unit
}
