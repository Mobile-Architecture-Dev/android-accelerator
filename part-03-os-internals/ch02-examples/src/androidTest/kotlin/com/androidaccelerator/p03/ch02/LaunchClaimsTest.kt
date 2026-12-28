package com.androidaccelerator.p03.ch02

import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ProviderInfo
import android.os.IBinder
import android.os.Parcel
import android.os.Process
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit.SECONDS
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaunchClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun say(text: String) { Log.i("CLAIM", text) }

    @Test fun the_order_of_a_launch() {
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Thread.sleep(500); instrumentation.waitForIdleSync(); activity.finish()
        assertEquals(listOf(
            "Application constructor", "Application.attachBaseContext",
            "FirstProvider.onCreate", "SecondProvider.onCreate", "Application.onCreate",
            "Activity constructor", "Activity.onCreate", "Activity.onStart", "Activity.onResume", "first frame",
        ), Launch.steps.toList())
    }

    private fun ask(service: Class<*>): String {
        val answer = CompletableFuture<String>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                val data = Parcel.obtain(); val reply = Parcel.obtain()
                binder.transact(IBinder.FIRST_CALL_TRANSACTION, data, reply, 0); answer.complete(reply.readString())
            }
            override fun onServiceDisconnected(name: ComponentName) = Unit
        }
        assertTrue(context.bindService(Intent(context, service), connection, Context.BIND_AUTO_CREATE))
        return answer.get(10, SECONDS).also { context.unbindService(connection) }
    }

    @Test fun every_process_has_the_same_parent() {
        say("me: ${WhoAmI.report()}")
        val (parent, uid) = ask(OtherService::class.java).split(" ")
        assertEquals(WhoAmI.parent(), parent.toInt()); assertEquals(Process.myUid(), uid.toInt())
    }

    @Test fun a_second_process_runs_application_onCreate_but_not_the_providers() {
        val steps = ask(OtherService::class.java); say("other process: $steps")
        assertTrue("Application.onCreate" in steps); assertFalse("Provider" in steps)
    }

    @Test fun an_isolated_process_gets_a_uid_of_its_own() {
        val answer = ask(IsolatedService::class.java); say("isolated: $answer")
        assertNotEquals(Process.myUid(), answer.split(" ")[1].toInt())
    }

    @Test fun framework_classes_come_from_the_boot_image() {
        assertEquals("java.lang.BootClassLoader", android.widget.TextView::class.java.classLoader!!.javaClass.name)
        assertEquals("dalvik.system.PathClassLoader", MainActivity::class.java.classLoader!!.javaClass.name)
    }

    @Test fun most_memory_is_shared_with_zygote() {
        val lines = File("/proc/self/smaps_rollup").readLines().drop(1).associate { it.substringBefore(":") to it.filter(Char::isDigit) }
        say("memory in kB: " + listOf("Rss", "Pss", "Shared_Clean", "Shared_Dirty", "Private_Clean", "Private_Dirty").map { "$it=${lines[it]}" })
        assertTrue(lines["Shared_Dirty"]!!.toInt() > 0)              // pages Zygote wrote, and we never changed
    }

    private fun start(app: android.app.Application, provider: EmptyProvider) = provider.attachInfo(
        object : ContextWrapper(context) { override fun getApplicationContext() = app }, ProviderInfo())

    @Test fun a_provider_cant_use_what_application_onCreate_prepares() {
        assertThrows(UninitializedPropertyAccessException::class.java) {
            start(com.androidaccelerator.p03.ch02.buggy.ShopApp(), com.androidaccelerator.p03.ch02.buggy.OrdersProvider())
        }
        start(com.androidaccelerator.p03.ch02.fixed.ShopApp(), com.androidaccelerator.p03.ch02.fixed.OrdersProvider())
    }
}
