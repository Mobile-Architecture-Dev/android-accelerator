package com.androidaccelerator.p08.ch03.feed

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import java.nio.ByteBuffer

fun decode(bytes: ByteArray, width: Int): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bytes)))
