package com.androidaccelerator.p14.ch08.scale

import java.io.File

enum class Kind { CODE, NATIVE, RESOURCES, ASSETS, OTHER }

data class Item(val path: String, val kind: Kind, val packed: Long)

/** [allowedGrowth] per pull request, and [max] for the whole thing. In bytes. */
data class Budget(val allowedGrowth: Long, val max: Long)

data class Change(val path: String, val before: Long, val after: Long) { val diff get() = after - before }

data class Verdict(val ok: Boolean, val before: Long, val after: Long, val byKind: Map<Kind, Long>, val biggest: List<Change>, val reasons: List<String>)

interface Scale {
    /** What's in the APK, with the size that it has inside of it. An APK is a ZIP file. */
    fun unpack(apk: File): List<Item>

    fun compare(before: List<Item>, after: List<Item>, budget: Budget): Verdict

    /** Files with the same content, more than once. Each group: the paths, sorted. */
    fun twins(apk: File): List<List<String>>
}
