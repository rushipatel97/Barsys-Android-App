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

@Entity(tableName = "ingredients_base")
class CuratedIngredientsBaseModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "fkRecipeDisp")
    var fkRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientBase")
    var fkIngredientBase = 0

    @ColumnInfo(name = "fkNewIngredientBase")
    var fkNewIngredientBase = 0

    @ColumnInfo(name = "baseQuantValue")
    var baseQuantValue = 0.0

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

    @ColumnInfo(name = "fkSearchBrandIngredientBaseSearchMapping")
    var fkSearchBrandIngredientBaseSearchMapping = 0

    @ColumnInfo(name = "lastModifiedByAdminId")
    var lastModifiedByAdminId = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "brand")
    var brand: String? = null

    @ColumnInfo(name = "brandIcon")
    var brandIcon: String? = null

    @Ignore
    var inMyBar = false

    @Ignore
    var recipeName = ArrayList<String>()

    @Ignore
    var baseQuantMetric: String? = null

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fkRecipeDisp = Config.getJsonInt(jsonObject, "fkRecipeDisp")
        fkIngredientBase = Config.getJsonInt(jsonObject, "fkIngredientBase")
        fkNewIngredientBase = Config.getJsonInt(jsonObject, "fkNewIngredientBase")
        baseQuantValue = Config.getJsonDouble(jsonObject, "baseQuantValue")
        fkSearchBrandIngredientBaseSearchMapping =
            Config.getJsonInt(jsonObject, "fkSearchBrandIngredientBaseSearchMapping")
        addedByAdminId = Config.getJsonInt(jsonObject, "addedByAdminId")
        lastModifiedByAdminId = Config.getJsonInt(jsonObject, "lastModifiedByAdminId")
        name = Config.getJsonString(jsonObject, "name")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
        brand = Config.getJsonString(jsonObject, "brand")
        brandIcon = Config.getJsonString(jsonObject, "brandIcon")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkRecipeDisp)
        dest.writeInt(fkIngredientBase)
        dest.writeInt(fkNewIngredientBase)
        dest.writeDouble(baseQuantValue)
        dest.writeInt(addedByAdminId)
        dest.writeInt(lastModifiedByAdminId)
        dest.writeInt(fkSearchBrandIngredientBaseSearchMapping)
        dest.writeString(name)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeString(brand)
        dest.writeString(brandIcon)
    }

    constructor()
    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        fkRecipeDisp = `in`.readInt()
        fkIngredientBase = `in`.readInt()
        fkNewIngredientBase = `in`.readInt()
        baseQuantValue = `in`.readDouble()
        addedByAdminId = `in`.readInt()
        fkSearchBrandIngredientBaseSearchMapping = `in`.readInt()
        lastModifiedByAdminId = `in`.readInt()
        name = `in`.readString()
        created = `in`.readString()
        updated = `in`.readString()
        brand = `in`.readString()
        brandIcon = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<CuratedIngredientsBaseModel> {
        override fun createFromParcel(parcel: Parcel): CuratedIngredientsBaseModel {
            return CuratedIngredientsBaseModel(parcel)
        }

        override fun newArray(size: Int): Array<CuratedIngredientsBaseModel?> {
            return arrayOfNulls(size)
        }

        fun getAllIngredientsBase(jsonElement: JsonElement): ArrayList<CuratedIngredientsBaseModel> {
            val curatedIngredientsBaseModels = ArrayList<CuratedIngredientsBaseModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val curatedIngredientsBaseModel = CuratedIngredientsBaseModel()
                    curatedIngredientsBaseModel.decodeJson(jsonArray[i].asJsonObject)
                    curatedIngredientsBaseModels.add(curatedIngredientsBaseModel)
                }
            }
            return curatedIngredientsBaseModels
        }
    }
}
