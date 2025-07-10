package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "user_ingredients")
class UserIngredients : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "brandName")
    var brandName: String? = null

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @Ignore
    var fkBrand = 0

    @Ignore
    var fkNewBrand = 0

    @Ignore
    var fkIngredientBase = 0

    constructor()
    constructor(
        id: Int,
        name: String?,
        fkBrand: Int,
        fkNewBrand: Int,
        fkUserId: Int,
        fkIngredientBase: Int
    ) {
        this.id = id
        this.name = name
        this.fkBrand = fkBrand
        this.fkNewBrand = fkNewBrand
        this.fkUserId = fkUserId
        this.fkIngredientBase = fkIngredientBase
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        name = Config.getJsonString(jsonObject, "name")
        brandName = Config.getJsonString(jsonObject, "brandName")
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
        dest.writeString(brandName)
        dest.writeInt(fkUserId)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeInt(fkBrand)
        dest.writeInt(fkNewBrand)
        dest.writeInt(fkIngredientBase)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        name = `in`.readString()
        brandName = `in`.readString()
        fkUserId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        fkBrand = `in`.readInt()
        fkNewBrand = `in`.readInt()
        fkIngredientBase = `in`.readInt()
    }

    companion object CREATOR : Parcelable.Creator<UserIngredients> {
        override fun createFromParcel(parcel: Parcel): UserIngredients {
            return UserIngredients(parcel)
        }

        override fun newArray(size: Int): Array<UserIngredients?> {
            return arrayOfNulls(size)
        }

        fun getUserIngredients(jsonElement: JsonElement): ArrayList<UserIngredients> {
            val userIngredients = ArrayList<UserIngredients>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userIngredient = UserIngredients()
                    userIngredient.decodeJson(jsonArray[i].asJsonObject)
                    userIngredients.add(userIngredient)
                }
            }
            return userIngredients
        }

        fun getUserIngredient(jsonElement: JsonElement): UserIngredients? {
            if (jsonElement is JsonObject) {
                val jsonObject = jsonElement.getAsJsonObject()
                val userIngredient = UserIngredients()
                userIngredient.decodeJson(jsonObject)
                return userIngredient
            }
            return null
        }
    }
}