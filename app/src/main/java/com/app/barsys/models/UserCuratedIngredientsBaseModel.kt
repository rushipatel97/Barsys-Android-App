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

@Entity(tableName = "user_ingredients_base")
class UserCuratedIngredientsBaseModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "inputUserName")
    var inputUserName: String? = null

    @ColumnInfo(name = "fkCustomRecipeDisp")
    var fkCustomRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientBase")
    var fkIngredientBase = 0

    @ColumnInfo(name = "fkNewIngredientBase")
    var fkNewIngredientBase = 0

    @ColumnInfo(name = "baseQuantValue")
    var baseQuantValue: String? = null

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
    var baseQuantMetric: String? = null

    @Ignore
    var user_new_ingredient_base: UserIngredients? = null

    @Ignore
    var count = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    constructor()
    constructor(
        id: Int, inputUserName: String?, fkCustomRecipeDisp: Int,
        fkIngredientBase: Int, fkNewIngredientBase: Int, baseQuantValue: String?,
        fkUserId: Int, baseQuantMetric: String?, fkBrand: Int, fkNewBrand: Int,
        user_new_ingredient_base: UserIngredients?
    ) {
        this.id = id
        this.inputUserName = inputUserName
        this.fkCustomRecipeDisp = fkCustomRecipeDisp
        this.fkIngredientBase = fkIngredientBase
        this.fkNewIngredientBase = fkNewIngredientBase
        this.baseQuantValue = baseQuantValue
        this.fkBrand = fkBrand
        this.fkNewBrand = fkNewBrand
        this.fkUserId = fkUserId
        this.baseQuantMetric = baseQuantMetric
        this.user_new_ingredient_base = user_new_ingredient_base
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        inputUserName = getJsonString(jsonObject, "inputUserName")
        fkCustomRecipeDisp = getJsonInt(jsonObject, "fkCustomRecipeDisp")
        fkIngredientBase = getJsonInt(jsonObject, "fkIngredientBase")
        fkNewIngredientBase = getJsonInt(jsonObject, "fkNewIngredientBase")
        baseQuantValue = getJsonString(jsonObject, "baseQuantValue")
        fkUserId = getJsonInt(jsonObject, "fkUserId")
        val userNewIngredientBase: JsonObject =
            getJsonObject(jsonObject, "user_new_ingredient_base")!!
        if (userNewIngredientBase != null) {
            user_new_ingredient_base = UserIngredients.getUserIngredient(userNewIngredientBase)
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(inputUserName)
        dest.writeInt(fkCustomRecipeDisp)
        dest.writeInt(fkIngredientBase)
        dest.writeInt(fkNewIngredientBase)
        dest.writeString(baseQuantValue)
        dest.writeInt(fkUserId)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeInt(fkBrand)
        dest.writeInt(fkNewBrand)
        dest.writeString(baseQuantMetric)
        dest.writeParcelable(user_new_ingredient_base, flags)
        dest.writeString(name)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        inputUserName = `in`.readString()
        fkCustomRecipeDisp = `in`.readInt()
        fkIngredientBase = `in`.readInt()
        fkNewIngredientBase = `in`.readInt()
        baseQuantValue = `in`.readString()
        fkUserId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        fkBrand = `in`.readInt()
        fkNewBrand = `in`.readInt()
        baseQuantMetric = `in`.readString()
        user_new_ingredient_base = `in`.readParcelable(UserIngredients::class.java.getClassLoader())
        name = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<UserCuratedIngredientsBaseModel> {
        override fun createFromParcel(parcel: Parcel): UserCuratedIngredientsBaseModel {
            return UserCuratedIngredientsBaseModel(parcel)
        }

        override fun newArray(size: Int): Array<UserCuratedIngredientsBaseModel?> {
            return arrayOfNulls(size)
        }

        fun getCuratedUserIngredientsBase(jsonElement: JsonElement): ArrayList<UserCuratedIngredientsBaseModel> {
            val userCuratedIngredientsBaseModels = ArrayList<UserCuratedIngredientsBaseModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userIngredient = UserCuratedIngredientsBaseModel()
                    userIngredient.decodeJson(jsonArray[i].asJsonObject)
                    userCuratedIngredientsBaseModels.add(userIngredient)
                }
            }
            return userCuratedIngredientsBaseModels
        }
    }
}
