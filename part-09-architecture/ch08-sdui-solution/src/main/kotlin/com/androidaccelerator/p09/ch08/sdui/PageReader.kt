package com.androidaccelerator.p09.ch08.sdui

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull

/** Reads block by block, so that one bad block costs one block. [lost] hears about everything that we leave out. */
class PageReader(private val lost: (String) -> Unit) {
    private val json = Json { ignoreUnknownKeys = true }

    fun read(text: String): List<Block>? {
        val page = try { json.parseToJsonElement(text) as? JsonObject } catch (e: SerializationException) { null } ?: return null
        val schema = (page["schema"] as? JsonPrimitive)?.intOrNull ?: return null
        if (schema > OUR_SCHEMA) { lost("schema $schema"); return null }
        return (page["blocks"] as? JsonArray)?.mapNotNull(::block)
    }

    private tailrec fun block(element: JsonElement): Block? {
        val type = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.content ?: return null
        if (type in KNOWN) return decode(type, element)
        val fallback = element["fallback"]
        if (fallback == null) { lost("unknown: $type"); return null }
        return block(fallback)
    }

    private fun decode(type: String, element: JsonElement): Block? {
        val block = try { json.decodeFromJsonElement<Block>(element) } catch (e: SerializationException) { lost("broken: $type"); return null }
        if (block is Offer && !block.open.startsWith("shop://")) { lost("forbidden: ${block.open}"); return null }
        return block
    }

    private companion object { val KNOWN = setOf("headline", "offer") }
}
