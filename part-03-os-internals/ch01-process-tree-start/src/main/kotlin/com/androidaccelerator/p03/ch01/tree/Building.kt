package com.androidaccelerator.p03.ch01.tree

data class AndroidProcess(val user: String, val pid: Int, val parent: Int, val name: String)

/** Which floor of the building does a process live on? */
enum class Floor { KERNEL, HAL, NATIVE, ZYGOTE, SYSTEM_SERVER, APP }

class Building(val processes: List<AndroidProcess>) {
    /** The parents of a process, from the nearest one up to init. Without the process itself. */
    fun ancestors(pid: Int): List<AndroidProcess> = TODO("Step 2")

    fun floor(process: AndroidProcess): Floor = TODO("Step 3")

    /** Everything that dies when this process dies: its children, their children, and so on. */
    fun diesWith(name: String): List<String> = TODO("Step 4")
}

/** The output of `ps -A -o USER,PID,PPID,NAME`. The first line is the header. */
fun parse(ps: String): List<AndroidProcess> = TODO("Step 1")
