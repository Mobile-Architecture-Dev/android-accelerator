package com.androidaccelerator.p13.ch01

import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The same shop, tested in two ways. And then somebody makes it faster. */
class FlowerShopTest {
    private val bouquet = mapOf("rose" to 3, "tulip" to 2)

    /** Asks: what's different in the world afterwards? */
    private fun testWithFakes(create: (Stock, Mailer) -> FlowerShop) {
        val stock = FakeStock("rose" to 5, "tulip" to 2)
        val mailer = FakeMailer()

        assertTrue(create(stock, mailer).order(bouquet, "ada@example.com"))

        assertEquals(2, stock.count("rose"))
        assertEquals(0, stock.count("tulip"))
        assertEquals(listOf("ada@example.com"), mailer.sent.map { it.first })
    }

    /** Asks: did it call the right functions? */
    private fun testWithMocks(create: (Stock, Mailer) -> FlowerShop) {
        val stock = mockk<Stock>()
        val mailer = mockk<Mailer>()
        every { stock.count("rose") } returns 5
        every { stock.count("tulip") } returns 2
        every { stock.take(any(), any()) } returns Unit
        every { mailer.send(any(), any()) } returns Unit

        assertTrue(create(stock, mailer).order(bouquet, "ada@example.com"))

        verify(exactly = 1) { stock.take("rose", any()) }
        verify(exactly = 1) { stock.take("tulip", any()) }
        verify(exactly = 1) { mailer.send("ada@example.com", any()) }
    }

    @Test fun `both are green at first`() {
        testWithFakes(::FirstShop)
        testWithMocks(::FirstShop)
    }

    @Test fun `it got faster, and only the mocks complain`() {
        testWithFakes(::FasterShop)
        val problem = assertFailsWith<Throwable> { testWithMocks(::FasterShop) }
        println("MOCK after a refactoring: ${problem.message?.lines()?.first()}")
    }

    @Test fun `it got a bug, and only the fakes complain`() {
        testWithMocks(::SloppyShop)
        val problem = assertFailsWith<AssertionError> { testWithFakes(::SloppyShop) }
        println("FAKE after a bug: ${problem.message}")
    }

    @Test fun `a dummy and a stub are enough for a no`() =
        assertFalse(FirstShop(TenOfEverything(), noMail).order(mapOf("rose" to 11), "ada@example.com"))

    @Test fun `a spy is the real thing with a notebook`() {
        val stock = spyk(FakeStock("rose" to 5))
        FirstShop(stock, FakeMailer()).order(mapOf("rose" to 1), "ada@example.com")
        assertEquals(4, stock.count("rose"))
        verify { stock.take("rose", 1) }
    }
}
