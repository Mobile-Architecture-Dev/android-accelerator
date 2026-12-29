package com.androidaccelerator.p06.ch04

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import java.io.IOException

/** 100 numbers, in pages. */
class NumberPages(private val load: suspend (page: Int, size: Int) -> List<Int>) : PagingSource<Int, Int>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Int> = try {
        val page = params.key ?: 0
        val numbers = load(page, params.loadSize)
        LoadResult.Page(numbers, prevKey = null, nextKey = if (numbers.isEmpty()) null else page + 1)
    } catch (e: IOException) {
        LoadResult.Error(e)
    }

    override fun getRefreshKey(state: PagingState<Int, Int>): Int? = null       // start at the top again
}

@Composable
fun NumberList(numbers: LazyPagingItems<Int>) {
    LazyColumn {
        items(numbers.itemCount, key = numbers.itemKey { it }, contentType = numbers.itemContentType { "number" }) {
            Text("Number ${numbers[it]}", Modifier.height(80.dp))          // [it] also asks for the next page
        }
        when (numbers.loadState.append) {
            is LoadState.Loading -> item(contentType = "footer") { Text("Loading") }
            is LoadState.Error -> item(contentType = "footer") { TextButton(numbers::retry) { Text("Try again") } }
            is LoadState.NotLoading -> Unit
        }
    }
}
