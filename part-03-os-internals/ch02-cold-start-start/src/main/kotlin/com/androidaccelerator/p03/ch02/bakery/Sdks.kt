package com.androidaccelerator.p03.ch02.bakery

object CrashReporter { fun start() = Oven.bake("crash reporter", 5) }

object Analytics { fun start() = Oven.bake("analytics", 120) }

object Menu {
    fun load(): List<String> {
        Oven.bake("menu", 150)
        return listOf("Plum cake", "Rye bread", "Pretzel")
    }
}
