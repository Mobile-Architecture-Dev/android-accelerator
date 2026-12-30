package com.androidaccelerator.p14.ch02

import android.app.Application
import android.content.BroadcastReceiver
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.startup.Initializer
import androidx.tracing.trace
import com.androidaccelerator.p14.ch06.BlackBox
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/** SLOW: everything first. LATER: only the first screen first. EARLY: the same, but the menu gets a head start. */
enum class StartMode { SLOW, LATER, EARLY }

/** A file decides, so that the same app can start in three ways. Only for our benchmark. */
fun Context.startMode() = StartMode.entries.find { File(noBackupFilesDir, it.name).exists() } ?: StartMode.EARLY

class StartModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        StartMode.entries.forEach { File(context.noBackupFilesDir, it.name).delete() }
        File(context.noBackupFilesDir, intent.getStringExtra("mode") ?: return).createNewFile()
    }
}

class ShopApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var menu: Deferred<List<Dish>>

    override fun onCreate() {
        super.onCreate()
        val mode = startMode()
        if (mode == StartMode.SLOW) {
            trace("object graph") { ObjectGraph().buildEverything() }
            trace("settings") { Settings(this).load() }
            menu = CompletableDeferred(loadMenu())
        } else {
            // LAZY waits until the screen asks for it. DEFAULT begins now, while the screen is still being built.
            menu = scope.async(start = if (mode == StartMode.EARLY) CoroutineStart.DEFAULT else CoroutineStart.LAZY) { loadMenu() }
        }
    }

    private fun loadMenu() = trace("menu") { Menu(this).load() }
}

/** Many SDKs start like this: with a provider of their own, before your first line of code. */
class AdsSdkProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        if (context!!.startMode() == StartMode.SLOW) AdsSdk.start()
        return true
    }
    override fun query(u: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?) = null
    override fun getType(uri: Uri) = null
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
}

/** The only thing that has to be first. App Startup starts it, together with others, in one provider. */
class CrashReporterInitializer : Initializer<BlackBox> {
    override fun create(context: Context): BlackBox = trace("crash reporter") { BlackBox.install(context) }
    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
