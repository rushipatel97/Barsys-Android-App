package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "mixologists")
class MixologistModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "username")
    var username: String? = null

    @ColumnInfo(name = "email")
    var email: String? = null

    @ColumnInfo(name = "aboutMe")
    var aboutMe: String? = null

    @ColumnInfo(name = "userCoverImage")
    var userCoverImage: String? = null

    @ColumnInfo(name = "userDisplayImage")
    var userDisplayImage: String? = null

    @ColumnInfo(name = "facebook_profile_url")
    var facebook_profile_url: String? = null

    @ColumnInfo(name = "twitter_profile_url")
    var twitter_profile_url: String? = null

    @ColumnInfo(name = "instagram_profile_url")
    var instagram_profile_url: String? = null

    @ColumnInfo(name = "hasHardware")
    var hasHardware = 0

    @ColumnInfo(name = "slug")
    var slug : String? = null

    @ColumnInfo(name = "usertype")
    var usertype = 0

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        username = Config.getJsonString(jsonObject, "username")
        email = Config.getJsonString(jsonObject, "email")
        aboutMe = Config.getJsonString(jsonObject, "aboutMe")
        userCoverImage = Config.getJsonString(jsonObject, "userCoverImage")
        userDisplayImage = Config.getJsonString(jsonObject, "userDisplayImage")
        hasHardware = Config.getJsonInt(jsonObject, "hasHardware")
        usertype = Config.getJsonInt(jsonObject, "usertype")
        instagram_profile_url = Config.getJsonString(jsonObject, "instagram_profile_url")
        twitter_profile_url = Config.getJsonString(jsonObject, "twitter_profile_url")
        facebook_profile_url = Config.getJsonString(jsonObject, "facebook_profile_url")
        slug = Config.getJsonString(jsonObject, "slug")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(username)
        dest.writeString(email)
        dest.writeString(aboutMe)
        dest.writeString(slug)
        dest.writeString(userCoverImage)
        dest.writeString(userDisplayImage)
        dest.writeInt(hasHardware)
        dest.writeInt(usertype)
    }

    constructor()
    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        username = `in`.readString()
        email = `in`.readString()
        aboutMe = `in`.readString()
        slug = `in`.readString()
        userCoverImage = `in`.readString()
        userDisplayImage = `in`.readString()
        hasHardware = `in`.readInt()
        usertype = `in`.readInt()
    }

    companion object CREATOR : Parcelable.Creator<MixologistModel> {
        override fun createFromParcel(parcel: Parcel): MixologistModel {
            return MixologistModel(parcel)
        }

        override fun newArray(size: Int): Array<MixologistModel?> {
            return arrayOfNulls(size)
        }

        fun getMixologists(jsonElement: JsonElement): ArrayList<MixologistModel> {
            val mixologistModels = ArrayList<MixologistModel>()
            val jsonArray = jsonElement.asJsonArray
            for (i in 0 until jsonArray.size()) {
                val mixologistModel = MixologistModel()
                mixologistModel.decodeJson(jsonArray[i].asJsonObject)
                mixologistModels.add(mixologistModel)
            }
            return mixologistModels
        }
    }
}
