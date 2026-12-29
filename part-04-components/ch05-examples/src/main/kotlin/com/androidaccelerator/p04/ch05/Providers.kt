package com.androidaccelerator.p04.ch05

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.startup.Initializer

/** content://…notes/notes is the list, content://…notes/notes/7 is one note. */
class NotesProvider : ContentProvider() {
    private val notes = sortedMapOf<Long, String>()
    private val authority by lazy { context!!.packageName + ".notes" }
    private val matcher by lazy {
        UriMatcher(UriMatcher.NO_MATCH).apply { addURI(authority, "notes", ALL); addURI(authority, "notes/#", ONE) }
    }

    override fun onCreate(): Boolean { Diary.write("NotesProvider.onCreate"); return true }

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        ALL -> "vnd.android.cursor.dir/vnd.accelerator.note"
        ONE -> "vnd.android.cursor.item/vnd.accelerator.note"
        else -> null
    }

    // Calls from other processes arrive on Binder threads, several at a time.
    override fun query(uri: Uri, projection: Array<String>?, selection: String?, args: Array<String>?, order: String?): Cursor =
        synchronized(notes) {
            val rows = when (matcher.match(uri)) {
                ALL -> notes.entries.toList()
                ONE -> notes.entries.filter { it.key == ContentUris.parseId(uri) }
                else -> throw IllegalArgumentException("Unknown URI $uri")
            }
            MatrixCursor(arrayOf("_id", "text")).apply {
                rows.forEach { addRow(arrayOf<Any>(it.key, it.value)) }
                setNotificationUri(context!!.contentResolver, uri)
            }
        }

    override fun insert(uri: Uri, values: ContentValues?): Uri = synchronized(notes) {
        require(matcher.match(uri) == ALL) { "Unknown URI $uri" }
        val id = (notes.keys.maxOrNull() ?: 0) + 1
        notes[id] = values?.getAsString("text").orEmpty()
        context!!.contentResolver.notifyChange(uri, null)
        ContentUris.withAppendedId(uri, id)
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?) = 0
    override fun delete(uri: Uri, selection: String?, args: Array<String>?) = 0

    private companion object { const val ALL = 1; const val ONE = 2 }
}

/** How a library gets a Context without asking you: onCreate() runs before your Application.onCreate(). */
class SneakyInitProvider : ContentProvider() {
    override fun onCreate(): Boolean { Diary.write("SneakyInitProvider.onCreate"); return true }
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<String>?) = 0
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
}

class Logger
class Tracker(val logger: Logger)

class LoggerInitializer : Initializer<Logger> {
    override fun create(context: Context): Logger { Diary.write("App Startup: Logger"); return Logger() }
    override fun dependencies() = emptyList<Class<out Initializer<*>>>()
}

/** It needs the logger. App Startup looks after the order. */
class TrackerInitializer : Initializer<Tracker> {
    override fun create(context: Context): Tracker {
        val logger = androidx.startup.AppInitializer.getInstance(context).initializeComponent(LoggerInitializer::class.java)
        Diary.write("App Startup: Tracker")
        return Tracker(logger)
    }
    override fun dependencies() = listOf(LoggerInitializer::class.java)
}
