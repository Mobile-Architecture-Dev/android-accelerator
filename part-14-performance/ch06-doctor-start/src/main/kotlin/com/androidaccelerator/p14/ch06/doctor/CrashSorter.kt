package com.androidaccelerator.p14.ch06.doctor

class CrashSorter(private val ours: String) : Sorter {
    override fun groupOf(crash: Crash): String =
        "${crash.exception}: ${crash.message} at ${crash.frames.first()}" // TODO: 40,000 groups, one per customer
}
