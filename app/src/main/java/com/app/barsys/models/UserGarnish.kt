package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "user_garnish")
class UserGarnish : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "garnishSponsor")
    var garnishSponsor: String? = null

    @ColumnInfo(name = "garnishSponsorImage")
    var garnishSponsorImage: String? = null

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    constructor()
    constructor(
        id: Int, name: String?, garnishSponsor: String?, garnishSponsorImage: String?,
        fkUserId: Int
    ) {
        this.id = id
        this.name = name
        this.garnishSponsor = garnishSponsor
        this.garnishSponsorImage = garnishSponsorImage
        this.fkUserId = fkUserId
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        name = Config.getJsonString(jsonObject, "name")
        garnishSponsor = Config.getJsonString(jsonObject, "garnishSponsor")
        garnishSponsorImage = Config.getJsonString(jsonObject, "garnishSponsorImage")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(name)
        dest.writeString(garnishSponsor)
        dest.writeString(garnishSponsorImage)
        dest.writeInt(fkUserId)
        dest.writeString(created)
        dest.writeString(updated)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        name = `in`.readString()
        garnishSponsor = `in`.readString()
        garnishSponsorImage = `in`.readString()
        fkUserId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<UserGarnish> {
        override fun createFromParcel(parcel: Parcel): UserGarnish {
            return UserGarnish(parcel)
        }

        override fun newArray(size: Int): Array<UserGarnish?> {
            return arrayOfNulls(size)
        }

        fun getAllGarnish(jsonElement: JsonElement): ArrayList<UserGarnish> {
            val userGarnishes = ArrayList<UserGarnish>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userGarnish = UserGarnish()
                    userGarnish.decodeJson(jsonArray[i].asJsonObject)
                    userGarnishes.add(userGarnish)
                }
            }
            return userGarnishes
        }

        fun getGarnish(jsonElement: JsonElement): UserGarnish? {
            if (jsonElement is JsonObject) {
                val jsonObject = jsonElement.getAsJsonObject()
                val userGarnish = UserGarnish()
                userGarnish.decodeJson(jsonObject)
                return userGarnish
            }
            return null
        }
    }
}