package com.androidaccelerator.p01.ch01

import com.androidaccelerator.p01.ch01.arena.PushNotification
import com.androidaccelerator.p01.ch01.arena.channel
import com.androidaccelerator.p01.ch01.s1_nullsafety.ApiClient
import com.androidaccelerator.p01.ch01.s1_nullsafety.CartScreen
import com.androidaccelerator.p01.ch01.s1_nullsafety.LegacyProfile
import com.androidaccelerator.p01.ch01.s1_nullsafety.Session
import com.androidaccelerator.p01.ch01.s1_nullsafety.UserDto
import com.androidaccelerator.p01.ch01.s1_nullsafety.openOrder
import com.androidaccelerator.p01.ch01.s1_nullsafety.show
import com.androidaccelerator.p01.ch01.s1_nullsafety.welcomeText
import com.androidaccelerator.p01.ch01.s2_classes.DeliverySpeed
import com.androidaccelerator.p01.ch01.s2_classes.Draft
import com.androidaccelerator.p01.ch01.s2_classes.Email
import com.androidaccelerator.p01.ch01.s3_functions.SignUpForm
import com.androidaccelerator.p01.ch01.s3_functions.averageOrZero
import com.androidaccelerator.p01.ch01.s3_functions.initials
import com.androidaccelerator.p01.ch01.s3_functions.validate
import com.androidaccelerator.p01.ch01.s4_scopefunctions.BuggyDraftViewModel
import com.androidaccelerator.p01.ch01.s4_scopefunctions.DraftStore
import com.androidaccelerator.p01.ch01.s4_scopefunctions.FixedDraftViewModel
import com.androidaccelerator.p01.ch01.s4_scopefunctions.Uploader
import com.androidaccelerator.p01.ch01.s5_sequences.OrderRow
import com.androidaccelerator.p01.ch01.s5_sequences.firstLargeIds
import com.androidaccelerator.p01.ch01.s5_sequences.firstLargeIdsLazy
import com.androidaccelerator.p01.ch01.s6_lazy.SettingsStore
import com.androidaccelerator.p01.ch01.s6_lazy.raceLazy
import com.androidaccelerator.p01.ch01.s7_equality.Cart
import com.androidaccelerator.p01.ch01.s7_equality.Tag
import com.androidaccelerator.p01.ch01.s7_equality.Thumbnail
import com.androidaccelerator.p01.ch01.s8_extensions.Card
import com.androidaccelerator.p01.ch01.s8_extensions.Circle
import com.androidaccelerator.p01.ch01.s8_extensions.Connection
import com.androidaccelerator.p01.ch01.s8_extensions.close
import com.androidaccelerator.p01.ch01.s8_extensions.describe
import com.androidaccelerator.p01.ch01.s8_extensions.label
import com.google.gson.Gson
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.asCoroutineDispatcher

/** Checks the outputs and crashes that chapter 1.1 promises. */
class ClaimsTest {
    @Test
    fun `1_1_1 null safety and its open doors`() {
        assertEquals("Please sign in", welcomeText(null))
        assertEquals("Welcome back, ana", welcomeText(Session("1", "ana@mail.test")))
        assertEquals("Welcome back, friend", welcomeText(Session("1", null)))
        assertEquals("Bearer t", ApiClient().apply { token = "t" }.authHeader())
        val e = assertFailsWith<IllegalArgumentException> { openOrder(null) }
        assertEquals("OrderScreen opened without an orderId", e.message)
        assertFailsWith<NullPointerException> { show(LegacyProfile()) }
        assertFailsWith<NullPointerException> { CartScreen() }
        val user = Gson().fromJson("""{"id":"7"}""", UserDto::class.java)
        assertEquals("UserDto(id=7, name=null)", user.toString())
        assertFailsWith<NullPointerException> { user.name.length }
    }

    @Test
    fun `1_1_2 classes`() {
        assertEquals(Draft("Hello").apply { wordCount = 10 }, Draft("Hello").apply { wordCount = 999 })
        assertFalse(DeliverySpeed.DRONE.canCarry(3))
        assertTrue(DeliverySpeed.EXPRESS.canCarry(30))
        assertNull(Email.parse("nope"))
        assertEquals("a@b.c", Email.parse(" a@b.c ")?.value)
    }

