package com.androidaccelerator.p13.ch05

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull

/**
 * The app writes down an example of what it reads. The server's build checks its real answer against it.
 * More fields are fine. Missing ones, or another type, break the app.
 */
fun broken(example: JsonElement, answer: JsonElement?, path: String = "$"): List<String> = when {
    answer == null -> listOf("$path is missing")
    kind(example) != kind(answer) -> listOf("$path was a ${kind(example)}, and is now a ${kind(answer)}")
    example is JsonObject -> example.flatMap { (name, value) -> broken(value, (answer as JsonObject)[name], "$path.$name") }
    example is JsonArray -> (answer as JsonArray).flatMapIndexed { i, item -> broken(example.first(), item, "$path[$i]") }
    else -> emptyList()
}

private fun kind(json: JsonElement) = when {
    json is JsonObject -> "object"
    json is JsonArray -> "list"
    json is JsonNull -> "null"
    json is JsonPrimitive && json.isString -> "text"
    (json as JsonPrimitive).booleanOrNull != null -> "yes or no"
    json.doubleOrNull != null -> "number"
    else -> "something else"
}
