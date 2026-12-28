package com.androidaccelerator.p03.ch08.doorman

/** Lets our own app in, and the friends on the list: package name to the SHA-256 of their certificate. */
class Doorman(private val building: Building, private val friends: Map<String, String>) {

    /** Call this first, and on the Binder thread. Returns the UID of the caller. */
    fun check(): Int {
        // TODO Part A: who's calling? Our own app and friends may come in. A friend has the right name AND the right certificate.
        //  Everybody else gets a SecurityException.
        return building.callingUid()
    }

    /** Runs [block] with the rights of our own app, and not with those of the caller. */
    fun <T> asMyself(block: () -> T): T {
        // TODO Part C: put the caller's identity away, and give it back afterwards. In any case.
        return block()
    }
}
