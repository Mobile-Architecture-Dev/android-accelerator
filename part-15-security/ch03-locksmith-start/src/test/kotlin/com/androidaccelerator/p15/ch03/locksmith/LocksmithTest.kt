package com.androidaccelerator.p15.ch03.locksmith

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocksmithTest {
    private val smith: Locksmith = CarefulLocksmith()
    private val today = Chain(0, listOf("leaf-A", "middle-1", "root"))
    private val planned = Chain(100, listOf("leaf-B", "middle-1", "root"))
    private val panic = Chain(100, listOf("leaf-C", "middle-9", "other-root"))

    @Test fun `any key in the chain will do`() {
        assertTrue(smith.opens(Release(1, 0, setOf("middle-1")), today, 5))
        assertFalse(smith.opens(Release(1, 0, setOf("leaf-X")), today, 5))
    }

    @Test fun `no pins, no problem`() = assertTrue(smith.opens(Release(1, 0, emptySet()), today, 5))

    @Test fun `after the expiration day, the door is open again`() {
        val release = Release(1, 0, setOf("leaf-A"), expiresDay = 120)
        assertFalse(smith.opens(release, planned, 119))
        assertTrue(smith.opens(release, planned, 120))
    }

    @Test fun `a new certificate locks out everybody who hasn't updated`() {
        val releases = listOf(Release(1, 0, setOf("leaf-A")), Release(2, 90, setOf("leaf-A", "leaf-B")))
        val installed = listOf(Installed(95, 1, 60), Installed(95, 2, 40), Installed(100, 1, 35), Installed(100, 2, 65), Installed(200, 1, 8), Installed(200, 2, 92))
        assertEquals(listOf(Lockout(100, 1, 35), Lockout(200, 1, 8)), smith.lockouts(releases, listOf(today, planned), installed))
    }

    @Test fun `with a backup from the start, nobody notices`() {
        val release = Release(1, 0, setOf("leaf-A", "leaf-B"))
        assertEquals(emptyList(), smith.lockouts(listOf(release), listOf(today, planned), listOf(Installed(100, 1, 100))))
    }

    @Test fun `a backup that nobody expected to need`() {
        val release = Release(1, 0, setOf("leaf-A", "leaf-B"), expiresDay = 180)
        val installed = listOf(Installed(100, 1, 100), Installed(180, 1, 100))
        assertEquals(listOf(Lockout(100, 1, 100)), smith.lockouts(listOf(release), listOf(today, panic), installed))
    }

    @Test fun `the locksmith complains before the release`() {
        assertEquals(emptyList(), smith.complaints(Release(1, 0, setOf("leaf-A", "leaf-B"), expiresDay = 180), today))
        assertEquals(2, smith.complaints(Release(1, 0, setOf("leaf-A", "root")), today).size) // two pins, but no backup
        assertTrue(smith.complaints(Release(1, 0, setOf("typo", "leaf-B"), expiresDay = 180), today).single().startsWith("matches nothing"))
    }
}
