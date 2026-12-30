package com.androidaccelerator.p15

import android.content.pm.PackageManager
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.androidaccelerator.p15.ch02.Keys
import com.androidaccelerator.p15.ch02.Session
import com.androidaccelerator.p15.ch02.sessionStore
import java.io.File
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.system.measureNanoTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class KeysTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun log(text: String) = Log.i("P15", text)

    @Test fun nobodySeesTheKeyNotEvenUs() {
        val key = Keys.token()
        val level = Keys.info(key).securityLevel
        log("encoded=${key.encoded}, level=$level (${mapOf(KeyProperties.SECURITY_LEVEL_SOFTWARE to "software", KeyProperties.SECURITY_LEVEL_TRUSTED_ENVIRONMENT to "TEE", KeyProperties.SECURITY_LEVEL_STRONGBOX to "StrongBox")[level]})")
        assertNull(key.encoded)
    }

    @Test fun ourOwnNonceIsRefused() {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val e = assertThrows(GeneralSecurityException::class.java) { cipher.init(Cipher.ENCRYPT_MODE, Keys.token(), GCMParameterSpec(128, ByteArray(12))) }
        log("own nonce: $e")
    }

    @Test fun strongBoxIsn_tEverywhere() {
        val has = context.packageManager.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)
        log("StrongBox: $has")
        if (!has) assertThrows(StrongBoxUnavailableException::class.java) { Keys.token("strong", strongBox = true) }
    }

    @Test fun whatDoesItCost() {
        val software = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        fun micros(key: SecretKey, bytes: Int): Long {
            val data = ByteArray(bytes)
            return List(60) { measureNanoTime { Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key) }.doFinal(data) } / 1_000 }.drop(10).sorted()[25]
        }
        for (size in listOf(100, 100_000, 1_000_000)) log("$size bytes: keystore ${micros(Keys.token(), size)} us, in the process ${micros(software, size)} us")
    }

    @Test fun theSessionIsUnreadableOnDisk() = runBlocking {
        val file = File(context.filesDir, "datastore/session.bin").apply { delete() }
        val store = sessionStore(context)
        store.updateData { Session("refresh-123") }
        assertEquals("refresh-123", store.data.first().refreshToken)
        assertFalse("refresh" in file.readBytes().toString(Charsets.ISO_8859_1))
        log("session file: ${file.length()} bytes")
        assertTrue(file.length() > 0)
    }

    @Test fun aDamagedFileIsALogoutAndNotACrash() = runBlocking {
        val copy = object : android.content.ContextWrapper(context) {
            override fun getFilesDir() = File(context.filesDir, "damaged").apply { mkdirs() }
            override fun getApplicationContext() = this
        }
        File(copy.filesDir, "datastore").mkdirs()
        File(copy.filesDir, "datastore/session.bin").writeBytes(ByteArray(80) { it.toByte() })
        assertNull(sessionStore(copy).data.first().refreshToken)
    }
}
