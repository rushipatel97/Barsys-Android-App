package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonObject
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

@Entity(tableName = "user_ingredients_garnish")
class UserCuratedIngredientsGarnishModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "fkCustomRecipeDisp")
    var fkCustomRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientGarnish")
    var fkIngredientGarnish = 0

    @ColumnInfo(name = "fkNewIngredientGarnish")
    var fkNewIngredientGarnish = 0

    @ColumnInfo(name = "garnishQuantValue")
    var garnishQuantValue: String? = null

    @ColumnInfo(name = "garnishQuantMetric")
    var garnishQuantMetric: String? = null

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "isRequiredExtra")
    @field:SerializedName("isRequiredExtra")
    var requiredExtra = 0

    @Ignore
    var user_new_ingredient_garnish: UserGarnish? = null

    constructor()
    constructor(
        id: Int, fkCustomRecipeDisp: Int, fkIngredientGarnish: Int,
        fkNewIngredientGarnish: Int, garnishQuantValue: String?, garnishQuantMetric: String?,
        fkUserId: Int, user_new_ingredient_garnish: UserGarnish?, requiredExtra: Int
    ) {
        this.id = id
        this.fkCustomRecipeDisp = fkCustomRecipeDisp
        this.fkIngredientGarnish = fkIngredientGarnish
        this.fkNewIngredientGarnish = fkNewIngredientGarnish
        this.garnishQuantValue = garnishQuantValue
        this.garnishQuantMetric = garnishQuantMetric
        this.fkUserId = fkUserId
        this.user_new_ingredient_garnish = user_new_ingredient_garnish
        this.requiredExtra = requiredExtra
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        fkCustomRecipeDisp = getJsonInt(jsonObject, "fkCustomRecipeDisp")
        fkIngredientGarnish = getJsonInt(jsonObject, "fkIngredientGarnish")
        fkNewIngredientGarnish = getJsonInt(jsonObject, "fkNewIngredientGarnish")
        garnishQuantValue = getJsonString(jsonObject, "garnishQuantValue")
        garnishQuantMetric = getJsonString(jsonObject, "garnishQuantMetric")
        fkUserId = getJsonInt(jsonObject, "fkUserId")
        requiredExtra = getJsonInt(jsonObject, "isRequiredExtra")
        val userNewIngredientGarnish: JsonObject? =
            getJsonObject(jsonObject, "user_new_ingredient_garnish")
        if (userNewIngredientGarnish != null) {
            user_new_ingredient_garnish = UserGarnish.getGarnish(userNewIngredientGarnish)
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkCustomRecipeDisp)
        dest.writeInt(fkIngredientGarnish)
        dest.writeInt(fkNewIngredientGarnish)
        dest.writeInt(requiredExtra)
        dest.writeString(garnishQuantValue)
        dest.writeString(garnishQuantMetric)
        dest.writeInt(fkUserId)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeParcelable(user_new_ingredient_garnish, flags)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        fkCustomRecipeDisp = `in`.readInt()
        fkIngredientGarnish = `in`.readInt()
        fkNewIngredientGarnish = `in`.readInt()
        requiredExtra = `in`.readInt()
        garnishQuantValue = `in`.readString()
        garnishQuantMetric = `in`.readString()
        fkUserId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        user_new_ingredient_garnish = `in`.readParcelable(UserGarnish::class.java.getClassLoader())
    }

    companion object CREATOR : Parcelable.Creator<UserCuratedIngredientsGarnishModel> {
        override fun createFromParcel(parcel: Parcel): UserCuratedIngredientsGarnishModel {
            return UserCuratedIngredientsGarnishModel(parcel)
        }

        override fun newArray(size: Int): Array<UserCuratedIngredientsGarnishModel?> {
            return arrayOfNulls(size)
        }

        fun getCuratedUserIngredientsGarnish(jsonElement: JsonElement): ArrayList<UserCuratedIngredientsGarnishModel> {
            val userCuratedIngredientsGarnishModels =
                ArrayList<UserCuratedIngredientsGarnishModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userIngredient = UserCuratedIngredientsGarnishModel()
                    userIngredient.decodeJson(jsonArray[i].asJsonObject)
                    userCuratedIngredientsGarnishModels.add(userIngredient)
                }
            }
            return userCuratedIngredientsGarnishModels
        }
    }
}
