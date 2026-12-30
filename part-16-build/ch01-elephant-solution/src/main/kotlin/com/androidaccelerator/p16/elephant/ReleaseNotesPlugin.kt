package com.androidaccelerator.p16.elephant

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Collects the files in `changes/` into `build/release-notes.md`, and checks that the result isn't too long for the store. */
class ReleaseNotesPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val notes = project.tasks.register("releaseNotes", ReleaseNotesTask::class.java) {
            it.version.set(project.provider { project.version.toString() })
            it.changes.from(project.layout.projectDirectory.dir("changes").asFileTree)
            it.notes.set(project.layout.buildDirectory.file("release-notes.md"))
        }
        project.tasks.register("checkReleaseNotes", CheckReleaseNotesTask::class.java) {
            it.notes.set(notes.flatMap(ReleaseNotesTask::notes)) // The value, and who makes it.
            it.maxLength.convention(500)
            it.receipt.set(project.layout.buildDirectory.file("release-notes.ok"))
        }
    }
}

@CacheableTask
abstract class ReleaseNotesTask : DefaultTask() {
    @get:Input
    abstract val version: Property<String>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY) // The order depends on the names. Where the folder is doesn't matter.
    abstract val changes: ConfigurableFileCollection

    @get:OutputFile
    abstract val notes: RegularFileProperty

    @TaskAction
    fun write() {
        val lines = changes.files.sortedBy { it.name }.joinToString("") { "- ${it.readText().trim()}\n" }
        notes.get().asFile.writeText("# Version ${version.get()}\n$lines")
    }
}

@CacheableTask
abstract class CheckReleaseNotesTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val notes: RegularFileProperty

    @get:Input
    abstract val maxLength: Property<Int>

    /** A check has no result. So it leaves a receipt, and Gradle knows that there's nothing to do. */
    @get:OutputFile
    abstract val receipt: RegularFileProperty

    @TaskAction
    fun check() {
        val length = notes.get().asFile.readText().length
        check(length <= maxLength.get()) { "The store allows ${maxLength.get()} characters, these are $length" }
        receipt.get().asFile.writeText("ok")
    }
}
