package com.androidaccelerator.p16.testdata

import com.androidaccelerator.p16.testkit.SampleBuild
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.api.io.TempDir

/** Four computers share the tests of eight modules. Each module is tested by exactly one of them. */
class ShardTest {
    @TempDir lateinit var folder: Path

    @Test fun `each module is tested once`() {
        val modules = listOf("app", "cart", "core", "login", "maps", "orders", "profile", "search")
        val build = SampleBuild(folder.toFile())
        build.file("settings.gradle.kts", modules.joinToString(prefix = "include(", postfix = ")") { "\"$it\"" })
        build.file("shard.gradle.kts", """
            val shards = providers.gradleProperty("shards").map(String::toInt).getOrElse(1)
            val shard = providers.gradleProperty("shard").map(String::toInt).getOrElse(0)

            tasks.register("testShard") {
                if (Math.floorMod(project.path.hashCode(), shards) == shard) dependsOn("test")
            }
        """)
        modules.forEach { build.file("$it/build.gradle.kts", "plugins { `java-library` }\napply(from = rootProject.file(\"shard.gradle.kts\"))") }

        val tested = (0..3).map { shard ->
            build.run("testShard", "-Pshards=4", "-Pshard=$shard").tasks.map { it.path }.filter { it.endsWith(":test") }
        }
        println(tested)
        assertEquals(modules.map { ":$it:test" }, tested.flatten().sorted())
    }
}
