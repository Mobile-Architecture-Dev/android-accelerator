package com.androidaccelerator.p04.ch03

import android.app.Activity
import android.app.PendingIntent
import android.app.PendingIntent.*
import android.app.TaskStackBuilder
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.Intent.*
import android.net.Uri
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext

    private inline fun <reified T : Activity> intent(flags: Int = 0) = Intent(context, T::class.java).addFlags(flags)
    private fun settle() { var seen = -1; while (seen != Tasks.events.size) { seen = Tasks.events.size; Thread.sleep(500) } }

    /** Starts something from the newest screen, as a tap in the app would. */
    private fun from(screen: Screen = Tasks.living().last(), intent: Intent): String {
        Tasks.events.clear(); instrumentation.runOnMainSync { screen.startActivity(intent) }; settle()
        return Tasks.picture().also { Log.i("CLAIM", "$it   ${Tasks.events}") }
    }
    /** Starts something from outside, as a notification does. */
    private fun outside(intent: Intent): String { Tasks.events.clear(); context.startActivity(intent.addFlags(FLAG_ACTIVITY_NEW_TASK)); settle(); return Tasks.picture().also { Log.i("CLAIM", "outside: $it   ${Tasks.events}") } }

    @Before fun home() { Tasks.reset(); outside(intent<HomeScreen>()) }
    @After fun close() { instrumentation.runOnMainSync { Tasks.living().forEach { it.finishAndRemoveTask(); it.finish() } }; settle() }

    @Test fun standard_makes_a_new_one_each_time() {
        from(intent = intent<ArticleScreen>())
        assertEquals("[Home#1, Article#2, Article#3]", from(intent = intent<ArticleScreen>()))
    }

    @Test fun singleTop_only_looks_at_the_top() {
        from(intent = intent<TopScreen>())
        assertEquals("[Home#1, Top#2]", from(intent = intent<TopScreen>())); assertEquals(listOf("Top#2 onNewIntent"), Tasks.events)
        from(intent = intent<ArticleScreen>())
        assertEquals("[Home#1, Top#2, Article#3, Top#4]", from(intent = intent<TopScreen>()))
    }

    @Test fun singleTask_without_an_affinity_stays_in_the_task_and_clears_what_is_above() {
        assertEquals("[Home#1, Task#2]", from(intent = intent<TaskScreen>()))
        from(intent = intent<ArticleScreen>())
        assertEquals("[Home#1, Task#2]", from(intent = intent<TaskScreen>()))
        assertTrue("Task#2 onNewIntent" in Tasks.events && "Article#3 onDestroy" in Tasks.events)
    }

    @Test fun singleTask_with_its_own_affinity_gets_its_own_task() {
        assertEquals("[Home#1] [OwnTask#2]", from(intent = intent<OwnTaskScreen>()))
        assertEquals("[Home#1] [OwnTask#2, Article#3]", from(intent = intent<ArticleScreen>()))
    }

    @Test fun singleInstance_shares_its_task_with_nobody() {
        assertEquals("[Home#1] [Instance#2]", from(intent = intent<InstanceScreen>()))
        assertEquals("[Home#1, Article#3] [Instance#2]", from(intent = intent<ArticleScreen>()))
        assertEquals("[Home#1, Article#3] [Instance#2]", from(intent = intent<InstanceScreen>()))
    }

    @Test fun singleInstancePerTask_is_always_the_root() {
        assertEquals("[Home#1] [PerTask#2]", from(intent = intent<PerTaskScreen>()))
        assertEquals("[Home#1] [PerTask#2, Article#3]", from(intent = intent<ArticleScreen>()))
        assertEquals("[Home#1] [PerTask#2]", from(intent = intent<PerTaskScreen>()))
        assertEquals("[Home#1] [PerTask#2] [PerTask#4]", from(intent = intent<PerTaskScreen>(FLAG_ACTIVITY_NEW_DOCUMENT or FLAG_ACTIVITY_MULTIPLE_TASK)))
    }

    @Test fun new_task_looks_for_the_affinity_first() {
        assertEquals("[Home#1, Article#2]", from(intent = intent<ArticleScreen>(FLAG_ACTIVITY_NEW_TASK)))
        assertEquals("[Home#1, Article#2, Guest#3]", from(intent = intent<GuestScreen>()))
        assertEquals("[Home#1, Article#2, Guest#3] [Guest#4]", from(intent = intent<GuestScreen>(FLAG_ACTIVITY_NEW_TASK)))
    }

    @Test fun a_notification_tap_opens_a_duplicate() {
        from(intent = intent<ArticleScreen>())
        assertEquals("[Home#1, Article#2, Article#3]", outside(intent<ArticleScreen>()))
        assertEquals("[Home#1, Article#2, Article#3]", outside(intent<ArticleScreen>(FLAG_ACTIVITY_SINGLE_TOP)))
    }

    @Test fun clear_top_alone_rebuilds_a_standard_screen() {
        from(intent = intent<ArticleScreen>()); from(intent = intent<TopScreen>())
        assertEquals("[Home#1, Article#4]", from(intent = intent<ArticleScreen>(FLAG_ACTIVITY_CLEAR_TOP)))
        from(intent = intent<TopScreen>())
        assertEquals("[Home#1, Article#4]", from(intent = intent<ArticleScreen>(FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_SINGLE_TOP)))
        assertTrue("Article#4 onNewIntent" in Tasks.events)
    }

    @Test fun clear_task_starts_from_scratch() {
        from(intent = intent<ArticleScreen>())
        assertEquals("[Top#3]", from(intent = intent<TopScreen>(FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK)))
    }

    @Test fun no_history_leaves_as_soon_as_the_next_one_comes() {
        from(intent = intent<ArticleScreen>(FLAG_ACTIVITY_NO_HISTORY))
        assertEquals("[Home#1, Top#3]", from(intent = intent<TopScreen>()))
    }

    @Test fun a_synthetic_back_stack_replaces_the_task() {
        from(intent = intent<TopScreen>()); Tasks.events.clear()
        val stack = TaskStackBuilder.create(context).addNextIntentWithParentStack(intent<ArticleScreen>())
        assertEquals(2, stack.intentCount)
        Log.i("CLAIM", "flags of the first intent: ${Integer.toHexString(stack.intents[0].flags)}")
        stack.startActivities(); settle()
        Log.i("CLAIM", "synthetic: ${Tasks.picture()} ${Tasks.events}")
        // Home is only a record in system_server, until the user goes back to it.
        assertEquals(listOf("Article"), Tasks.living().map { it.label.substringBefore('#') })
        instrumentation.runOnMainSync { Tasks.living().last().finish() }; settle()
        assertEquals(listOf("Home"), Tasks.living().map { it.label.substringBefore('#') })
    }

    private fun open(id: Int, code: Int, flags: Int, data: String? = null) =
        getActivity(context, code, intent<ArticleScreen>().putExtra("id", id).setData(data?.let(Uri::parse)), flags)
    private fun PendingIntent.arrives(): Int {
        send(android.app.ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle()); settle()
        return Tasks.living().last { it is ArticleScreen }.intent.getIntExtra("id", -1)
    }

    @Test fun pending_intents_ignore_the_extras() {
        val one = open(1, code = 0, FLAG_IMMUTABLE); val two = open(2, code = 0, FLAG_IMMUTABLE)
        assertEquals(one, two); assertEquals("the old extras win", 1, two.arrives())
        val three = open(3, code = 0, FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT)
        assertEquals("the older one was changed as well", 3, one.arrives()); assertEquals(one, three)
        assertNotEquals(one, open(4, code = 4, FLAG_IMMUTABLE))
        assertNotEquals(one, open(5, code = 0, FLAG_IMMUTABLE, data = "news://article/5"))
        assertNull(getActivity(context, 99, intent<ArticleScreen>(), FLAG_IMMUTABLE or FLAG_NO_CREATE))
        listOf(one, open(4, 4, FLAG_IMMUTABLE), open(5, 0, FLAG_IMMUTABLE, "news://article/5")).forEach { it.cancel() }
    }

    @Test fun mutability_must_be_said() {
        val none = assertThrows(IllegalArgumentException::class.java) { open(1, 0, 0) }
        val implicit = assertThrows(IllegalArgumentException::class.java) { getActivity(context, 0, Intent("com.androidaccelerator.REACHABLE"), FLAG_MUTABLE) }
        Log.i("CLAIM", "no flag: ${none.message?.take(300)}"); Log.i("CLAIM", "implicit and mutable: ${implicit.message?.take(300)}")
    }

    @Test fun filters_need_the_default_category() {
        assertTrue(from(intent = Intent("com.androidaccelerator.REACHABLE")).endsWith("Reachable#2]"))
        val error = assertThrows(ActivityNotFoundException::class.java) { context.startActivity(Intent("com.androidaccelerator.FORGOTTEN").addFlags(FLAG_ACTIVITY_NEW_TASK)) }
        Log.i("CLAIM", "no DEFAULT: ${error.message}")
    }

    @Test fun most_apps_are_invisible() {
        val packages = context.packageManager
        val visible = packages.getInstalledPackages(0).map { it.packageName }
        val all = android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand("pm list packages")).bufferedReader().readLines().size
        Log.i("CLAIM", "installed: $all, visible to us: ${visible.size}")
        val send = packages.queryIntentActivities(Intent(ACTION_SEND).setType("text/plain"), 0).size
        val dial = packages.queryIntentActivities(Intent(ACTION_DIAL), 0).size
        val web = packages.queryIntentActivities(Intent(ACTION_VIEW, Uri.parse("https://example.com")).addCategory(CATEGORY_BROWSABLE), 0).size
        Log.i("CLAIM", "SEND (declared): $send, DIAL (not declared): $dial, web: $web")
        assertTrue(visible.size < all); assertTrue(send > 0); assertEquals(0, dial)
    }
}
