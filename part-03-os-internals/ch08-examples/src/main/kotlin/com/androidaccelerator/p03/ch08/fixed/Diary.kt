package com.androidaccelerator.p03.ch08.fixed

import android.content.Context
import com.androidaccelerator.p03.ch08.IDiary
import com.androidaccelerator.p03.ch08.READ_DIARY
import com.androidaccelerator.p03.ch08.diaryFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class Diary(private val context: Context) : IDiary.Stub() {
    override fun read(): String {
        context.enforceCallingPermission(READ_DIARY, "Not your diary")      // still on the Binder thread
        return runBlocking(Dispatchers.IO) { context.diaryFile().readText() }
    }
}
