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

@Entity(tableName = "recipeCountModel")
data class RecipeCountModel(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    @ColumnInfo(name = "fkRecipeDisp")
    var fkRecipeDisp: Int = 0,
    @ColumnInfo(name = "fkUserId")
    var fkUserId: Int = 0,
    @ColumnInfo(name = "count")
    var count: Int = 0,
    @ColumnInfo(name = "fkCustomRecipeDisp")
    var fkCustomRecipeDisp: Int = 0
) : Parcelable {

    constructor(fkRecipeDisp: Int, fkUserId: Int, count: Int) : this() {
        this.fkRecipeDisp = fkRecipeDisp
        this.fkUserId = fkUserId
        this.count = count
        this.fkCustomRecipeDisp = 0
    }

    constructor(fkRecipeDisp: Int, fkUserId: Int, count: Int, fkCustomRecipeDisp: Int) : this() {
        this.fkRecipeDisp = fkRecipeDisp
        this.fkUserId = fkUserId
        this.count = count
        this.fkCustomRecipeDisp = fkCustomRecipeDisp
    }

    private constructor(parcel: Parcel) : this(
        id = parcel.readInt(),
        fkRecipeDisp = parcel.readInt(),
        fkUserId = parcel.readInt(),
        count = parcel.readInt(),
        fkCustomRecipeDisp = parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(fkRecipeDisp)
        parcel.writeInt(fkUserId)
        parcel.writeInt(count)
        parcel.writeInt(fkCustomRecipeDisp)
    }

    override fun describeContents(): Int {
        return 0
    }

    fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        fkRecipeDisp = Config.getJsonInt(jsonObject, "fkRecipeDisp")
        count = Config.getJsonInt(jsonObject, "count")
        fkCustomRecipeDisp = Config.getJsonInt(jsonObject, "fkCustomRecipeDisp")
    }

    companion object CREATOR : Parcelable.Creator<RecipeCountModel> {
        override fun createFromParcel(parcel: Parcel): RecipeCountModel {
            return RecipeCountModel(parcel)
        }

        override fun newArray(size: Int): Array<RecipeCountModel?> {
            return arrayOfNulls(size)
        }

        fun getRecipeList(jsonElement: JsonElement): ArrayList<RecipeCountModel> {
            val addressModels = ArrayList<RecipeCountModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = RecipeCountModel()
                    addressModel.decodeJson(jsonArray.get(i).asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }
    }
}
