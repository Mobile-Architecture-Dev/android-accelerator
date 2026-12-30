package com.androidaccelerator.p16.elephant

import java.time.Instant
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Collects the files in `changes/` into `build/release-notes.md`, and checks that the result isn't too long for the store.
 *
 * It works. It's also the reason why every build takes three seconds longer. TODO: see the acceptance criteria.
 */
class ReleaseNotesPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        println("release notes: getting ready")
        val changes = project.file("changes").listFiles().orEmpty().sorted().map { it.readText().trim() }
        val target = project.file("build/release-notes.md")

        project.tasks.create("releaseNotes") {
            it.doLast {
                target.parentFile.mkdirs()
                target.writeText(
                    "# Version ${project.version}\n" +
                        changes.joinToString("") { change -> "- $change\n" } +
                        "\nwritten by ${System.getProperty("user.name")} at ${Instant.now()}\n",
                )
            }
        }

        project.tasks.create("checkReleaseNotes") {
            it.doLast {
                check(target.readText().length <= 500) { "The store allows 500 characters" }
            }
        }
    }
}
