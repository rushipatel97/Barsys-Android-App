package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.models.UserCuratedIngredientsBaseModel.CREATOR.getCuratedUserIngredientsBase
import com.app.barsys.models.UserCuratedIngredientsGarnishModel.CREATOR.getCuratedUserIngredientsGarnish
import com.app.barsys.models.UserCuratedMixersBaseModel.CREATOR.getCuratedUserMixersBase
import com.app.barsys.utils.Config.getJsonArray
import com.app.barsys.utils.Config.getJsonInt
import com.app.barsys.utils.Config.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "user_receipe")
class UserRecipeModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "description")
    var description: String? = null

    @ColumnInfo(name = "image")
    var image: String? = null

    @ColumnInfo(name = "fkIngrediendGlass")
    var fkIngrediendGlass = 0

    @ColumnInfo(name = "fkIngredientIce")
    var fkIngredientIce = 0

    @ColumnInfo(name = "iceQuantValue")
    var iceQuantValue = 0

    @ColumnInfo(name = "additionalInstrucutions")
    var additionalInstrucutions: String? = null

    @ColumnInfo(name = "hasTags")
    var hasTags = 0

    @ColumnInfo(name = "tagName")
    var tagName: String? = null

    @ColumnInfo(name = "hasNewTechnique")
    var hasNewTechnique = 0

    @ColumnInfo(name = "mixTechnique")
    var mixTechnique = 0

    @ColumnInfo(name = "fkNewTechnique")
    var fkNewTechnique = 0

    @ColumnInfo(name = "byMixologist")
    var byMixologist = 0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "authorName")
    var authorName: String? = null

    @ColumnInfo(name = "isLikedByYou")
    var isLikedByYou = 0

    @Ignore
    var userCuratedIngredientsBaseModels: List<UserCuratedIngredientsBaseModel> =
        ArrayList<UserCuratedIngredientsBaseModel>()

    @Ignore
    var userCuratedIngredientsGarnishModels: List<UserCuratedIngredientsGarnishModel> =
        ArrayList<UserCuratedIngredientsGarnishModel>()

    @Ignore
    var userCuratedMixersBaseModels: List<UserCuratedMixersBaseModel> =
        ArrayList<UserCuratedMixersBaseModel>()

    @ColumnInfo(name = "recipesIngredients")
    var recipesIngredients: String? = ""
    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        name = getJsonString(jsonObject, "name")
        description = getJsonString(jsonObject, "description")
        image = getJsonString(jsonObject, "image")
        fkIngrediendGlass = getJsonInt(jsonObject, "fkIngrediendGlass")
        fkIngredientIce = getJsonInt(jsonObject, "fkIngredientIce")
        iceQuantValue = getJsonInt(jsonObject, "iceQuantValue")
        additionalInstrucutions = getJsonString(jsonObject, "additionalInstrucutions")
        hasTags = getJsonInt(jsonObject, "hasTags")
        tagName = getJsonString(jsonObject, "tagName")
        authorName = getJsonString(jsonObject, "authorName")
        hasNewTechnique = getJsonInt(jsonObject, "hasNewTechnique")
        mixTechnique = getJsonInt(jsonObject, "mixTechnique")
        fkNewTechnique = getJsonInt(jsonObject, "fkNewTechnique")
        fkUserId = getJsonInt(jsonObject, "fkUserId")
        isLikedByYou = getJsonInt(jsonObject, "isLikedByYou")
        byMixologist = getJsonInt(jsonObject, "byMixologist")
        val custom_recipe_ingredient_base: JsonArray =
            getJsonArray(jsonObject, "custom_recipe_ingredient_base")!!
        if (custom_recipe_ingredient_base != null) {
            userCuratedIngredientsBaseModels =
                getCuratedUserIngredientsBase(custom_recipe_ingredient_base)
        }
        val custom_recipe_ingredient_garnish: JsonArray =
            getJsonArray(jsonObject, "custom_recipe_ingredient_garnish")!!
        if (custom_recipe_ingredient_garnish != null) {
            userCuratedIngredientsGarnishModels =
                getCuratedUserIngredientsGarnish(custom_recipe_ingredient_garnish)
        }
        val custom_recipe_ingredient_mixer: JsonArray =
            getJsonArray(jsonObject, "custom_recipe_ingredient_mixer")!!
        if (custom_recipe_ingredient_mixer != null) {
            userCuratedMixersBaseModels = getCuratedUserMixersBase(custom_recipe_ingredient_mixer)
        }
    }

    constructor()

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(name)
        dest.writeString(description)
        dest.writeString(image)
        dest.writeInt(fkIngrediendGlass)
        dest.writeInt(fkIngredientIce)
        dest.writeInt(iceQuantValue)
        dest.writeString(additionalInstrucutions)
        dest.writeInt(hasTags)
        dest.writeString(tagName)
        dest.writeInt(hasNewTechnique)
        dest.writeInt(mixTechnique)
        dest.writeInt(fkNewTechnique)
        dest.writeInt(byMixologist)
        dest.writeInt(fkUserId)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeString(authorName)
        dest.writeInt(isLikedByYou)
        dest.writeTypedList(userCuratedIngredientsBaseModels)
        dest.writeTypedList(userCuratedIngredientsGarnishModels)
        dest.writeTypedList(userCuratedMixersBaseModels)
        dest.writeString(recipesIngredients)
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        name = `in`.readString()
        description = `in`.readString()
        image = `in`.readString()
        fkIngrediendGlass = `in`.readInt()
        fkIngredientIce = `in`.readInt()
        iceQuantValue = `in`.readInt()
        additionalInstrucutions = `in`.readString()
        hasTags = `in`.readInt()
        tagName = `in`.readString()
        hasNewTechnique = `in`.readInt()
        mixTechnique = `in`.readInt()
        fkNewTechnique = `in`.readInt()
        byMixologist = `in`.readInt()
        fkUserId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        authorName = `in`.readString()
        isLikedByYou = `in`.readInt()
        userCuratedIngredientsBaseModels =
            `in`.createTypedArrayList<UserCuratedIngredientsBaseModel>(
                UserCuratedIngredientsBaseModel.CREATOR
            )!!
        userCuratedIngredientsGarnishModels =
            `in`.createTypedArrayList<UserCuratedIngredientsGarnishModel>(
                UserCuratedIngredientsGarnishModel.CREATOR
            )!!
        userCuratedMixersBaseModels =
            `in`.createTypedArrayList<UserCuratedMixersBaseModel>(UserCuratedMixersBaseModel.CREATOR)!!
        recipesIngredients = `in`.readString()
    }

    companion object CREATOR : Parcelable.Creator<UserRecipeModel> {
        override fun createFromParcel(parcel: Parcel): UserRecipeModel {
            return UserRecipeModel(parcel)
        }

        override fun newArray(size: Int): Array<UserRecipeModel?> {
            return arrayOfNulls(size)
        }

        fun getAllUserRecipe(jsonElement: JsonElement): ArrayList<UserRecipeModel> {
            val userRecipeModels = ArrayList<UserRecipeModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val userRecipeModel = UserRecipeModel()
                    userRecipeModel.decodeJson(jsonArray[i].asJsonObject)
                    userRecipeModels.add(userRecipeModel)
                }
            }
            return userRecipeModels
        }

        fun getUserRecipe(jsonElement: JsonElement): UserRecipeModel? {
            if (jsonElement is JsonObject) {
                val jsonObject = jsonElement.getAsJsonObject()
                val userRecipeModel = UserRecipeModel()
                userRecipeModel.decodeJson(jsonObject)
                return userRecipeModel
            }
            return null
        }
    }
}
