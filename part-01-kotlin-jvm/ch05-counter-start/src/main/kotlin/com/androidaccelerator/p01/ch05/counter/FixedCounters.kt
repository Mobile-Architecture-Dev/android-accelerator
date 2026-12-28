package com.androidaccelerator.p01.ch05.counter

// Fix BrokenCounter four times, with four different techniques.
// The goal, the acceptance criteria and the hints are in the lab of chapter 1.5.

/** 1. Guard the number with synchronized. */
class SynchronizedCounter : OrderCounter {
    override fun increment(): Unit = TODO("synchronized")
    override fun value(): Int = TODO()
}

/** 2. Guard the number with a ReentrantLock. */
class LockCounter : OrderCounter {
    override fun increment(): Unit = TODO("ReentrantLock")
    override fun value(): Int = TODO()
}

/** 3. No lock: use an AtomicInteger. */
class AtomicCounter : OrderCounter {
    override fun increment(): Unit = TODO("AtomicInteger")
    override fun value(): Int = TODO()
}

/** 4. Confinement: only one thread ever touches the number. */
class ConfinedCounter : OrderCounter, AutoCloseable {
    override fun increment(): Unit = TODO("a single-thread executor")
    override fun value(): Int = TODO()
    override fun close(): Unit = TODO("stop the thread")
}
