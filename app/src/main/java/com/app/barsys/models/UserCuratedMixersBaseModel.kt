package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config.Companion.getJsonDouble
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonObject
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "user_mixers_base")
class UserCuratedMixersBaseModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "inputUserName")
    var inputUserName: String? = null

    @ColumnInfo(name = "fkCustomRecipeDisp")
    var fkCustomRecipeDisp = 0

    @ColumnInfo(name = "fkIngredientMixer")
    var fkIngredientMixer = 0

    @ColumnInfo(name = "fkNewIngredientMixer")
    var fkNewIngredientMixer = 0

    @ColumnInfo(name = "mixerQuantValue")
    var mixerQuantValue = 0.0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "mixerQuantMetric")
    var mixerQuantMetric: String? = null

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @Ignore
    var fkBrand = 0

    @Ignore
    var fkNewBrand = 0

    @Ignore
    var count = 0

    @Ignore
    var user_new_ingredient_mixer: UserMixerModel? = null

    @ColumnInfo(name = "name")
    var name: String? = null

    constructor()
    constructor(
        id: Int, inputUserName: String?, fkCustomRecipeDisp: Int,
        fkIngredientMixer: Int, fkNewIngredientMixer: Int,
        mixerQuantValue: Double, fkUserId: Int, mixerQuantMetric: String?,
        fkBrand: Int, fkNewBrand: Int, user_new_ingredient_mixer: UserMixerModel?
    ) {
        this.id = id
        this.inputUserName = inputUserName
        this.fkCustomRecipeDisp = fkCustomRecipeDisp
        this.fkIngredientMixer = fkIngredientMixer
        this.fkNewIngredientMixer = fkNewIngredientMixer
        this.mixerQuantValue = mixerQuantValue
        this.fkUserId = fkUserId
        this.mixerQuantMetric = mixerQuantMetric
        this.fkBrand = fkBrand
        this.fkNewBrand = fkNewBrand
        this.user_new_ingredient_mixer = user_new_ingredient_mixer
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        inputUserName = getJsonString(jsonObject, "inputUserName")
        fkCustomRecipeDisp = getJsonInt(jsonObject, "fkCustomRecipeDisp")
        fkIngredientMixer = getJsonInt(jsonObject, "fkIngredientMixer")
        fkNewIngredientMixer = getJsonInt(jsonObject, "fkNewIngredientMixer")
        mixerQuantValue = getJsonDouble(jsonObject, "mixerQuantValue")
        mixerQuantMetric = getJsonString(jsonObject, "mixerQuantMetric")
        fkUserId = getJsonInt(jsonObject, "fkUserId")
        val userNewIngredientMixer: JsonObject =
            getJsonObject(jsonObject, "user_new_ingredient_mixer")!!
        if (userNewIngredientMixer != null) {
            user_new_ingredient_mixer = UserMixerModel.getUserMixer(userNewIngredientMixer)
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(inputUserName)
        dest.writeInt(fkCustomRecipeDisp)
        dest.writeInt(fkIngredientMixer)
        dest.writeInt(fkNewIngredientMixer)
        dest.writeDouble(mixerQuantValue)
        dest.writeInt(fkUserId)
        dest.writeString(mixerQuantMetric)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeInt(fkBrand)
        dest.writeInt(fkNewBrand)
        dest.writeParcelable(user_new_ingredient_mixer, flags)
        dest.writeString(name)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        inputUserName = `in`.readString()
        fkCustomRecipeDisp = `in`.readInt()
        fkIngredientMixer = `in`.readInt()
        fkNewIngredientMixer = `in`.readInt()
        mixerQuantValue = `in`.readDouble()
        fkUserId = `in`.readInt()
        mixerQuantMetric = `in`.readString()
        created = `in`.readString()
        updated = `in`.readString()
        fkBrand = `in`.readInt()
        fkNewBrand = `in`.readInt()
        user_new_ingredient_mixer = `in`.readParcelable(UserMixerModel::class.java.getClassLoader())
        name = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<UserCuratedMixersBaseModel> {
        override fun createFromParcel(parcel: Parcel): UserCuratedMixersBaseModel {
            return UserCuratedMixersBaseModel(parcel)
        }

        override fun newArray(size: Int): Array<UserCuratedMixersBaseModel?> {
            return arrayOfNulls(size)
        }

        fun getCuratedUserMixersBase(jsonElement: JsonElement): ArrayList<UserCuratedMixersBaseModel> {
            val userCuratedIngredientsBaseModels = ArrayList<UserCuratedMixersBaseModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userIngredient = UserCuratedMixersBaseModel()
                    userIngredient.decodeJson(jsonArray[i].asJsonObject)
                    userCuratedIngredientsBaseModels.add(userIngredient)
                }
            }
            return userCuratedIngredientsBaseModels
        }
    }
}
