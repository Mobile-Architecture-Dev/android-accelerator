package com.androidaccelerator.p03.ch01.tree

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BuildingTest {
    private val building by lazy { Building(parse(javaClass.getResource("/android17.txt")!!.readText())) }
    private fun named(name: String) = building.processes.single { it.name == name }

    @Test fun `step 1 - every line becomes a process`() {
        assertEquals(31, building.processes.size)
        assertEquals(AndroidProcess("system", 652, 434, "system_server"), named("system_server"))
    }

    @Test fun `step 2 - an app comes from Zygote, and Zygote comes from init`() {
        assertEquals(listOf("zygote64", "init"), building.ancestors(named("com.android.chrome").pid).map { it.name })
        assertEquals(emptyList(), building.ancestors(1))
    }

    @Test fun `step 3 - every process has a floor`() {
        fun floor(name: String) = building.floor(named(name))
        assertEquals(Floor.KERNEL, floor("[kworker/0:0-virtio_vsock]"))
        assertEquals(Floor.HAL, floor("android.hardware.wifi-service"))
        assertEquals(Floor.NATIVE, floor("surfaceflinger"))
        assertEquals(Floor.ZYGOTE, floor("zygote64"))
        assertEquals(Floor.SYSTEM_SERVER, floor("system_server"))
        assertEquals(Floor.APP, floor("com.google.android.apps.nexuslauncher"))
        assertEquals(Floor.APP, floor("com.android.settings"))       // runs as "system", but it's an app
    }

    @Test fun `step 4 - what dies with Zygote`() {
        val victims = building.diesWith("zygote64")
        assertTrue("system_server" in victims)
        assertTrue(victims.any { "sandboxed_process" in it })        // a grandchild
        assertFalse("surfaceflinger" in victims)
        assertEquals(9, victims.size)
    }
}
