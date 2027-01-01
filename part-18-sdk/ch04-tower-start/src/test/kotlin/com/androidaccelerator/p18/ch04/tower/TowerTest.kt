package com.androidaccelerator.p18.ch04.tower

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class TowerTest {
    private val shell = Shell(pinned = mapOf("net" to Version(5, 3), "json" to Version(1, 9)), offers = setOf("Session"))
    private val pay = Arrival("pay", needs = mapOf("net" to Version(5, 1)), asksFor = setOf("Session"))
    private val maps = Arrival("maps", needs = mapOf("net" to Version(5, 3), "json" to Version(1, 7)))
    private fun check(vararg arrivals: Arrival, shell: Shell = this.shell) = MyTower().check(shell, arrivals.toList())

    @Test
    fun `everybody lands safely`() = assertEquals(emptyList(), check(pay, maps).problems)

    @Test
    fun `the shell decides on the versions, and not the last one to arrive`() {
        assertEquals(Version(5, 3), check(maps, pay).versions["net"])
    }

    @Test
    fun `an SDK that needs something newer`() {
        val problem = check(pay.copy(needs = mapOf("net" to Version(5, 6)))).problems.single()
        assertContains(problem, "pay needs at least 5.6")
    }

    @Test
    fun `another major version, older or newer`() {
        assertContains(check(pay.copy(needs = mapOf("net" to Version(4, 9)))).problems.single(), "built for 4.9")
        assertContains(check(pay.copy(needs = mapOf("net" to Version(6, 0)))).problems.single(), "built for 6.0")
    }

    @Test
    fun `a library that the shell doesn't know`() {
        val clearance = check(pay.copy(needs = mapOf("qr" to Version(1, 0))), maps.copy(needs = mapOf("qr" to Version(1, 2))))
        assertEquals(Version(1, 2), clearance.versions["qr"]) // Like Gradle: the highest one.
        assertContains(clearance.problems.single(), "nobody has decided")
    }

    @Test
    fun `somebody has to open the door`() {
        assertContains(check(pay.copy(asksFor = setOf("Session", "Analytics"))).problems.single(), "nobody offers Analytics")
    }

    @Test
    fun `one SDK may help another one`() {
        val analytics = Arrival("analytics", needs = emptyMap(), offers = setOf("Analytics"))
        assertEquals(emptyList(), check(pay.copy(asksFor = setOf("Session", "Analytics")), analytics).problems)
    }

    @Test
    fun `two of them for the same thing`() {
        assertContains(check(pay.copy(offers = setOf("Session"))).problems.single(), "offered by pay and shell")
    }

    @Test
    fun `no snapshots in a release`() {
        assertEquals(1, check(pay.copy(snapshot = true)).problems.size)
        assertEquals(0, check(pay.copy(snapshot = true), shell = shell.copy(release = false)).problems.size)
    }
}
