package com.androidaccelerator.p13.ch03

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OldTeaTest {
    private fun launch() = ActivityScenario.launch<OldTeaActivity>(
        Intent(ApplicationProvider.getApplicationContext(), OldTeaActivity::class.java),
    )

    @After fun tearDown() { IdlingRegistry.getInstance().unregister(KettleWatch.resource) }

    @Test fun withoutAHintEspressoLooksTooEarly() {
        launch().use {
            onView(withId(OldTeaActivity.BREW)).perform(click())
            onView(withId(OldTeaActivity.STATUS)).check(matches(withText("Brewing")))
            Thread.sleep(1_500) // only so that the next test starts with a cold kettle
        }
    }

    @Test fun withAnIdlingResourceItWaits() {
        IdlingRegistry.getInstance().register(KettleWatch.resource)
        launch().use {
            onView(withId(OldTeaActivity.BREW)).perform(click())
            onView(withId(OldTeaActivity.STATUS)).check(matches(withText("Your tea is ready")))
        }
    }
}
