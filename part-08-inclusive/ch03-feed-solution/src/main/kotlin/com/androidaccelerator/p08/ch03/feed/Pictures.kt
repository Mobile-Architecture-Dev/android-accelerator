package com.androidaccelerator.p08.ch03.feed

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import java.nio.ByteBuffer

/** Never larger than [width], and never blown up either. */
fun decode(bytes: ByteArray, width: Int): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bytes))) { decoder, info, _ ->
        val scale = width.toFloat() / info.size.width
        if (scale < 1f) decoder.setTargetSize(width, (info.size.height * scale).toInt().coerceAtLeast(1))
    }
