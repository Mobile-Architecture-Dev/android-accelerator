package com.androidaccelerator.p13.ch02.inspector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Eight mistakes that people really make. Your tests have to notice every single one. */
enum class Bug {
    OLD_ANSWER_WINS, FORGETS_SEARCHING, FORGETS_TO_TRIM, EMPTY_LIST_INSTEAD_OF_NOTHING, SEARCHES_ON_AFTER_AN_ERROR,
    MIGRATION_LOSES_BOOKS, MIGRATION_FORGETS_TO_FILL, MIGRATION_FORGETS_SMALL_LETTERS,
}

class BrokenViewModel(private val books: Books, private val bug: Bug) : ViewModel(), SearchModel {
    override val state = MutableStateFlow<SearchState>(SearchState.Start)
    private var running: Job? = null

    override fun search(words: String) {
        if (bug != Bug.OLD_ANSWER_WINS) running?.cancel()
        running = viewModelScope.launch {
            if (bug != Bug.FORGETS_SEARCHING) state.value = SearchState.Searching
            try {
                val found = books.find(if (bug == Bug.FORGETS_TO_TRIM) words else words.trim())
                state.value = if (found.isEmpty() && bug != Bug.EMPTY_LIST_INSTEAD_OF_NOTHING) SearchState.Nothing else SearchState.Found(found)
            } catch (e: IOException) {
                if (bug != Bug.SEARCHES_ON_AFTER_AN_ERROR) state.value = SearchState.NoNetwork
            }
        }
    }
}

fun brokenMigration(bug: Bug) = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        if (bug == Bug.MIGRATION_LOSES_BOOKS) {
            connection.execSQL("DROP TABLE book")
            connection.execSQL("CREATE TABLE book (id INTEGER NOT NULL, title TEXT NOT NULL, search_title TEXT NOT NULL DEFAULT '', PRIMARY KEY(id))")
            return
        }
        connection.execSQL("ALTER TABLE book ADD COLUMN search_title TEXT NOT NULL DEFAULT ''")
        if (bug == Bug.MIGRATION_FORGETS_SMALL_LETTERS) connection.execSQL("UPDATE book SET search_title = title")
    }
}
