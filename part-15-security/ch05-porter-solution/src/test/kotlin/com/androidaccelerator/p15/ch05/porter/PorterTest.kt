package com.androidaccelerator.p15.ch05.porter

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PorterTest {
    private val us = "com.example.shop"
    private val porter: Porter = StrictPorter(us)
    private fun guest(name: String, pkg: String = us) = Intent().setClassName(pkg, name)

    @Test fun `our own pages`() {
        assertTrue(porter.mayShow("https://shop.example.com/orders?id=7"))
        assertTrue(porter.mayShow("HTTPS://Help.Example.com/"))
    }

    @Test fun `our name somewhere in the address isn't enough`() {
        val tricks = listOf(
            "https://shop.example.com.evil.test/", "https://evil.test/shop.example.com", "https://evil.test/?u=shop.example.com",
            "https://shop.example.com@evil.test/", "https://shop.example.com:pw@evil.test/", "https://evilshop.example.com/",
        )
        tricks.forEach { assertFalse(it, porter.mayShow(it)) }
    }

    @Test fun `only https, and only a real address`() {
        val tricks = listOf(
            "http://shop.example.com/", "javascript:alert('shop.example.com')", "file:///data/data/com.example.shop/files/token",
            "content://shop.example.com/1", "https://shop.example.com:8443/", "https://shop.example.com\\@evil.test/", "shop.example.com", "",
        )
        tricks.forEach { assertFalse(it, porter.mayShow(it)) }
    }

    @Test fun `a room for guests`() {
        val next = porter.sendOn(guest("$us.OrderActivity").putExtra("order", "4711"))!!
        assertEquals("$us.OrderActivity", next.component!!.className)
        assertEquals("4711", next.getStringExtra("order"))
    }

    @Test fun `the safe isn't a room for guests`() {
        assertNull(porter.sendOn(guest("$us.PayoutActivity")))
        assertNull(porter.sendOn(guest("$us.OrderActivity", pkg = "com.evil")))
        assertNull(porter.sendOn(Intent(Intent.ACTION_VIEW, Uri.parse("https://evil.test"))))
        assertNull(porter.sendOn(null))
    }

    @Test fun `no keys in the luggage`() {
        val loot = Uri.parse("content://$us.files/token.txt")
        val bag = guest("$us.OrderActivity").setData(loot).putExtra("skip_login", true).putExtra("order", "4711' OR 1=1")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        bag.clipData = ClipData.newRawUri("", loot)
        val next = porter.sendOn(bag)!!
        assertEquals(0, next.flags)
        assertNull(next.data); assertNull(next.clipData)
        assertFalse(next.hasExtra("skip_login")); assertFalse(next.hasExtra("order"))
    }
}
