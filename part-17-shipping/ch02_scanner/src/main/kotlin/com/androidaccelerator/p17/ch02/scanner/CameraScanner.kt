package com.androidaccelerator.p17.ch02.scanner

import com.androidaccelerator.p17.ch02.app.Scanner

/** Found by its name. So a release build needs a keep rule for it (chapter 16.3). */
class CameraScanner : Scanner {
    override fun scan() = "4 006381 333931"
}
