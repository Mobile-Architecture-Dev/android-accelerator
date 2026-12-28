package com.androidaccelerator.p03.ch07.xray

enum class Content { CODE, NATIVE, RESOURCE_TABLE, RESOURCES, ASSETS, MANIFEST, SIGNATURE_V1, OTHER }

fun contentOf(name: String): Content = when {
    Regex("""classes\d*\.dex""").matches(name) -> Content.CODE
    name.startsWith("lib/") && name.endsWith(".so") -> Content.NATIVE
    name == "resources.arsc" -> Content.RESOURCE_TABLE
    name.startsWith("res/") -> Content.RESOURCES
    name.startsWith("assets/") -> Content.ASSETS
    name == "AndroidManifest.xml" -> Content.MANIFEST
    Regex("""META-INF/([^/]+\.(SF|RSA|DSA|EC)|MANIFEST\.MF)""").matches(name) -> Content.SIGNATURE_V1
    else -> Content.OTHER
}

/** How many bytes does each kind of content take in the APK? */
fun weigh(entries: List<Entry>): Map<Content, Long> =
    entries.groupingBy { contentOf(it.name) }.fold(0L) { sum, entry -> sum + entry.packedSize }
