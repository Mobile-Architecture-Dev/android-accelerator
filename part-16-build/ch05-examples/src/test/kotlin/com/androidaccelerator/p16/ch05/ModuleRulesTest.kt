package com.androidaccelerator.p16.ch05

import com.androidaccelerator.p16.testkit.SampleBuild
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContains
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.io.TempDir

/** "A feature may not depend on a feature", checked on the resolved graph and not on the text of a build file. */
class ModuleRulesTest {
    @TempDir lateinit var folder: Path
    private val build by lazy { SampleBuild(folder.toFile()) }

    @BeforeEach fun shop() {
        build.file("settings.gradle.kts", """
            include(":core", ":feature-cart", ":feature-orders")
        """)
        build.file("build-logic.gradle.kts", RULE)
        build.file("core/build.gradle.kts", "plugins { `java-library` }")
        build.file("feature-cart/build.gradle.kts", feature("implementation(project(\":core\"))"))
    }

    private fun feature(dependency: String) = "plugins { `java-library` }\n" +
        "apply(from = rootProject.file(\"build-logic.gradle.kts\"))\ndependencies { $dependency }"

    @Test fun `a feature that uses the core is fine`() {
        build.file("feature-orders/build.gradle.kts", feature("implementation(project(\":core\"))"))
        build.run("checkModuleRules", "--configuration-cache")
        assertContains(build.run("checkModuleRules", "--configuration-cache").output, "Configuration cache entry reused")
    }

    @Test fun `a feature that uses a feature stops the build`() {
        build.file("feature-orders/build.gradle.kts", feature("implementation(project(\":feature-cart\"))"))
        val output = build.fail("checkModuleRules", "--configuration-cache").output
        assertContains(output, ":feature-orders may not depend on :feature-cart")
    }

    private companion object {
        val RULE = """
            abstract class CheckModuleRules : DefaultTask() {
                @get:Input abstract val self: Property<String>
                @get:Input abstract val uses: SetProperty<String>

                @TaskAction fun check() {
                    val sins = uses.get().filter { self.get().startsWith(":feature-") && it.startsWith(":feature-") }
                    if (sins.isNotEmpty()) throw GradleException(
                        "${'$'}{self.get()} may not depend on ${'$'}{sins.joinToString()}. Move the shared part to a core module.")
                }
            }

            tasks.register<CheckModuleRules>("checkModuleRules") {
                self = project.path
                uses = configurations.named("compileClasspath").flatMap { it.incoming.resolutionResult.rootComponent }.map { root ->
                    root.dependencies.filterIsInstance<ResolvedDependencyResult>()
                        .mapNotNull { (it.selected.id as? ProjectComponentIdentifier)?.projectPath }.toSet()
                }
            }
        """
    }
}
