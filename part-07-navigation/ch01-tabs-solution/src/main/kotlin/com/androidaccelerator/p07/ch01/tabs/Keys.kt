package com.androidaccelerator.p07.ch01.tabs

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object MenuKey : NavKey
@Serializable data class PancakeKey(val id: Int) : NavKey
@Serializable data class PayKey(val id: Int) : NavKey
@Serializable data object OrdersKey : NavKey
@Serializable data class OrderKey(val id: Int) : NavKey
@Serializable data object ProfileKey : NavKey

enum class Tab(val root: NavKey) { Menu(MenuKey), Orders(OrdersKey), Profile(ProfileKey) }
