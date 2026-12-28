package com.androidaccelerator.p03.ch08

import android.content.Context
import android.os.Process
import android.system.Os
import java.io.File

const val READ_DIARY = "com.androidaccelerator.p03.ch08.READ_DIARY"

/** The two badges of this process: the UID for the file system, and the SELinux label. */
fun badges() = "uid ${Process.myUid()}, ${File("/proc/self/attr/current").readText().trim('\u0000', '\n')}"

/** Owner, group and rights of a file, such as "10230:10230 700". */
fun rightsOf(file: File): String = Os.stat(file.path).let { "${it.st_uid}:${it.st_gid} ${Integer.toOctalString(it.st_mode and 0xfff)}" }

/** Writes a small secret into our own room. */
fun Context.diaryFile() = File(filesDir, "diary.txt").apply { if (!exists()) writeText("Dear diary, today I shipped on a Friday.") }
