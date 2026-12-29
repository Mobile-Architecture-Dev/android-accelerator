package com.androidaccelerator.p09.ch02

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel

class PageViewModel : ViewModel() {
    val id = next++
    override fun onCleared() { cleared += id }
    companion object { var next = 1; val cleared = mutableListOf<Int>() }
}

/** Lifecycle 2.11: a part of the screen can be an owner too. Here, each visible page has a ViewModel of its own. */
@Composable
fun OwnerFor(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides rememberViewModelStoreOwner(), content = content)
}

@Composable
fun Pages() = HorizontalPager(rememberPagerState { 3 }) {
    OwnerFor { Text("ViewModel ${viewModel<PageViewModel>().id}") }
}
