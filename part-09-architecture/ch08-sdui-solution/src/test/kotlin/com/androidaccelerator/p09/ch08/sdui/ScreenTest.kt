package com.androidaccelerator.p09.ch08.sdui

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenTest {
    private val lost = mutableListOf<String>()
    private fun page(vararg blocks: String, schema: Int = 1) = """{"schema":$schema,"blocks":[${blocks.joinToString(",")}]}"""
    private fun read(vararg blocks: String) = PageReader(lost::add).read(page(*blocks))!!
    private val hi = """{"type":"headline","text":"Hi"}"""

    @Test fun `1 reads what it knows`() =
        assertEquals(listOf(Headline("Hi"), Offer("Lamp", 4900, "shop://lamp")), read(hi, """{"type":"offer","title":"Lamp","cents":4900,"open":"shop://lamp"}"""))

    @Test fun `2 new fields don't hurt`() = assertEquals(listOf<Block>(Headline("Hi")), read("""{"type":"headline","text":"Hi","mood":"sunny"}"""))

    @Test fun `3 leaves out what it doesn't know, and says so`() {
        assertEquals(listOf<Block>(Headline("Hi")), read("""{"type":"carousel"}""", hi)); assertEquals(listOf("unknown: carousel"), lost)
    }

    @Test fun `4 or takes the fallback that the server has sent along`() {
        val new = """{"type":"carousel","fallback":{"type":"wheel","fallback":{"type":"headline","text":"3 offers"}}}"""
        assertEquals(listOf<Block>(Headline("3 offers")), read(new))
    }

    @Test fun `5 a broken block doesn't break the page`() {
        assertEquals(listOf<Block>(Headline("Hi")), read("""{"type":"offer","title":"Lamp"}""", hi)); assertEquals(listOf("broken: offer"), lost)
    }

    @Test fun `6 the server can't send us everywhere`() {
        val bad = """{"type":"offer","title":"Win!","cents":0,"open":"https://evil.example"}"""
        assertEquals(listOf<Block>(Headline("Hi")), read(bad, hi)); assertEquals(listOf("forbidden: https://evil.example"), lost)
    }

    @Test fun `7 a page for later app versions isn't for us`() {
        assertEquals(null, PageReader(lost::add).read(page(hi, schema = 2))); assertEquals(listOf("schema 2"), lost)
        assertEquals(null, PageReader(lost::add).read("<html>Sign in to the hotel wifi</html>"))
    }

    @Test fun `8 server, then last good one, then the built in one`() {
        var answer: () -> String = { throw IOException() }
        val home = ScreenSource({ answer() }, builtIn = page("""{"type":"headline","text":"Welcome"}"""), PageReader(lost::add))
        assertEquals(listOf<Block>(Headline("Welcome")), home.load())
        answer = { page(hi) }; assertEquals(listOf<Block>(Headline("Hi")), home.load())
        answer = { "garbage" }; assertEquals(listOf<Block>(Headline("Hi")), home.load())
    }

    @Test fun `9 an empty page isn't a good page`() {
        val home = ScreenSource({ page("""{"type":"carousel"}""") }, builtIn = page(hi), PageReader(lost::add))
        assertEquals(listOf<Block>(Headline("Hi")), home.load())
    }
}
