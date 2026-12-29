package com.androidaccelerator.p04.ch02.steps

import android.content.res.Configuration
import android.os.Bundle
import android.os.Parcel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThreeStepsTest {
    private var controller: ActivityController<OrderActivity> = Robolectric.buildActivity(OrderActivity::class.java).setup()
    private val model get() = controller.get().model
    private val shop get() = controller.get().application as ShopApp

    /** Rebuilds the screen like the system does: a new activity and a new ViewModel. Only the parcel is left. */
    private fun dieAndReturn(): Int {
        val state = Bundle()
        controller.pause().stop().saveInstanceState(state)
        val parcel = Parcel.obtain().apply { writeBundle(state) }
        val size = parcel.dataSize()
        parcel.setDataPosition(0)
        controller = Robolectric.buildActivity(OrderActivity::class.java).setup(parcel.readBundle(javaClass.classLoader))
        return size
    }

    private fun fillIn() { model.setName("Mina"); model.next(); model.setAddress("Harbor Street 7"); model.next(); model.setMessage("Enjoy!") }

    @Test fun `a rotation and dark mode change nothing`() {
        fillIn(); val before = model
        controller.configurationChange(Configuration(RuntimeEnvironment.getApplication().resources.configuration).apply {
            orientation = Configuration.ORIENTATION_LANDSCAPE; uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
        })
        assertEquals(before, model)
        assertEquals(listOf(Step.GIFT, "Mina", "Harbor Street 7", "Enjoy!"), listOf(model.step.value, model.name.value, model.address.value, model.message.value))
    }

    @Test fun `part A - step, name and address survive process death`() {
        fillIn(); dieAndReturn()
        assertEquals(listOf(Step.GIFT, "Mina", "Harbor Street 7"), listOf(model.step.value, model.name.value, model.address.value))
    }

    @Test fun `part B - the message survives, but not in the saved state`() {
        fillIn(); model.setMessage("x".repeat(300_000))
        assertTrue("the saved state is too large", dieAndReturn() < 50_000)
        assertEquals(300_000, model.message.value.length)
    }

    @Test fun `part C - an order that was sent before the end is not sent twice`() {
        fillIn(); val key = model.orderKey
        shop.server.place(key, "Mina", "Harbor Street 7")        // it has arrived, but the process died before the answer
        dieAndReturn(); model.next()
        assertEquals(key, model.orderKey)
        assertEquals(1, shop.server.orders.size)
        assertEquals(Step.DONE, model.step.value)
    }

    @Test fun `a new screen starts empty`() {
        fillIn(); controller.pause().stop().destroy()
        controller = Robolectric.buildActivity(OrderActivity::class.java).setup()
        assertEquals(listOf(Step.NAME, "", ""), listOf(model.step.value, model.name.value, model.message.value))
    }
}
