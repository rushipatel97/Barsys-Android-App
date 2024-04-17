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

@Entity(tableName = "ingredients_garnish")
class CuratedIngredientsGarnishModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "fkRecipeDisp")
    var fkRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientGarnish")
    var fkIngredientGarnish = 0

    @ColumnInfo(name = "fkNewIngredientGarnish")
    var fkNewIngredientGarnish = 0

    @ColumnInfo(name = "garnishQuantValue")
    var garnishQuantValue = 0.0

    @ColumnInfo(name = "garnishQuantMetric")
    var garnishQuantMetric = 0

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

    @ColumnInfo(name = "lastModifiedByAdminId")
    var lastModifiedByAdminId = 0

    @ColumnInfo(name = "isRequiredExtra")
    var requiredExtra = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @Ignore
    var name: String? = null

    @Ignore
    var garnishQuantMetricName: String? = null

    @Ignore
    var finalName: String? = null
    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fkRecipeDisp = Config.getJsonInt(jsonObject, "fkRecipeDisp")
        fkIngredientGarnish = Config.getJsonInt(jsonObject, "fkIngredientGarnish")
        fkNewIngredientGarnish = Config.getJsonInt(jsonObject, "fkNewIngredientGarnish")
        garnishQuantValue = Config.getJsonDouble(jsonObject, "garnishQuantValue")
        garnishQuantMetric = Config.getJsonInt(jsonObject, "garnishQuantMetric")
        addedByAdminId = Config.getJsonInt(jsonObject, "addedByAdminId")
        lastModifiedByAdminId = Config.getJsonInt(jsonObject, "lastModifiedByAdminId")
        requiredExtra = Config.getJsonInt(jsonObject, "isRequiredExtra")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkRecipeDisp)
        dest.writeInt(fkIngredientGarnish)
        dest.writeInt(fkNewIngredientGarnish)
        dest.writeDouble(garnishQuantValue)
        dest.writeInt(addedByAdminId)
        dest.writeInt(lastModifiedByAdminId)
        dest.writeInt(requiredExtra)
        dest.writeInt(garnishQuantMetric)
        dest.writeString(created)
        dest.writeString(updated)
    }

    constructor()
    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        fkRecipeDisp = `in`.readInt()
        fkIngredientGarnish = `in`.readInt()
        fkNewIngredientGarnish = `in`.readInt()
        garnishQuantValue = `in`.readDouble()
        addedByAdminId = `in`.readInt()
        lastModifiedByAdminId = `in`.readInt()
        requiredExtra = `in`.readInt()
        garnishQuantMetric = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<CuratedIngredientsGarnishModel> {
        override fun createFromParcel(parcel: Parcel): CuratedIngredientsGarnishModel {
            return CuratedIngredientsGarnishModel(parcel)
        }

        override fun newArray(size: Int): Array<CuratedIngredientsGarnishModel?> {
            return arrayOfNulls(size)
        }

        fun getAllIngredientsGarnish(jsonElement: JsonElement): ArrayList<CuratedIngredientsGarnishModel> {
            val curatedIngredientsGarnishModels = ArrayList<CuratedIngredientsGarnishModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val curatedIngredientsGarnishModel = CuratedIngredientsGarnishModel()
                    curatedIngredientsGarnishModel.decodeJson(jsonArray[i].asJsonObject)
                    curatedIngredientsGarnishModels.add(curatedIngredientsGarnishModel)
                }
            }
            return curatedIngredientsGarnishModels
        }
    }
}
