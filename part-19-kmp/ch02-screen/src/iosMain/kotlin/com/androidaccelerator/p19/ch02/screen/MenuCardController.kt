package com.androidaccelerator.p19.ch02.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** The door for Swift: an ordinary view controller. */
fun menuCardController(dish: String, price: String, onOrder: (Int) -> Unit): UIViewController =
    ComposeUIViewController { MaterialTheme { MenuCard(dish, price, onOrder) } }
