package com.androidaccelerator.p05.ch01

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** What the view remembers: the state of its superclass, and its own. */
@Parcelize
data class SavedRating(val superState: Parcelable?, val rating: Int) : Parcelable
