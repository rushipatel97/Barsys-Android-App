package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonElement
import com.google.gson.JsonObject
@Entity(tableName = "bars")
class BarsModel : Parcelable {

    @PrimaryKey
    var id: Int = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "slug")
    var slug: String? = null

    @ColumnInfo(name = "description")
    var description: String? = null

    @ColumnInfo(name = "image_url")
    var imageUrl: String? = null

    @ColumnInfo(name = "location")
    var location: String? = null

    @ColumnInfo(name = "recipe_count")
    var recipeCount: Int = 0

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        name = Config.getJsonString(jsonObject, "name")
        slug = Config.getJsonString(jsonObject, "slug")
        description = Config.getJsonString(jsonObject, "description")
        imageUrl = Config.getJsonString(jsonObject, "image_url")
        location = Config.getJsonString(jsonObject, "location")
        recipeCount = Config.getJsonInt(jsonObject, "recipe_count")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(name)
        dest.writeString(slug)
        dest.writeString(description)
        dest.writeString(imageUrl)
        dest.writeString(location)
        dest.writeInt(recipeCount)
    }

    constructor()

    protected constructor(parcel: Parcel) : this() {
        id = parcel.readInt()
        name = parcel.readString()
        slug = parcel.readString()
        description = parcel.readString()
        imageUrl = parcel.readString()
        location = parcel.readString()
        recipeCount = parcel.readInt()
    }

    companion object CREATOR : Parcelable.Creator<BarsModel> {
        override fun createFromParcel(parcel: Parcel): BarsModel {
            return BarsModel(parcel)
        }

        override fun newArray(size: Int): Array<BarsModel?> {
            return arrayOfNulls(size)
        }

        fun getBarsList(jsonElement: JsonElement): ArrayList<BarsModel> {
            val barModels = ArrayList<BarsModel>()
            val rootObject = jsonElement.asJsonObject
            val jsonArray = rootObject.getAsJsonArray("data")
            for (i in 0 until jsonArray.size()) {
                val barModel = BarsModel()
                barModel.decodeJson(jsonArray[i].asJsonObject)
                barModels.add(barModel)
            }
            return barModels
        }
    }
}
