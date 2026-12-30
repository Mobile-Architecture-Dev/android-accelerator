package com.androidaccelerator.p15

import android.content.Intent
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.androidaccelerator.p15.ch05.PageActivity
import org.junit.Assert.assertEquals
import org.junit.Test

class PageTest {
    @Test fun whoCanCallTheBridge() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val intent = Intent(instrumentation.targetContext, PageActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val page = instrumentation.startActivitySync(intent) as PageActivity
        repeat(100) { if (page.calls.size < 3) Thread.sleep(100) }
        Thread.sleep(500)
        Log.i("P15", "bridges: ${page.calls}")
        assertEquals(setOf("old: shop", "old: advertisement", "new: shop from https://shop.example.com"), page.calls.toSet())
        page.finish()
    }
}
