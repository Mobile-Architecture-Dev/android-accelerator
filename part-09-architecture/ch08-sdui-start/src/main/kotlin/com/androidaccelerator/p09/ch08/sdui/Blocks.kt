package com.androidaccelerator.p09.ch08.sdui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What this version of the app can draw. */
@Serializable sealed interface Block
@Serializable @SerialName("headline") data class Headline(val text: String) : Block
@Serializable @SerialName("offer") data class Offer(val title: String, val cents: Int, val open: String) : Block

const val OUR_SCHEMA = 1
