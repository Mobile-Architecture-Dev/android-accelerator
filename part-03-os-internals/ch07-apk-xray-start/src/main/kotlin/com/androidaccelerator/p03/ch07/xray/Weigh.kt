package com.androidaccelerator.p03.ch07.xray

enum class Content { CODE, NATIVE, RESOURCE_TABLE, RESOURCES, ASSETS, MANIFEST, SIGNATURE_V1, OTHER }

// TODO Part A: which kind of content is it? Not everything that ends with ".dex" is loaded as code.
fun contentOf(name: String): Content = Content.OTHER

/** How many bytes does each kind of content take in the APK? */
// TODO Part A: add up the packed sizes
fun weigh(entries: List<Entry>): Map<Content, Long> = emptyMap()
