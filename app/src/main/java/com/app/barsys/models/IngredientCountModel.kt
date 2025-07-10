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

@Entity(tableName = "ingredientCountModel")
data class IngredientCountModel(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    @ColumnInfo(name = "fkIngredientBase")
    var fkIngredientBase: Int = 0,
    @ColumnInfo(name = "fkIngredientMixer")
    var fkIngredientMixer: Int = 0,
    @ColumnInfo(name = "fkIngredientGarnish")
    var fkIngredientGarnish: Int = 0,
    @ColumnInfo(name = "fkUserId")
    var fkUserId: Int = 0,
    @ColumnInfo(name = "count")
    var count: Int = 0
) : Parcelable {

    constructor(
        fkIngredientBase: Int,
        fkIngredientMixer: Int,
        fkIngredientGarnish: Int,
        fkUserId: Int,
        count: Int
    ) : this(
        0, fkIngredientBase, fkIngredientMixer, fkIngredientGarnish, fkUserId, count
    )

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(fkIngredientBase)
        parcel.writeInt(fkIngredientMixer)
        parcel.writeInt(fkIngredientGarnish)
        parcel.writeInt(fkUserId)
        parcel.writeInt(count)
    }

    override fun describeContents(): Int {
        return 0
    }

    fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        fkIngredientBase = Config.getJsonInt(jsonObject, "fkIngredientBase")
        count = Config.getJsonInt(jsonObject, "count")
        fkIngredientMixer = Config.getJsonInt(jsonObject, "fkIngredientMixer")
        fkIngredientGarnish = Config.getJsonInt(jsonObject, "fkIngredientGarnish")
    }

    companion object CREATOR : Parcelable.Creator<IngredientCountModel> {
        override fun createFromParcel(parcel: Parcel): IngredientCountModel {
            return IngredientCountModel(parcel)
        }

        override fun newArray(size: Int): Array<IngredientCountModel?> {
            return arrayOfNulls(size)
        }

        fun getIngredientList(jsonElement: JsonElement): ArrayList<IngredientCountModel> {
            val ingredientModels = ArrayList<IngredientCountModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.asJsonArray
                for (i in 0 until jsonArray.size()) {
                    val ingredientModel = IngredientCountModel()
                    ingredientModel.decodeJson(jsonArray.get(i).asJsonObject)
                    ingredientModels.add(ingredientModel)
                }
            }
            return ingredientModels
        }
    }
}
