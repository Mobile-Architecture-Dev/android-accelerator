package com.androidaccelerator.p04.ch03.news

import android.app.Activity
import android.app.ActivityOptions
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList

/** Runs on a device or an emulator: `./gradlew :part-04-components:ch03-duplicate-start:connectedDebugAndroidTest` */
@RunWith(AndroidJUnit4::class)
class DuplicateTest : Application.ActivityLifecycleCallbacks {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val app = context.applicationContext as Application
    private val alive = CopyOnWriteArrayList<Activity>()
    private val screens get() = alive.filter { !it.isFinishing }
    private val articles get() = screens.filterIsInstance<ArticleActivity>()

    @Before fun watch() = app.registerActivityLifecycleCallbacks(this)
    @After fun close() { instrumentation.runOnMainSync { screens.forEach { it.finish() } }; settle(); app.unregisterActivityLifecycleCallbacks(this) }
    private fun settle() = Thread.sleep(1_000)

    private fun openApp() { context.startActivity(Intent(context, HomeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); settle() }
    private fun openArticle(id: Int) { instrumentation.runOnMainSync { screens.last().startActivity(articleIntent(screens.last(), id)) }; settle() }
    private fun PendingIntent.tap() {
        val options = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        send(options.toBundle()); settle()
    }

    @Test fun part_a_a_tap_does_not_open_a_second_copy() {
        openApp(); openArticle(1); val before = articles.single()
        tapOnNotification(context, 1).tap()
        assertEquals(listOf(before), articles); assertEquals(1, before.shownId)
    }

    @Test fun part_a_the_open_screen_shows_the_new_article() {
        openApp(); openArticle(1)
        tapOnNotification(context, 2).tap()
        assertEquals(listOf(2), articles.map { it.shownId })
        instrumentation.runOnMainSync { articles.single().recreate() }; settle()
        assertEquals("after a rotation", listOf(2), articles.map { it.shownId })
    }

    @Test fun part_b_two_notifications_two_articles() {
        openApp(); val first = tapOnNotification(context, 1); val second = tapOnNotification(context, 2)
        second.tap(); assertEquals(2, articles.last().shownId)
        first.tap(); assertEquals(1, articles.last().shownId)
    }

    @Test fun part_c_back_leads_to_home_after_a_cold_start() {
        tapOnNotification(context, 3).tap(); assertEquals(1, screens.size)
        instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK); settle()
        assertEquals(listOf("HomeActivity"), screens.map { it.javaClass.simpleName })
    }

    @Test fun part_c_no_second_home_if_there_is_one() {
        openApp(); val home = screens.single(); openArticle(1)
        instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK); settle()
        assertEquals(listOf(home), screens)
    }

    override fun onActivityCreated(activity: Activity, state: Bundle?) { alive += activity }
    override fun onActivityDestroyed(activity: Activity) { alive -= activity }
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
}
