package com.androidaccelerator.p18.ch01.shelter

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ShelterTest {
    private val house = House(today = LocalDate.of(2027, 1, 1))
    private val nice = Candidate("nice", mapOf("nice" to "MIT"), lastRelease = LocalDate.of(2026, 11, 1), maintainers = 4)
    private fun visit(candidate: Candidate) = MyShelter().visit(candidate, house)

    @Test
    fun `a healthy one is welcome`() = assertEquals(Verdict.Welcome, visit(nice))

    @Test
    fun `the license of a stowaway counts too`() {
        val verdict = assertIs<Verdict.No>(visit(nice.copy(licenses = mapOf("nice" to "MIT", "helper" to "GPL-3.0"))))
        assertContains(verdict.reasons.single(), "helper")
    }

    @Test
    fun `no license means no`() {
        assertIs<Verdict.No>(visit(nice.copy(licenses = mapOf("nice" to "MIT", "snippet" to "none"))))
    }

    @Test
    fun `finished isn't the same as dead`() {
        val verdict = assertIs<Verdict.OnlyIf>(visit(nice.copy(lastRelease = LocalDate.of(2024, 3, 1))))
        assertContains(verdict.conditions.single(), "2024-03-01")
    }

    @Test
    fun `a hole and nobody at home`() {
        assertIs<Verdict.No>(visit(nice.copy(lastRelease = LocalDate.of(2024, 3, 1), openSecurityHoles = 1)))
        assertIs<Verdict.OnlyIf>(visit(nice.copy(openSecurityHoles = 1))) // Somebody is at home, so a fix will come.
    }

    @Test
    fun `it has to run on our oldest phone`() {
        assertIs<Verdict.No>(visit(nice.copy(minSdk = 29)))
        assertEquals(Verdict.Welcome, visit(nice.copy(minSdk = 26)))
    }

    @Test
    fun `what it weighs, and what it asks for`() {
        val verdict = assertIs<Verdict.OnlyIf>(visit(nice.copy(addedKilobytes = 900, permissions = setOf("READ_PHONE_STATE", "AD_ID"), startsItself = true)))
        assertEquals(4, verdict.conditions.size)
        assertContains(verdict.conditions[0], "900 KB")
        assertContains(verdict.conditions[1], "AD_ID") // In a fixed order, so that two reports can be compared.
    }

    @Test
    fun `a single maintainer isn't a reason to say no`() {
        assertIs<Verdict.OnlyIf>(visit(nice.copy(maintainers = 1)))
    }

    @Test
    fun `all reasons at once`() {
        val verdict = assertIs<Verdict.No>(visit(nice.copy(licenses = mapOf("nice" to "GPL-3.0"), minSdk = 31, maintainers = 1)))
        assertEquals(2, verdict.reasons.size)
    }
}
