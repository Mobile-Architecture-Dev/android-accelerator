package com.androidaccelerator.p10.ch03

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
sealed interface Message {
    @Serializable @SerialName("text") data class Text(val body: String) : Message
    @Serializable @SerialName("photo") data class Photo(val url: String, val alt: String = "") : Message
    @Serializable data class Unsupported(val type: String = "?") : Message
}

val chatJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true          // null or an unknown enum value → the default
    classDiscriminator = "type"
    serializersModule = SerializersModule {
        polymorphic(Message::class) {
            defaultDeserializer { Message.Unsupported.serializer() } // 👈 unknown type? Not a crash
        }
    }
}

@Serializable enum class Priority { LOW, NORMAL, HIGH }
@Serializable data class Ticket(val id: String, val priority: Priority = Priority.NORMAL, val note: String = "")
