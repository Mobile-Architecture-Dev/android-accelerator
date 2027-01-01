package com.androidaccelerator.p18.ch03.stamp

enum class Deprecation { NONE, WARNING, ERROR, HIDDEN }

/** One line of the API file. For the JVM, the types belong to the name: `pay(Int)Receipt`. */
data class Api(val signature: String, val deprecation: Deprecation = Deprecation.NONE)

data class Version(val major: Int, val minor: Int, val patch: Int) {
    override fun toString() = "$major.$minor.$patch"
}

data class Edition(val api: Set<Api>, val minSdk: Int = 23)

data class Stamped(
    val version: Version,
    /** One line per change, the worst ones first. */
    val changelog: List<String>,
    /** If there's something in here, nothing is published. */
    val objections: List<String> = emptyList(),
)

fun interface StampOffice { fun stamp(last: Version, old: Edition, new: Edition): Stamped }
