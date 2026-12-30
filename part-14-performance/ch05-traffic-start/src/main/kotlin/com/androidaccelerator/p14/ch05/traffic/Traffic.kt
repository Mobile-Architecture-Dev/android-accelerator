package com.androidaccelerator.p14.ch05.traffic

/** `- waiting to lock <0x0a> (a java.lang.Object) held by thread 23` */
data class Wanted(val lock: String, val heldBy: Int?)

/** One thread from the dump. [frames] from the top of the stack to the bottom, without the "at ". */
data class Car(
    val name: String, val tid: Int, val state: String,
    val frames: List<String>, val waitsFor: Wanted? = null, val holds: Set<String> = emptySet(),
)

enum class Cause { DEADLOCK, LOCK, OTHER_PROCESS, DISK, SLEEPING, BUSY, ALREADY_IDLE }

/** [road]: who waits for whom, starting with main. [where]: the first line of our own code at the end of the road. */
data class Diagnosis(val cause: Cause, val road: List<String>, val where: String?)

interface TrafficHelicopter {
    /** All Java threads of a dump. Whatever it doesn't understand, it leaves out. */
    fun look(dump: String): List<Car>

    /** Why isn't main moving? [ours] is the beginning of our package names. */
    fun diagnose(cars: List<Car>, ours: String): Diagnosis
}
