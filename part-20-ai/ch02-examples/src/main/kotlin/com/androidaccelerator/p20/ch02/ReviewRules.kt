package com.androidaccelerator.p20.ch02

enum class Care { NORMAL, OWNER, OWNER_AND_SECURITY }

private val rules = listOf(
    Regex("(^|/)(auth|payment|crypto)/") to Care.OWNER_AND_SECURITY,
    Regex("AndroidManifest\\.xml$|\\.pro$|libs\\.versions\\.toml$|^\\.github/") to Care.OWNER_AND_SECURITY,
    Regex("(^|/)(sync|migration)/") to Care.OWNER,
    Regex("AGENTS\\.md$") to Care.OWNER,
)

/** The rule asks what is touched, and not who or what has written it. */
fun careFor(changedFiles: List<String>): Care =
    changedFiles.flatMap { file -> rules.filter { (path, _) -> path.containsMatchIn(file) }.map { it.second } }
        .maxOrNull() ?: Care.NORMAL
