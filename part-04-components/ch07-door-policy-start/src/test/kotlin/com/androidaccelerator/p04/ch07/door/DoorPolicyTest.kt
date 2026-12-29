package com.androidaccelerator.p04.ch07.door

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.MediaStore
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
class DoorPolicyTest {
    private val app = RuntimeEnvironment.getApplication()
    private val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES)
    private val requested = info.requestedPermissions!!.toList()

    @Test fun `part A - the SDK gets no microphone and no phone state`() {
        assertFalse("android.permission.RECORD_AUDIO" in requested)
        assertFalse("android.permission.READ_PHONE_STATE" in requested)
        assertTrue("the camera is still ours", "android.permission.CAMERA" in requested)
    }

    @Test fun `part A - no backup, and the survey is closed`() {
        assertEquals(0, info.applicationInfo!!.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        assertFalse(info.activities!!.first { it.name.endsWith("SurveyActivity") }.exported)
    }

    @Test fun `part B - the four doors`() {
        assertEquals(Step.OpenCamera, nextStep(granted = true, showRationale = false, refusedBefore = true))
        assertEquals(Step.AskSystem, nextStep(granted = false, showRationale = false, refusedBefore = false))
        assertEquals(Step.ExplainFirst, nextStep(granted = false, showRationale = true, refusedBefore = true))
        assertEquals(Step.OfferSettings, nextStep(granted = false, showRationale = false, refusedBefore = true))
    }

    @Test fun `part C - one picture, and no permission for photos`() {
        assertFalse("android.permission.READ_MEDIA_IMAGES" in requested)
        val activity = Robolectric.buildActivity(ProfileActivity::class.java).setup().get()
        activity.choosePicture()
        val started = shadowOf(activity).nextStartedActivity?.action
        assertTrue("started: $started", started in listOf(MediaStore.ACTION_PICK_IMAGES, "android.intent.action.OPEN_DOCUMENT", "androidx.activity.result.contract.action.PICK_IMAGES"))
    }
}
