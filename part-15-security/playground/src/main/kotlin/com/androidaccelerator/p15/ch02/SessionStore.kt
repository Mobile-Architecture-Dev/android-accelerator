package com.androidaccelerator.p15.ch02

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class Session(val refreshToken: String? = null)

private object SessionSerializer : Serializer<Session> {
    override val defaultValue = Session()
    override suspend fun readFrom(input: InputStream): Session = try {
        Json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) { throw CorruptionException("not a session", e) }
    override suspend fun writeTo(t: Session, output: OutputStream) = output.write(Json.encodeToString(t).encodeToByteArray())
}

/** Create it once per process (→ 10.6). */
fun sessionStore(context: Context): DataStore<Session> = DataStoreFactory.create(
    serializer = AeadSerializer(aead = aead(context), wrappedSerializer = SessionSerializer, associatedData = "session".encodeToByteArray()),
    // The key is gone, or the file was damaged: that's a logout, and not a crash.
    corruptionHandler = ReplaceFileCorruptionHandler { Session() },
    produceFile = { context.dataStoreFile("session.bin") },
)

/** Tink encrypts the file. The Keystore encrypts Tink's key. */
private fun aead(context: Context): Aead {
    AeadConfig.register()
    return AndroidKeysetManager.Builder()
        .withSharedPref(context, "session_keyset", "tink")
        .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM))
        .withMasterKeyUri("android-keystore://session_master")
        .build().keysetHandle
        .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
}
