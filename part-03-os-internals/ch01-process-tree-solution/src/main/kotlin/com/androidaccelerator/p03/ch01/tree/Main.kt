package com.androidaccelerator.p03.ch01.tree

/** With a file: `adb shell ps -A -o USER,PID,PPID,NAME > mine.txt`, then `run --args="$PWD/mine.txt"`. */
fun main(args: Array<String>) {
    val text = args.firstOrNull()?.let { java.io.File(it).readText() }
        ?: object {}.javaClass.getResource("/android17.txt")!!.readText()
    val building = Building(parse(text))
    building.processes.filter { building.floor(it) != Floor.KERNEL }.forEach { process ->
        println("${"  ".repeat(building.ancestors(process.pid).size)}${process.name}  (${building.floor(process)})")
    }
}
