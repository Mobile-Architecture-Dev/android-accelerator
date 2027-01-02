package com.androidaccelerator.p22.ch06.gauntlet.pr14

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr14Test {
    @Test fun `only our own help pages`() {
        assertEquals(true, opensInApp("https://help.example.com/refund"))
        val strangers = listOf("http://help.example.com/", "https://evil.test/?from=help.example.com", "https://help.example.com.evil.test/", "not a url")
        assertEquals(emptyList<String>(), strangers.filter(::opensInApp))
    }
}
