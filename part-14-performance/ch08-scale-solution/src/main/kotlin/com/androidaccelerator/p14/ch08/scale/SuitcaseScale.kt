package com.androidaccelerator.p14.ch08.scale

import java.io.File
import java.util.zip.ZipFile

class SuitcaseScale : Scale {
    override fun unpack(apk: File): List<Item> = ZipFile(apk).use { zip ->
        zip.entries().asSequence().filterNot { it.isDirectory }.map { Item(it.name, kindOf(it.name), it.compressedSize) }.toList()
    }

    private fun kindOf(path: String) = when {
        Regex("classes\\d*\\.dex").matches(path) -> Kind.CODE
        path.startsWith("lib/") && path.endsWith(".so") -> Kind.NATIVE
        path.startsWith("res/") || path == "resources.arsc" -> Kind.RESOURCES
        path.startsWith("assets/") -> Kind.ASSETS
        else -> Kind.OTHER
    }

    override fun compare(before: List<Item>, after: List<Item>, budget: Budget): Verdict {
        val old = before.associate { it.path to it.packed }
        val new = after.associate { it.path to it.packed }
        val changes = (old.keys + new.keys).map { Change(it, old[it] ?: 0, new[it] ?: 0) }.filter { it.diff != 0L }
        val byKind = Kind.entries.associateWith { kind -> after.sum(kind) - before.sum(kind) }.filterValues { it != 0L }
        val total = new.values.sum()
        val growth = total - old.values.sum()
        val reasons = buildList {
            if (growth > budget.allowedGrowth) add("grows by $growth bytes, allowed: ${budget.allowedGrowth}")
            if (total > budget.max && growth > 0) add("$total bytes in total, allowed: ${budget.max}")
        }
        return Verdict(reasons.isEmpty(), old.values.sum(), total, byKind, changes.sortedByDescending { it.diff }.filter { it.diff > 0 }.take(3), reasons)
    }

    private fun List<Item>.sum(kind: Kind) = filter { it.kind == kind }.sumOf { it.packed }

    override fun twins(apk: File): List<List<String>> = ZipFile(apk).use { zip ->
        zip.entries().asSequence().filter { !it.isDirectory && it.size > 0 }.toList()
            .groupBy { it.size to it.crc }.values.filter { it.size > 1 }
            .flatMap { same -> same.groupBy { zip.getInputStream(it).readBytes().toList() }.values } // the same checksum isn't a proof
            .filter { it.size > 1 }.map { group -> group.map { it.name }.sorted() }.sortedBy { it.first() }
    }
}

fun main(args: Array<String>) {
    val items = SuitcaseScale().unpack(File(args[0]))
    println("%,d bytes".format(items.sumOf { it.packed }))
    items.groupBy { it.kind }.mapValues { (_, all) -> all.sumOf { it.packed } }.entries.sortedByDescending { it.value }.forEach { println("%,12d %s".format(it.value, it.key)) }
    items.sortedByDescending { it.packed }.take(8).forEach { println("%,12d   %s".format(it.packed, it.path)) }
}
