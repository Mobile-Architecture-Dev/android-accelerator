package com.androidaccelerator.p10.ch06

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class Settings(val darkMode: Boolean = false, val portions: Int = 2)

object SettingsSerializer : Serializer<Settings> {
    override val defaultValue = Settings()
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun readFrom(input: InputStream): Settings = try {
        json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Can't read the settings", e) // 👈 calls the handler below
    }

    override suspend fun writeTo(t: Settings, output: OutputStream) = output.write(Json.encodeToString(t).encodeToByteArray())
}

/** One per file and process. A second one throws an IllegalStateException. */
fun settingsStore(file: File, scope: CoroutineScope): DataStore<Settings> = DataStoreFactory.create(
    serializer = SettingsSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { Settings() },
    scope = scope,
    produceFile = { file },
)
