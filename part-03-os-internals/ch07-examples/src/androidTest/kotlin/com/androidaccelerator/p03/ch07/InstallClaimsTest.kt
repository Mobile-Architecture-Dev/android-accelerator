package com.androidaccelerator.p03.ch07

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

@RunWith(AndroidJUnit4::class)
class InstallClaimsTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val pass = context.boardingPass()

    private fun flavor() = context.packageManager.getPackageInfo(context.packageName, 0).versionName.let { if (it == "1.0") "library for 4 KB" else "library for 16 KB" }

    @Test fun the_apk_is_still_on_the_device_after_the_installation() {
        Log.i("CLAIM", pass.toString())
        assertTrue(pass.apks.first().startsWith("/data/app/") && pass.apks.first().endsWith("/base.apk"))
    }

    @Test fun the_apk_is_a_zip_with_an_uncompressed_resource_table() = ZipFile(pass.apks.first()).use { zip ->
        assertNotNull(zip.getEntry("classes.dex"))
        assertNotNull(zip.getEntry("AndroidManifest.xml"))
        assertEquals(ZipEntry.STORED, zip.getEntry("resources.arsc").method)
    }

    @Test fun an_id_is_a_package_a_type_and_an_entry() {
        assertEquals(0x7f, R.string.greeting ushr 24)
        assertEquals("string", context.resources.getResourceTypeName(R.string.greeting))
        assertEquals("greeting", context.resources.getResourceEntryName(R.string.greeting))
    }

    /** Also for the 4 KB library on a device with 16 KB pages: Android 16 and higher load it in a compatibility mode. */
    @Test fun the_native_library_works() {
        Log.i("CLAIM", "page size ${pass.pageSize}, ${flavor()}")
        assertEquals(1, Baggage().checkIn())
    }

    @Test fun the_app_starts() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)).finish()
    }
}
