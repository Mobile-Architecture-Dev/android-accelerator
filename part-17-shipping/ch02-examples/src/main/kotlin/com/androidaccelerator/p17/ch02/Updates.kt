package com.androidaccelerator.p17.ch02

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.requestAppUpdateInfo
import com.google.android.play.core.ktx.requestCompleteUpdate

/** Everything that the app knows about Google's update library is in this file. */
class Updates(
    private val manager: AppUpdateManager,
    private val launcher: ActivityResultLauncher<IntentSenderRequest>,
    private val onReadyToInstall: () -> Unit,
) {
    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) onReadyToInstall()
    }

    /** The highest version that the store has for this phone, or null if it has nothing newer. */
    suspend fun offer(): Int? = info()?.takeIf { it.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE }?.availableVersionCode()

    /** False: there's nothing to start. Then the caller needs a plan B. */
    suspend fun start(type: Int): Boolean {
        val info = info() ?: return false
        if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE || !info.isUpdateTypeAllowed(type)) return false
        if (type == AppUpdateType.FLEXIBLE) manager.registerListener(listener)
        return launch(info, type)
    }

    /** In `onResume`: something may have been left half done while we were away. */
    suspend fun resume() {
        val info = info() ?: return
        when {
            info.installStatus() == InstallStatus.DOWNLOADED -> onReadyToInstall()
            info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ->
                if (info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) launch(info, AppUpdateType.IMMEDIATE)
        }
    }

    /** Restarts the app. So only after somebody has tapped on "Restart". */
    suspend fun install() = manager.requestCompleteUpdate()

    fun stop() = manager.unregisterListener(listener)

    private fun launch(info: AppUpdateInfo, type: Int) =
        manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(type).build())

    /** No Play Store, not installed from there, no network: all of that is an exception here. And no reason to crash. */
    private suspend fun info(): AppUpdateInfo? = try {
        manager.requestAppUpdateInfo()
    } catch (e: com.google.android.play.core.install.InstallException) {
        null
    }
}
