package com.androidaccelerator.p03.ch08.doorman

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.concurrent.Executors

private const val ME = 10_001
private const val CAFE = 10_002
private const val FAKE_CAFE = 10_003
private const val STRANGER = 10_004

/** Like Android: the caller is remembered per thread. On all other threads, it's our own app. */
private class TestBuilding : Building {
    private val caller = ThreadLocal<Int>()
    fun <T> callFrom(uid: Int, block: () -> T): T { caller.set(uid); try { return block() } finally { caller.remove() } }

    override val myUid = ME
    override fun callingUid() = caller.get() ?: ME
    override fun packagesOf(uid: Int) = when (uid) {
        CAFE -> listOf("com.cafe.helper", "com.cafe.app")      // two apps can share a UID
        FAKE_CAFE -> listOf("com.cafe.app")
        else -> emptyList()
    }
    override fun isSignedWith(packageName: String, sha256: String) = callingUid() == CAFE && packageName == "com.cafe.app" && sha256 == "c0ffee"
    override fun clearCallingIdentity() = callingUid().toLong().also { caller.set(ME) }
    override fun restoreCallingIdentity(token: Long) = caller.set(token.toInt())
}

class DoormanTest {
    private val building = TestBuilding()
    private val doorman = Doorman(building, friends = mapOf("com.cafe.app" to "c0ffee"))

    @Test fun partA_our_own_app_and_friends_come_in() {
        assertEquals(ME, doorman.check())
        assertEquals(CAFE, building.callFrom(CAFE) { doorman.check() })
    }

    @Test fun partA_strangers_stay_outside() { assertThrows(SecurityException::class.java) { building.callFrom(STRANGER) { doorman.check() } } }

    @Test fun partA_the_right_name_with_the_wrong_certificate_is_not_enough() {
        assertThrows(SecurityException::class.java) { building.callFrom(FAKE_CAFE) { doorman.check() } }
    }

    @Test fun partB_the_check_happens_before_the_thread_changes() {
        val worker = Executors.newSingleThreadExecutor()
        val card = LoyaltyCard(doorman, worker) { 1200 }
        try {
            assertEquals(1200, building.callFrom(CAFE) { card.points() })
            assertThrows(SecurityException::class.java) { building.callFrom(STRANGER) { card.points() } }
        } finally { worker.shutdown() }
    }

    @Test fun partC_our_own_rights_only_inside_the_block() = building.callFrom(CAFE) {
        assertEquals(ME, doorman.asMyself { building.callingUid() })
        assertEquals(CAFE, building.callingUid())
    }

    @Test fun partC_also_after_an_exception() = building.callFrom(CAFE) {
        assertThrows(IllegalStateException::class.java) { doorman.asMyself { assertEquals(ME, building.callingUid()); error("no network") } }
        assertEquals(CAFE, building.callingUid())
    }
}
