package com.androidaccelerator.p15.ch02.vault

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VaultTest {
    private val keys = KeyRing()
    private val vault: Vault = SealedVault(keys)

    @Test fun `what goes in comes out`() =
        assertEquals("refresh-123", vault.open(vault.lock("refresh-123", "ada"), "ada"))

    @Test fun `the same secret never looks the same twice`() {
        val boxes = List(100) { vault.lock("refresh-123", "ada").toList() }
        assertEquals(100, boxes.toSet().size)
    }

    @Test fun `every single changed byte breaks the seal`() {
        val box = vault.lock("refresh-123", "ada")
        for (i in box.indices) {
            val changed = box.copyOf().also { it[i] = (it[i] + 1).toByte() }
            assertNull(vault.open(changed, "ada"), "byte $i")
        }
    }

    @Test fun `Ada's box doesn't open for Bob`() =
        assertNull(vault.open(vault.lock("refresh-123", "ada"), "bob"))

    @Test fun `rubbish is no reason to crash`() {
        for (size in 0..64) assertNull(vault.open(ByteArray(size), "ada"), "$size bytes")
    }

    @Test fun `a new key doesn't lock out old boxes`() {
        val old = vault.lock("refresh-123", "ada")
        assertFalse(vault.isOld(old))
        keys.rotate()
        assertEquals("refresh-123", vault.open(old, "ada"))
        assertTrue(vault.isOld(old))
        assertFalse(vault.isOld(vault.lock("refresh-123", "ada")))
    }

    @Test fun `a forgotten key means log in again`() {
        val old = vault.lock("refresh-123", "ada")
        keys.rotate(); keys.forget(1)
        assertNull(vault.open(old, "ada"))
    }
}
