package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable

data class RecipeIDNameModel(
    val id: Int? = 0,
    val name: String? = ""
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString() ?: ""
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id!!)
        parcel.writeString(name)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<RecipeIDNameModel> {
        override fun createFromParcel(parcel: Parcel): RecipeIDNameModel {
            return RecipeIDNameModel(parcel)
        }

        override fun newArray(size: Int): Array<RecipeIDNameModel?> {
            return arrayOfNulls(size)
        }
    }
}
