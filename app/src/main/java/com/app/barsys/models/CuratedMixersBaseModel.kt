package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getJsonDouble
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "ingredients_mixer")
class CuratedMixersBaseModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "fkRecipeDisp")
    var fkRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientMixer")
    var fkIngredientMixer = 0

    @ColumnInfo(name = "fkNewIngredientMixer")
    var fkNewIngredientMixer = 0

    @ColumnInfo(name = "mixerQuantValue")
    var mixerQuantValue = 0.0

    @ColumnInfo(name = "isRequiredExtra")
    var requiredExtra = 0

    @ColumnInfo(name = "fkSearchBrandIngredientMixerSearchMapping")
    var fkSearchBrandIngredientMixerSearchMapping = 0

    @ColumnInfo(name = "mixerQuantMetric")
    var mixerQuantMetric: String? = null

    @ColumnInfo(name = "fkPublishedBy")
    var fkPublishedBy = 0

    @ColumnInfo(name = "fkSponsor")
    var fkSponsor = 0

    @ColumnInfo(name = "isOptional")
    var optional = 0

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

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
    var isInMyBar = false
    fun decodeJson(jsonObject: JsonObject?) {
        id = getJsonInt(jsonObject, "id")
        fkRecipeDisp = getJsonInt(jsonObject, "fkRecipeDisp")
        fkIngredientMixer = getJsonInt(jsonObject, "fkIngredientMixer")
        fkNewIngredientMixer = getJsonInt(jsonObject, "fkNewIngredientMixer")
        mixerQuantValue = getJsonDouble(jsonObject, "mixerQuantValue")
        requiredExtra = getJsonInt(jsonObject, "isRequiredExtra")
        mixerQuantMetric = getJsonString(jsonObject, "mixerQuantMetric")
        fkPublishedBy = getJsonInt(jsonObject, "fkPublishedBy")
        fkSponsor = getJsonInt(jsonObject, "fkSponsor")
        fkSearchBrandIngredientMixerSearchMapping =
            getJsonInt(jsonObject, "fkSearchBrandIngredientMixerSearchMapping")
        optional = getJsonInt(jsonObject, "isOptional")
        addedByAdminId = getJsonInt(jsonObject, "addedByAdminId")
        lastModifiedByAdminId = getJsonInt(jsonObject, "lastModifiedByAdminId")
        name = getJsonString(jsonObject, "name")
        created = getJsonString(jsonObject, "created")
        updated = getJsonString(jsonObject, "updated")
        brand = Config.getJsonString(jsonObject, "brand")
        brandIcon = Config.getJsonString(jsonObject, "brandIcon")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkRecipeDisp)
        dest.writeInt(fkIngredientMixer)
        dest.writeInt(fkNewIngredientMixer)
        dest.writeDouble(mixerQuantValue)
        dest.writeInt(requiredExtra)
        dest.writeString(mixerQuantMetric)
        dest.writeInt(fkPublishedBy)
        dest.writeInt(fkSponsor)
        dest.writeInt(fkSearchBrandIngredientMixerSearchMapping)
        dest.writeInt(optional)
        dest.writeInt(addedByAdminId)
        dest.writeInt(lastModifiedByAdminId)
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
        fkIngredientMixer = `in`.readInt()
        fkNewIngredientMixer = `in`.readInt()
        mixerQuantValue = `in`.readDouble()
        requiredExtra = `in`.readInt()
        mixerQuantMetric = `in`.readString()
        fkPublishedBy = `in`.readInt()
        fkSponsor = `in`.readInt()
        fkSearchBrandIngredientMixerSearchMapping = `in`.readInt()
        optional = `in`.readInt()
        addedByAdminId = `in`.readInt()
        lastModifiedByAdminId = `in`.readInt()
        name = `in`.readString()
        created = `in`.readString()
        updated = `in`.readString()
        brand = `in`.readString()
        brandIcon = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<CuratedMixersBaseModel> {
        override fun createFromParcel(parcel: Parcel): CuratedMixersBaseModel {
            return CuratedMixersBaseModel(parcel)
        }

        override fun newArray(size: Int): Array<CuratedMixersBaseModel?> {
            return arrayOfNulls(size)
        }

        fun getAllMixers(jsonElement: JsonElement): ArrayList<CuratedMixersBaseModel> {
            val curatedIngredientsBaseModels = ArrayList<CuratedMixersBaseModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val curatedIngredientsBaseModel = CuratedMixersBaseModel()
                    curatedIngredientsBaseModel.decodeJson(jsonArray[i].asJsonObject)
                    curatedIngredientsBaseModels.add(curatedIngredientsBaseModel)
                }
            }
            return curatedIngredientsBaseModels
        }
    }
}
