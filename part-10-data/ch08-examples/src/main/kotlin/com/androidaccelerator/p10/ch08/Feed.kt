package com.androidaccelerator.p10.ch08

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import androidx.room3.withWriteTransaction
import java.io.IOException

@Entity(tableName = "post")
data class PostRow(@PrimaryKey val id: Long, val text: String)

/** Where does the next page start? One row per list, next to the data. */
@Entity(tableName = "bookmark")
data class Bookmark(@PrimaryKey val list: String, val next: String?)

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface FeedDao {
    @Query("SELECT * FROM post ORDER BY id DESC") fun pages(): PagingSource<Int, PostRow>
    @Upsert suspend fun save(posts: List<PostRow>)
    @Query("DELETE FROM post") suspend fun clear()
    @Upsert suspend fun save(bookmark: Bookmark)
    @Query("SELECT * FROM bookmark WHERE list = :list") suspend fun bookmark(list: String): Bookmark?
}

@Database(entities = [PostRow::class, Bookmark::class], version = 1, exportSchema = false)
abstract class FeedDb : RoomDatabase() { abstract fun feed(): FeedDao }

data class FeedPage(val posts: List<PostRow>, val next: String?)
fun interface FeedApi { suspend fun page(cursor: String?, size: Int): FeedPage }

/** Fetches, and writes into the database. The screen never sees the network. */
@OptIn(ExperimentalPagingApi::class)
class FeedMediator(private val db: FeedDb, private val api: FeedApi) : RemoteMediator<Int, PostRow>() {
    override suspend fun load(loadType: LoadType, state: PagingState<Int, PostRow>): MediatorResult {
        val cursor = when (loadType) {
            LoadType.REFRESH -> null
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true) // new ones come with REFRESH
            LoadType.APPEND -> db.feed().bookmark("feed")?.next ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
        return try {
            val page = api.page(cursor, state.config.pageSize)
            db.withWriteTransaction { // 👈 posts and bookmark, or neither
                if (loadType == LoadType.REFRESH) db.feed().clear()
                db.feed().save(page.posts)
                db.feed().save(Bookmark("feed", page.next))
            }
            MediatorResult.Success(endOfPaginationReached = page.next == null)
        } catch (e: IOException) {
            MediatorResult.Error(e) // the list shows "try again", and what's in the database stays
        }
    }
}
