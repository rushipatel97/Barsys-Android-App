package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable

class BarsBrandsMixologistsModel(
    val id: Int,
    val name: String,
    val email: String,
    val about_me: String,
    val userCoverImage: String,
    val userDisplayImage: String,
    val facebook_profile_url: String,
    val twitter_profile_url: String,
    val instagram_profile_url: String,
    val hasHardware: Int,
    val usertype: Int,
    val slug: String,
    val description: String,
    val imageUrl: String,
    val location: String,
    val recipeCount: Int
): Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readInt()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(name)
        parcel.writeString(email)
        parcel.writeString(about_me)
        parcel.writeString(userCoverImage)
        parcel.writeString(userDisplayImage)
        parcel.writeString(facebook_profile_url)
        parcel.writeString(twitter_profile_url)
        parcel.writeString(instagram_profile_url)
        parcel.writeInt(hasHardware)
        parcel.writeInt(usertype)
        parcel.writeString(slug)
        parcel.writeString(description)
        parcel.writeString(imageUrl)
        parcel.writeString(location)
        parcel.writeInt(recipeCount)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<BarsBrandsMixologistsModel> {
        override fun createFromParcel(parcel: Parcel): BarsBrandsMixologistsModel {
            return BarsBrandsMixologistsModel(parcel)
        }

        override fun newArray(size: Int): Array<BarsBrandsMixologistsModel?> {
            return arrayOfNulls(size)
        }
    }

}