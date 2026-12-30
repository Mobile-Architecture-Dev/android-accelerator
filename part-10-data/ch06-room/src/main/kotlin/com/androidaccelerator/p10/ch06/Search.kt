package com.androidaccelerator.p10.ch06

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Fts5
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query

@Entity(tableName = "article")
data class ArticleRow(@PrimaryKey(autoGenerate = true) val rowid: Long = 0, val title: String, val body: String)

/** The register at the back of the book. It keeps itself up to date (Room writes the triggers). */
@Fts5(contentEntity = ArticleRow::class, contentRowId = "rowid")
@Entity(tableName = "article_index")
data class ArticleIndex(val title: String, val body: String)

@Dao
interface ArticleDao {
    @Insert suspend fun add(articles: List<ArticleRow>)

    @Query("SELECT article.* FROM article_index JOIN article ON article.rowid = article_index.rowid WHERE article_index MATCH :words ORDER BY rank LIMIT 20")
    suspend fun search(words: String): List<ArticleRow>

    @Query("SELECT * FROM article WHERE body LIKE '%' || :word || '%' LIMIT 20")
    suspend fun slowSearch(word: String): List<ArticleRow>
}
