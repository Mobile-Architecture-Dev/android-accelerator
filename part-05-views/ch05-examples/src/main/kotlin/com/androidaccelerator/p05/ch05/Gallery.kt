package com.androidaccelerator.p05.ch05

import android.app.Activity
import android.app.ActivityOptions
import android.app.SharedElementCallback
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout

/** A small photo. A tap opens it on its own screen, and it flies there. */
class GalleryActivity : Activity() {
    lateinit var thumbnail: View
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        thumbnail = View(this).apply {
            setBackgroundColor(Color.BLUE)
            transitionName = "photo-7"                    // the name both screens agree on
            setOnClickListener { open() }
        }
        setContentView(FrameLayout(this).apply {
            addView(thumbnail, FrameLayout.LayoutParams(200, 200, Gravity.BOTTOM or Gravity.END))
        })
    }

    private fun open() {
        val options = ActivityOptions.makeSceneTransitionAnimation(this, thumbnail, thumbnail.transitionName)
        startActivity(Intent(this, PhotoActivity::class.java), options.toBundle())
    }
}

class PhotoActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val photo = View(this).apply {
            setBackgroundColor(Color.BLUE)
            transitionName = "photo-7"
        }
        setContentView(FrameLayout(this).apply { addView(photo, MATCH_PARENT, 900) })
        setEnterSharedElementCallback(object : SharedElementCallback() {
            override fun onSharedElementStart(names: List<String>, elements: List<View>, snapshots: List<View>?) {
                flights += names
                startSizes += elements.map { it.width }
            }

            override fun onSharedElementEnd(names: List<String>, elements: List<View>, snapshots: List<View>?) {
                endSizes += elements.map { it.width }
            }
        })
        // The photo isn't loaded yet. The flight waits until we know what it looks like.
        postponeEnterTransition()
        photo.postDelayed({ startPostponedEnterTransition() }, 100)
    }

    companion object {
        val flights = mutableListOf<String>()
        val startSizes = mutableListOf<Int>()
        val endSizes = mutableListOf<Int>()
    }
}
