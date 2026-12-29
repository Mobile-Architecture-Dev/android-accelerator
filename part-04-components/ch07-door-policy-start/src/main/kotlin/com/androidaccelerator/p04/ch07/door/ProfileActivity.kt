package com.androidaccelerator.p04.ch07.door

import android.Manifest.permission.CAMERA
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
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

    private val askPhotos = registerForActivityResult(RequestPermission()) { /* then we'd show our own gallery */ }

    // TODO Part C: all photos of the user, for one profile picture?
    fun choosePicture() = askPhotos.launch(READ_MEDIA_IMAGES)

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
