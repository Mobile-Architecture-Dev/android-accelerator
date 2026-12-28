package com.androidaccelerator.p03.ch03

import android.os.Parcel
import android.os.Parcelable

/** What @Parcelize writes for you, more or less. */
class HandMadeCake(val name: String, val layers: Int) : Parcelable {
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeInt(layers)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<HandMadeCake> {
        override fun createFromParcel(parcel: Parcel) =
            HandMadeCake(name = parcel.readString()!!, layers = parcel.readInt())   // the same order!
        override fun newArray(size: Int): Array<HandMadeCake?> = arrayOfNulls(size)
    }
}
