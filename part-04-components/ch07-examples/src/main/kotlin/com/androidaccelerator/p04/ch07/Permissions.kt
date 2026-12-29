package com.androidaccelerator.p04.ch07

import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import java.util.concurrent.CopyOnWriteArrayList

fun Context.has(permission: String) = checkSelfPermission(permission) == PERMISSION_GRANTED

class AskActivity : ComponentActivity() {
    val answers = CopyOnWriteArrayList<Boolean>()

    // Registered while the activity is created, and always in the same order. So the answer finds its way after a rotation.
    val ask = registerForActivityResult(RequestPermission()) { granted -> answers += granted }
    val pickPhoto = registerForActivityResult(PickVisualMedia()) { uri -> picked = uri?.toString() }
    var picked: String? = null

    fun choosePhoto() = pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))

    override fun onCreate(savedInstanceState: android.os.Bundle?) { super.onCreate(savedInstanceState); last = this }
    companion object { @Volatile var last: AskActivity? = null }
}

enum class PhotoAccess { All, Selected, None }

/** Ask each time. The user can change the answer in the settings at any moment. */
fun Context.photoAccess(): PhotoAccess = when {
    has(READ_MEDIA_IMAGES) -> PhotoAccess.All
    has(READ_MEDIA_VISUAL_USER_SELECTED) -> PhotoAccess.Selected
    else -> PhotoAccess.None
}
