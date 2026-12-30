package com.androidaccelerator.p10.ch01

import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.protobuf.ProtoNumber

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Quote(
    @ProtoNumber(1) val symbol: String,
    @ProtoNumber(2) val priceMinor: Long,
    @ProtoNumber(3) val updatedAt: Long,
)

fun gzip(bytes: ByteArray): ByteArray =
    ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(bytes) } }.toByteArray()

val quotes = List(200) { Quote("SYM$it", 10_000L + it * 37, 1_790_000_000_000 + it * 1_013) }

@OptIn(ExperimentalSerializationApi::class)
fun sizes(): Map<String, Int> {
    val json = Json.encodeToString(quotes).encodeToByteArray()
    val proto = ProtoBuf.encodeToByteArray(kotlinx.serialization.builtins.ListSerializer(Quote.serializer()), quotes)
    return mapOf("json" to json.size, "json+gzip" to gzip(json).size, "proto" to proto.size, "proto+gzip" to gzip(proto).size)
}
