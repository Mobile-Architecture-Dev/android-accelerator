package com.androidaccelerator.p16.wardrobe

fun menuEntries() = listOf("Buy") + if (BuildConfig.SERVER.startsWith("https://dev.")) DevMenu.entries() else emptyList()
