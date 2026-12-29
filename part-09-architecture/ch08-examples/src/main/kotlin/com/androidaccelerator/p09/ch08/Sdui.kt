package com.androidaccelerator.p09.ch08

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** The schema: what things mean, and not what they look like. "banner", and not "blue box, 16 dp". */
@Serializable sealed interface Block
@Serializable @SerialName("headline") data class Headline(val text: String) : Block
@Serializable @SerialName("offer") data class Offer(val title: String, val cents: Int, val open: String) : Block

/** From the future: this app version doesn't know the type, and lives on anyway. */
@Serializable data class Unknown(val type: String? = null) : Block

@Serializable data class Page(val schema: Int, val blocks: List<Block>)

val lenient = Json {
    ignoreUnknownKeys = true // 👈 new fields don't hurt old apps
    serializersModule = SerializersModule { polymorphic(Block::class) { defaultDeserializer { Unknown.serializer() } } }
}
val strict = Json
