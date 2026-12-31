package com.androidaccelerator.p17.ch02

import android.app.Activity
import android.content.Context
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.testing.FakeAppUpdateManager
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.review.testing.FakeReviewManager
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpdatesTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val play = FakeAppUpdateManager(context)
    private var ready = 0
    private val launcher = object : ActivityResultLauncher<IntentSenderRequest>() {
        override val contract: ActivityResultContract<IntentSenderRequest, *> = ActivityResultContracts.StartIntentSenderForResult()
        override fun launch(input: IntentSenderRequest, options: androidx.core.app.ActivityOptionsCompat?) {}
        override fun unregister() {}
    }
    private val updates = Updates(play, launcher) { ready++ }

    /** The fake answers on the main thread, and so does our coroutine. So we have to turn the crank ourselves. */
    private fun <T> run(block: suspend () -> T): T = runBlocking {
        val result = async { block() }
        while (!result.isCompleted) { shadowOf(Looper.getMainLooper()).idle(); yield() }
        result.await()
    }

    @Test fun `nothing new - nothing happens`() {
        assertEquals(null, run { updates.offer() })
        assertFalse(run { updates.start(AppUpdateType.FLEXIBLE) })
    }

    @Test fun `flexible - load, then ask, then install`() {
        play.setUpdateAvailable(50)
        assertEquals(50, run { updates.offer() })
        assertTrue(run { updates.start(AppUpdateType.FLEXIBLE) })
        assertTrue(play.isConfirmationDialogVisible)
        play.userAcceptsUpdate(); play.downloadStarts()
        assertEquals(0, ready)
        play.downloadCompletes()
        assertEquals(1, ready)
        assertFalse(play.isInstallSplashScreenVisible) // It waits for us!
        run { updates.install() }
        assertTrue(play.isInstallSplashScreenVisible)
    }

    @Test fun `downloaded yesterday, forgotten today - resume finds it`() {
        play.setUpdateAvailable(50)
        run { updates.start(AppUpdateType.FLEXIBLE) }
        play.userAcceptsUpdate(); play.downloadStarts()
        updates.stop() // The screen is gone, and nobody's listening.
        play.downloadCompletes()
        assertEquals(0, ready)
        run { updates.resume() }
        assertEquals(1, ready)
    }

    @Test fun `immediate - a person can still say no`() {
        play.setUpdateAvailable(50, AppUpdateType.IMMEDIATE)
        assertFalse(run { updates.start(AppUpdateType.FLEXIBLE) }) // Not allowed for this one.
        assertTrue(run { updates.start(AppUpdateType.IMMEDIATE) })
        assertTrue(play.isImmediateFlowVisible)
        play.userRejectsUpdate()
        assertFalse(play.isImmediateFlowVisible) // And now? That's what the gate is for.
    }

    @Test fun `a review always looks the same from here`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        run { Reviews(FakeReviewManager(context)).ask(activity) }
        assertTrue(goodMoment(Happiness(ordersDelivered = 3, daysSinceCrash = null, daysSinceAsked = null)))
        assertFalse(goodMoment(Happiness(ordersDelivered = 9, daysSinceCrash = 1, daysSinceAsked = null)))
    }
}