    @Test
    fun `1_1_3 functions`() {
        assertEquals("AL", " ada  lovelace king".initials())
        assertEquals(0.0, emptyList<Int>().averageOrZero())
        assertEquals(listOf("Email: can't be empty"), validate(SignUpForm("Ana", " ", "Oslo")))
    }

    @Test
    fun `1_1_4 let plus elvis runs both sides when the upload is queued`() {
        val drafts = object : DraftStore { override fun current() = "draft" }
        val queuedOffline = Uploader { null }
        assertEquals("empty", BuggyDraftViewModel(drafts, queuedOffline).apply { submit() }.screen)
        assertEquals("uploading", FixedDraftViewModel(drafts, queuedOffline).apply { submit() }.screen)
    }

    @Test
    fun `1_1_5 both versions return the same ids`() {
        val orders = List(1_000) { OrderRow("$it", it) }
        assertEquals(firstLargeIds(orders), firstLargeIdsLazy(orders))
        assertEquals(20, firstLargeIdsLazy(orders).size)
    }

    @Test
    fun `1_1_6 lazy modes under contention`() {
        val synchronized = raceLazy(LazyThreadSafetyMode.SYNCHRONIZED)
        assertEquals(1, synchronized.lambdaRuns)
        assertEquals(1, synchronized.distinctObjects)
        assertEquals(1, raceLazy(LazyThreadSafetyMode.PUBLICATION).distinctObjects)
        assertTrue(raceLazy(LazyThreadSafetyMode.NONE).lambdaRuns > 1)
    }

    @Test
    fun `1_1_6 a lazy that waits for the main thread deadlocks`() {
        val main = Executors.newSingleThreadExecutor { r -> Thread(r, "main-stand-in").apply { isDaemon = true } }
        val store = SettingsStore(main.asCoroutineDispatcher())
        val mainIsBusy = CountDownLatch(1)
        val finished = CountDownLatch(2)
        main.execute {
            mainIsBusy.await()
            store.theme
            finished.countDown()
        }
        val background = thread(isDaemon = true) {
            store.theme                              // takes the lock, then waits for "main"
            finished.countDown()
        }
        while (background.state != Thread.State.WAITING && background.state != Thread.State.TIMED_WAITING) Thread.sleep(5)
        mainIsBusy.countDown()
        assertFalse(finished.await(500, TimeUnit.MILLISECONDS), "expected a deadlock")
    }

    @Test
    fun `1_1_7 equality pitfalls`() {
        val a = Thumbnail(1, byteArrayOf(1, 2, 3))
        val b = Thumbnail(1, byteArrayOf(1, 2, 3))
        assertNotEquals(a, b)
        assertTrue(a.bytes.contentEquals(b.bytes))

        val tag = Tag("sale")
        val tags = hashSetOf(tag)
        tag.label = "clearance"
        assertFalse(tag in tags)
        assertEquals(tag, tags.first())

        val original = Cart("1", mutableListOf("tea"))
        val duplicate = original.copy(id = "2")
        duplicate.items += "mug"
        assertEquals(listOf("tea", "mug"), original.items)
        assertSame(original.items, duplicate.items)
    }

    @Test
    fun `1_1_7 the badge that never updates`() {
        val buggy = com.androidaccelerator.p01.ch01.s7_equality.buggy.CartViewModel()
        val before = buggy.state.value
        buggy.add("tea")
        assertSame(before, buggy.state.value)        // StateFlow kept the old object

        val fixed = com.androidaccelerator.p01.ch01.s7_equality.fixed.CartViewModel()
        fixed.add("tea")
        assertEquals(listOf("tea"), fixed.state.value.items)
    }

    @Test
    fun `1_1_8 extensions are chosen from the declared type`() {
        assertEquals("shape", describe(Circle()))
        assertEquals("circle", Circle().label())
        assertEquals("Card •••• 4242", Card("4242").label())
        assertEquals("member", Connection().close())
        assertEquals("extension: timeout", Connection().close("timeout"))
        val items = listOf(com.androidaccelerator.p01.ch01.arena.Notification(), PushNotification())
        assertEquals(listOf("general", "general"), items.map { it.channel() })
    }
}
