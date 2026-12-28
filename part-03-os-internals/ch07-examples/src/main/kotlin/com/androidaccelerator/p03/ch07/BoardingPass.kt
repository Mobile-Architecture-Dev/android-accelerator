package com.androidaccelerator.p03.ch07

import android.content.Context
import android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
import android.os.Build
import android.system.Os
import android.system.OsConstants
import java.security.MessageDigest

/** What the system knows about our own installation. */
data class BoardingPass(
    val apks: List<String>,
    val installer: String?,
    val signer: String,
    val uid: Int,
    val pageSize: Long,
)

fun Context.boardingPass(): BoardingPass {
    val certificate = if (Build.VERSION.SDK_INT >= 28) {
        packageManager.getPackageInfo(packageName, GET_SIGNING_CERTIFICATES).signingInfo!!.apkContentsSigners.first()
    } else {
        @Suppress("DEPRECATION", "PackageManagerGetSignatures")
        packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.GET_SIGNATURES).signatures!!.first()
    }
    return BoardingPass(
        apks = listOf(applicationInfo.sourceDir) + applicationInfo.splitSourceDirs.orEmpty(),   // base.apk, then the splits
        installer = if (Build.VERSION.SDK_INT >= 30) packageManager.getInstallSourceInfo(packageName).installingPackageName else null,
        signer = MessageDigest.getInstance("SHA-256").digest(certificate.toByteArray()).joinToString("") { "%02x".format(it) },
        uid = applicationInfo.uid,
        pageSize = Os.sysconf(OsConstants._SC_PAGESIZE),
    )
}
