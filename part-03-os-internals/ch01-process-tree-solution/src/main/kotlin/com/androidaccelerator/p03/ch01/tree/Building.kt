package com.androidaccelerator.p03.ch01.tree

data class AndroidProcess(val user: String, val pid: Int, val parent: Int, val name: String)

/** Which floor of the building does a process live on? */
enum class Floor { KERNEL, HAL, NATIVE, ZYGOTE, SYSTEM_SERVER, APP }

class Building(val processes: List<AndroidProcess>) {
    private val byPid = processes.associateBy { it.pid }
    private val children = processes.groupBy { it.parent }

    /** The parents of a process, from the nearest one up to init. Without the process itself. */
    fun ancestors(pid: Int): List<AndroidProcess> =
        generateSequence(byPid[pid]) { byPid[it.parent] }.drop(1).toList()

    fun floor(process: AndroidProcess): Floor {
        val parents = ancestors(process.pid).map { it.name }
        return when {
            process.name == "[kthreadd]" || "[kthreadd]" in parents -> Floor.KERNEL
            process.name.startsWith("android.hardware.") -> Floor.HAL
            process.name.startsWith("zygote") -> Floor.ZYGOTE
            process.name == "system_server" -> Floor.SYSTEM_SERVER
            parents.any { it.startsWith("zygote") } -> Floor.APP
            else -> Floor.NATIVE
        }
    }

    /** Everything that dies when this process dies: its children, their children, and so on. */
    fun diesWith(name: String): List<String> {
        val root = processes.first { it.name == name }
        return children[root.pid].orEmpty().flatMap { listOf(it.name) + diesWith(it.name) }
    }
}

/** The output of `ps -A -o USER,PID,PPID,NAME`. The first line is the header. */
fun parse(ps: String): List<AndroidProcess> =
    ps.lines().drop(1).filter { it.isNotBlank() }.map { line ->
        val (user, pid, parent, name) = line.trim().split(Regex("\\s+"), limit = 4)
        AndroidProcess(user, pid.toInt(), parent.toInt(), name)
    }
