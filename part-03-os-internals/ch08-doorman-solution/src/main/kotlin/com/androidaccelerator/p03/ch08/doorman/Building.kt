package com.androidaccelerator.p03.ch08.doorman

import android.content.Context
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Process

/** What the doorman needs from Android. The tests bring their own building. */
interface Building {
    val myUid: Int
    fun callingUid(): Int
    fun packagesOf(uid: Int): List<String>
    fun isSignedWith(packageName: String, sha256: String): Boolean
    fun clearCallingIdentity(): Long
    fun restoreCallingIdentity(token: Long)
}

class AndroidBuilding(private val context: Context) : Building {
    override val myUid = Process.myUid()
    override fun callingUid() = Binder.getCallingUid()
    override fun packagesOf(uid: Int) = context.packageManager.getPackagesForUid(uid)?.toList().orEmpty()
    override fun isSignedWith(packageName: String, sha256: String) =
        context.packageManager.hasSigningCertificate(packageName, sha256.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), PackageManager.CERT_INPUT_SHA256)
    override fun clearCallingIdentity() = Binder.clearCallingIdentity()
    override fun restoreCallingIdentity(token: Long) = Binder.restoreCallingIdentity(token)
}
