package com.androidaccelerator.p07.ch03.link

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey

/** Anyone may see it. */
@Serializable data object Home : Screen
@Serializable data class Dish(val id: Int) : Screen

/** Only for someone who's logged in. */
@Serializable sealed interface Private : Screen
@Serializable data class Order(val id: Int) : Private
@Serializable data object Invoices : Private

/** @param next where the way leads after the login. */
@Serializable data class Login(val next: Private? = null) : Screen
