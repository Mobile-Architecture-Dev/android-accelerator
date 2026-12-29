package com.androidaccelerator.p09.ch08.sdui

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** TODO 1 to 5: one bad block may cost one block, and never the page. [lost] wants to hear about it. */
class PageReader(private val lost: (String) -> Unit) {
    @Serializable private data class Page(val schema: Int, val blocks: List<Block>)

    fun read(text: String): List<Block>? = Json.decodeFromString<Page>(text).blocks
}
