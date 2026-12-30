package com.androidaccelerator.p14.ch08.scale

import java.io.File
import java.util.zip.ZipFile

/** Weighs what's unpacked, and is never angry. */
class SuitcaseScale : Scale {
    override fun unpack(apk: File): List<Item> = ZipFile(apk).use { zip ->
        zip.entries().asSequence().map { Item(it.name, Kind.OTHER, it.size) }.toList() // TODO: kinds, and the packed size
    }

    override fun compare(before: List<Item>, after: List<Item>, budget: Budget) =
        Verdict(true, before.sumOf { it.packed }, after.sumOf { it.packed }, emptyMap(), emptyList(), emptyList()) // TODO

    override fun twins(apk: File): List<List<String>> = emptyList() // TODO
}
