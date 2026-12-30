package com.androidaccelerator.p11.ch05

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.core.content.pm.ShortcutManagerCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class SurfacesTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val today = LocalDate.of(2026, 12, 30)

    @Before fun setUp() {
        Plants.clear()
        Plants.put(Plant("fern", "Fern", everyDays = 3, lastWater = today.minusDays(3)))
        Plants.put(Plant("cactus", "Spike", everyDays = 30, lastWater = today.minusDays(3)))
    }

    @Test fun `a plant that the user opened becomes a shortcut`() {
        repeat(3) { rememberPlant(context, Plant("fern", "Fern", 3, today)) }

        val shortcut = ShortcutManagerCompat.getDynamicShortcuts(context).single()
        assertEquals("plants://plant/fern", shortcut.intent.dataString)
    }

    private fun share(uri: Uri?, shortcut: String? = null) = Robolectric.buildActivity(
        ShareActivity::class.java,
        Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(ShortcutManagerCompat.EXTRA_SHORTCUT_ID, shortcut),
    ).create().get()

    @Test fun `a shared picture knows its plant`() {
        val activity = share(Uri.parse("content://photos/1"), "plant-fern")
        assertEquals("fern", activity.plantId)
        assertFalse(activity.isFinishing)
    }

    @Test fun `a file path from another app is refused`() {
        val activity = share(Uri.parse("file:///data/data/com.androidaccelerator.p11/secret"))
        assertNull(activity.picture)
        assertTrue(activity.isFinishing)
    }

    @Test fun `the assistant asks without a limit and gets the thirsty plants`() {
        assertEquals(listOf(PlantInfo("fern", "Fern")), thirstyPlants(limit = 0, today))
    }

    @Test fun `the assistant invents a plant and gets a clear answer`() {
        assertThrows(AppFunctionElementNotFoundException::class.java) { markWatered("palm", today) }
        assertThrows(AppFunctionInvalidArgumentException::class.java) { markWatered(" ", today) }
    }

    @Test fun `watering a plant makes it happy everywhere`() {
        markWatered("fern", today)
        assertEquals(emptyList<Plant>(), Plants.thirsty(today))
    }
}
