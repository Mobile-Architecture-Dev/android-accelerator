package com.androidaccelerator.p17.ch02.app

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.play.core.splitcompat.SplitCompat
import com.google.android.play.core.splitinstall.SplitInstallException
import com.google.android.play.core.splitinstall.SplitInstallManager
import com.google.android.play.core.splitinstall.SplitInstallManagerFactory
import com.google.android.play.core.splitinstall.model.SplitInstallSessionStatus
import com.google.android.play.core.ktx.requestInstall
import com.google.android.play.core.ktx.requestProgressFlow
import com.google.android.play.core.ktx.status
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The contract. It's in the base module, and the scanner module implements it. */
interface Scanner { fun scan(): String }

/**
 * Install it in pieces, as the Play Store would:
 *
 *   ./gradlew :part-17-shipping:ch02-app:installLikePlay
 */
class MainActivity : ComponentActivity() {
    private val delivery: SplitInstallManager by lazy { SplitInstallManagerFactory.create(this) }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        SplitCompat.install(this) // Without this line, the new code is there, and can't be found.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val button = Button(this).apply { text = "Scan"; gravity = Gravity.CENTER }
        setContentView(button)
        button.setOnClickListener {
            lifecycleScope.launch { button.text = if (loadScanner()) scanner().scan() else "Type the number, please" }
        }
        Log.i("Shop", "installed: ${delivery.installedModules}")
    }

    /** True: the module is there. False: the app has to go on without it. */
    private suspend fun loadScanner(): Boolean {
        if (SCANNER in delivery.installedModules) return true
        return try {
            val session = delivery.requestInstall(modules = listOf(SCANNER))
            val end = delivery.requestProgressFlow().first { it.sessionId() == session && it.status in FINAL }
            Log.i("Shop", "end: ${end.status}, installed: ${delivery.installedModules}")
            end.status == SplitInstallSessionStatus.INSTALLED
        } catch (e: SplitInstallException) {
            Log.i("Shop", "no scanner: ${e.errorCode}")
            false
        }
    }

    /** The base module can't see the class. So it's looked up by name, like a plugin. */
    private fun scanner() = Class.forName("com.androidaccelerator.p17.ch02.scanner.CameraScanner")
        .getDeclaredConstructor().newInstance() as Scanner

    private companion object {
        const val SCANNER = "ch02_scanner"
        val FINAL = setOf(SplitInstallSessionStatus.INSTALLED, SplitInstallSessionStatus.FAILED, SplitInstallSessionStatus.CANCELED)
    }
}
