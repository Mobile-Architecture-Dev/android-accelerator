package com.androidaccelerator.p04.ch07.door

import android.Manifest.permission.CAMERA
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.content.edit

class ProfileActivity : ComponentActivity() {
    var picture: Uri? = null
        private set
    var step: Step? = null
        private set

    private val memory by lazy { getSharedPreferences("doors", MODE_PRIVATE) }

    private val askCamera = registerForActivityResult(RequestPermission()) { granted ->
        if (!granted) memory.edit { putBoolean("camera refused", true) }
        if (granted) step = Step.OpenCamera
    }

    // The picker belongs to the system. We only get the photo that the user has chosen, so there's nothing to allow.
    private val pick = registerForActivityResult(PickVisualMedia()) { uri -> picture = uri ?: picture }

    fun choosePicture() = pick.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))

    fun takePicture() {
        step = nextStep(
            granted = checkSelfPermission(CAMERA) == PERMISSION_GRANTED,
            showRationale = shouldShowRequestPermissionRationale(CAMERA),
            refusedBefore = memory.getBoolean("camera refused", false),
        )
        if (step == Step.AskSystem) askCamera.launch(CAMERA)
    }

    /** The user has read the explanation, and wants to go on. */
    fun explained() = askCamera.launch(CAMERA)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 200, 48, 48)
            addView(android.widget.Button(context).apply { text = "Take a photo"; setOnClickListener { takePicture(); text = "Take a photo ($step)" } })
            addView(android.widget.Button(context).apply { text = "Choose a picture"; setOnClickListener { choosePicture() } })
        })
    }
}
