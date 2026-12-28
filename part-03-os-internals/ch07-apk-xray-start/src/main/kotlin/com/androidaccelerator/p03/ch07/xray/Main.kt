package com.androidaccelerator.p03.ch07.xray

import java.io.File
import kotlin.system.exitProcess

/** Usage: ./gradlew :part-03-os-internals:ch07-apk-xray-solution:run --args="/path/to/app.apk" */
fun main(args: Array<String>) {
    val problems = readApk(File(args.first())) { entries ->
        println("Size by content, packed:")
        weigh(entries).entries.sortedByDescending { it.value }.forEach { (content, size) -> println("%,14d  %s".format(size, content)) }
        pageProblems(entries)
    }
    problems.forEach { println("NOT READY FOR 16 KB: $it") }
    if (problems.isNotEmpty()) exitProcess(1)      // so that a CI job fails
    println("Ready for 16 KB pages")
}
