package com.androidaccelerator.p03.ch05.menu

import java.io.File
import java.lang.reflect.Method
import org.junit.Assert.*
import org.junit.Test

/** One line of the profile, such as `HSPLcom/example/Menu;->parse()V`. */
class Rule(line: String) {
    val flags = line.substringBefore("L")
    private val pattern = line.removePrefix(flags)
    val isForMethods = "->" in pattern
    private val regex = Regex(pattern.split("**").joinToString(".*") { part -> part.split("*").joinToString("[^/]*") { Regex.escape(it) } })
    fun matches(descriptor: String) = regex.matches(descriptor)
}

class BaselineProfileTest {
    private val rules = File("src/main/baseline-prof.txt").let { if (it.exists()) it.readLines() else emptyList() }
        .map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.map(::Rule)

    private val startup = listOf(MainActivity::class.java, MenuParser::class.java, MenuBoard::class.java, Dish::class.java)

    private fun Class<*>.descriptor(): String = when {
        this == Void.TYPE -> "V"
        isPrimitive -> java.lang.reflect.Array.newInstance(this, 0).javaClass.name.drop(1)
        isArray -> name.replace('.', '/')
        else -> "L${name.replace('.', '/')};"
    }
    private fun Method.descriptor() = declaringClass.descriptor() + "->" + name +
        parameterTypes.joinToString("", "(", ")") { it.descriptor() } + returnType.descriptor()

    @Test fun there_are_rules() = assertTrue("The profile is empty", rules.isNotEmpty())

    @Test fun the_first_screen_is_covered() {
        val missing = startup.flatMap { it.declaredMethods.toList() }.filterNot { it.isSynthetic }.map { it.descriptor() }
            .filter { method -> rules.none { it.isForMethods && 'H' in it.flags && 'S' in it.flags && it.matches(method) } }
        assertEquals("Not compiled in advance", emptyList<String>(), missing)
    }

    @Test fun the_classes_are_listed_too() {
        val missing = startup.map { it.descriptor() }.filter { type -> rules.none { !it.isForMethods && it.matches(type) } }
        assertEquals(emptyList<String>(), missing)
    }

    @Test fun work_for_the_night_is_not_in_the_profile() {
        val report = EndOfDayReport::class.java
        assertTrue("There are no rules yet", rules.isNotEmpty())
        assertTrue((report.declaredMethods.map { it.descriptor() } + report.descriptor()).none { d -> rules.any { it.matches(d) } })
    }

    @Test fun the_menu_still_works() {
        val lines = MenuBoard(MenuParser(menuText(30)).parse()).lines()
        assertEquals("Cake number 0  1,10", lines.first()); assertEquals(10, lines.size)
    }
}
