package com.androidaccelerator.p03.ch08.doorman

/** Lets our own app in, and the friends on the list: package name to the SHA-256 of their certificate. */
class Doorman(private val building: Building, private val friends: Map<String, String>) {

    /** Call this first, and on the Binder thread. Returns the UID of the caller. */
    fun check(): Int {
        val uid = building.callingUid()
        if (uid == building.myUid) return uid
        val isFriend = building.packagesOf(uid).any { name ->
            friends[name]?.let { certificate -> building.isSignedWith(name, certificate) } ?: false
        }
        if (!isFriend) throw SecurityException("uid $uid is not on the list")
        return uid
    }

    /** Runs [block] with the rights of our own app, and not with those of the caller. */
    fun <T> asMyself(block: () -> T): T {
        val token = building.clearCallingIdentity()
        try { return block() } finally { building.restoreCallingIdentity(token) }
    }
}
