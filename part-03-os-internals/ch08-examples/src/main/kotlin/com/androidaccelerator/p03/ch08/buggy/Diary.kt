package com.androidaccelerator.p03.ch08.buggy

import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import com.androidaccelerator.p03.ch08.IDiary
import com.androidaccelerator.p03.ch08.READ_DIARY
import com.androidaccelerator.p03.ch08.diaryFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/** The check runs on another thread. There, the "caller" is our own app. */
class Diary(private val context: Context) : IDiary.Stub() {
    override fun read(): String = runBlocking(Dispatchers.IO) {
        if (context.checkCallingOrSelfPermission(READ_DIARY) != PERMISSION_GRANTED) throw SecurityException("Not your diary")
        context.diaryFile().readText()
    }
}
