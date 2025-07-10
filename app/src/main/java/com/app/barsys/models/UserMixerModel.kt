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

@Entity(tableName = "user_mixers")
class UserMixerModel : Parcelable {
    @PrimaryKey(autoGenerate = true)
    var pId = 0

    @ColumnInfo(name = "id")
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "fkBrand")
    var fkBrand = 0

    @ColumnInfo(name = "fkNewBrand")
    var fkNewBrand = 0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "fkIngredientMixer")
    var fkIngredientMixer = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "type")
    var type: String? = null

    @Ignore
    var barcode: String? = null

    @Ignore
    var location: String? = null

    constructor()
    constructor(
        id: Int,
        name: String?,
        fkBrand: Int,
        fkNewBrand: Int,
        fkUserId: Int,
        fkIngredientMixer: Int,
        type: String?,
        barcode: String?,
        location: String?
    ) {
        this.id = id
        this.name = name
        this.fkBrand = fkBrand
        this.fkNewBrand = fkNewBrand
        this.fkUserId = fkUserId
        this.fkIngredientMixer = fkIngredientMixer
        this.type = type
        this.barcode = barcode
        this.location = location
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        name = Config.getJsonString(jsonObject, "name")
        fkBrand = Config.getJsonInt(jsonObject, "fkBrand")
        fkNewBrand = Config.getJsonInt(jsonObject, "fkNewBrand")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        fkIngredientMixer = Config.getJsonInt(jsonObject, "fkIngredientMixer")
        type = Config.getJsonString(jsonObject, "type")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(name)
        dest.writeInt(fkBrand)
        dest.writeInt(fkNewBrand)
        dest.writeInt(fkUserId)
        dest.writeInt(fkIngredientMixer)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeString(type)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        name = source.readString()
        fkBrand = source.readInt()
        fkNewBrand = source.readInt()
        fkUserId = source.readInt()
        fkIngredientMixer = source.readInt()
        created = source.readString()
        updated = source.readString()
        type = source.readString()
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        name = `in`.readString()
        fkBrand = `in`.readInt()
        fkNewBrand = `in`.readInt()
        fkUserId = `in`.readInt()
        fkIngredientMixer = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        type = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<UserMixerModel> {
        override fun createFromParcel(parcel: Parcel): UserMixerModel {
            return UserMixerModel(parcel)
        }

        override fun newArray(size: Int): Array<UserMixerModel?> {
            return arrayOfNulls(size)
        }

        fun getAllUserMixer(jsonElement: JsonElement): ArrayList<UserMixerModel> {
            val glasses = ArrayList<UserMixerModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val glass = UserMixerModel()
                    glass.decodeJson(jsonArray[i].asJsonObject)
                    glasses.add(glass)
                }
            }
            return glasses
        }

        fun getUserMixer(jsonElement: JsonElement): UserMixerModel? {
            if (jsonElement is JsonObject) {
                val glass = UserMixerModel()
                glass.decodeJson(jsonElement.getAsJsonObject())
                return glass
            }
            return null
        }
    }
}