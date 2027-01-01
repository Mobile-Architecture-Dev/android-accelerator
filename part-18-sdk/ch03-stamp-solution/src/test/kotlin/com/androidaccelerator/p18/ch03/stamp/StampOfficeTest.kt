package com.androidaccelerator.p18.ch03.stamp

import com.androidaccelerator.p18.ch03.stamp.Deprecation.ERROR
import com.androidaccelerator.p18.ch03.stamp.Deprecation.HIDDEN
import com.androidaccelerator.p18.ch03.stamp.Deprecation.WARNING
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class StampOfficeTest {
    private val last = Version(2, 3, 1)
    private val pay = Api("pay(Int)Receipt")
    private val refund = Api("refund(Int)Receipt")
    private fun stamp(old: Set<Api>, new: Set<Api>, from: Version = last) = MyStampOffice().stamp(from, Edition(old), Edition(new))

    @Test
    fun `the same API is a patch`() = assertEquals(Version(2, 3, 2), stamp(setOf(pay), setOf(pay)).version)

    @Test
    fun `something new is a minor version, and the patch starts again`() {
        val stamped = stamp(setOf(pay), setOf(pay, refund))
        assertEquals(Version(2, 4, 0), stamped.version)
        assertEquals(listOf("added: refund(Int)Receipt"), stamped.changelog)
    }

    @Test
    fun `something missing is a major version`() {
        val stamped = stamp(setOf(pay, refund.copy(deprecation = HIDDEN)), setOf(pay))
        assertEquals(Version(3, 0, 0), stamped.version)
        assertEquals(emptyList(), stamped.objections)
    }

    @Test
    fun `another type is a removal and an addition`() {
        val stamped = stamp(setOf(pay), setOf(Api("pay(Long)Receipt")))
        assertEquals(Version(3, 0, 0), stamped.version)
        assertEquals(listOf("removed: pay(Int)Receipt", "added: pay(Long)Receipt"), stamped.changelog) // The worst one first.
    }

    @Test
    fun `nobody disappears without a warning`() {
        assertContains(stamp(setOf(pay, refund), setOf(pay)).objections.single(), "never announced")
        assertContains(stamp(setOf(pay, refund.copy(deprecation = WARNING)), setOf(pay)).objections.single(), "never announced")
    }

    @Test
    fun `a deprecation is a minor version`() {
        val stamped = stamp(setOf(pay, refund), setOf(pay, refund.copy(deprecation = WARNING)))
        assertEquals(Version(2, 4, 0), stamped.version)
        assertEquals(listOf("deprecated (WARNING): refund(Int)Receipt"), stamped.changelog)
    }

    @Test
    fun `one step after the other`() {
        assertEquals(emptyList(), stamp(setOf(refund.copy(deprecation = WARNING)), setOf(refund.copy(deprecation = ERROR))).objections)
        assertContains(stamp(setOf(refund), setOf(refund.copy(deprecation = HIDDEN))).objections.single(), "one step")
    }

    @Test
    fun `before 1,0, a break is a minor version`() {
        assertEquals(Version(0, 5, 0), stamp(setOf(pay, refund.copy(deprecation = ERROR)), setOf(pay), from = Version(0, 4, 2)).version)
    }

    @Test
    fun `a higher minSdk is never a patch`() {
        val stamped = MyStampOffice().stamp(last, Edition(setOf(pay), minSdk = 23), Edition(setOf(pay), minSdk = 26))
        assertEquals(Version(2, 4, 0), stamped.version)
        assertContains(stamped.changelog.single(), "26")
    }
}
