package com.androidaccelerator.p14.ch02

import android.content.Context
import androidx.tracing.trace
import java.io.File
import java.util.Properties

/** Stands for code that isn't ours: it keeps one thread busy. */
private fun burn(ms: Long) {
    val end = System.nanoTime() + ms * 1_000_000
    while (System.nanoTime() < end) Math.sqrt(ms.toDouble())
}

object AdsSdk { fun start() = trace("ads sdk") { burn(80) } }

class ObjectGraph { fun buildEverything() = burn(40) }

/** Real reading and real parsing, from a real file. */
class Settings(private val context: Context) {
    fun load(): Properties {
        val file = File(context.filesDir, "settings.properties")
        if (!file.exists()) file.writeText(List(5_000) { "setting.$it=value $it" }.joinToString("\n"))
        return Properties().apply { file.inputStream().use(::load) }
    }
}

data class Dish(val name: String, val cents: Int)

class Menu(private val context: Context) {
    fun load(): List<Dish> {
        val file = File(context.filesDir, "menu.csv")
        if (!file.exists()) file.writeText(List(20_000) { "Cake $it;${100 + it % 900}" }.joinToString("\n"))
        return file.readLines().map { line -> line.split(';').let { Dish(it[0], it[1].toInt()) } }
            .sortedWith(compareBy({ it.cents }, { it.name })).take(200)
    }
}
