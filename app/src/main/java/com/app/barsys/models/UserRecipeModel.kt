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
import com.app.barsys.utils.Config.Companion.getJsonArray
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "user_receipe")
class UserRecipeModel  {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String = ""

    @ColumnInfo(name = "description")
    var description: String = ""

    @ColumnInfo(name = "image")
    var image: String = ""

    @ColumnInfo(name = "fkIngrediendGlass")
    var fkIngrediendGlass = 0

    @ColumnInfo(name = "fkIngredientIce")
    var fkIngredientIce = 0

    @ColumnInfo(name = "iceQuantValue")
    var iceQuantValue = 0

    @ColumnInfo(name = "additionalInstrucutions")
    var additionalInstrucutions: String = ""

    @ColumnInfo(name = "hasTags")
    var hasTags = 0

    @ColumnInfo(name = "tagName")
    var tagName: String = ""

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

    @ColumnInfo(name = "likedByYou")
    var likedByYou = 0

    @ColumnInfo(name = "created")
    var created: String = ""

    @ColumnInfo(name = "updated")
    var updated: String = ""

    @ColumnInfo(name = "authorName")
    var authorName: String = ""

    @ColumnInfo(name = "is_zero_proof")
    var zero_proof: String = ""

    @ColumnInfo(name = "is_barsys_360_recipe")
    var barsys_360_recipe: String = ""

    @Ignore
    var userCuratedIngredientsBaseModels: ArrayList<UserCuratedIngredientsBaseModel> =
        ArrayList<UserCuratedIngredientsBaseModel>()

    @Ignore
    var userCuratedIngredientsGarnishModels: ArrayList<UserCuratedIngredientsGarnishModel> =
        ArrayList<UserCuratedIngredientsGarnishModel>()

    @Ignore
    var userCuratedMixersBaseModels: ArrayList<UserCuratedMixersBaseModel> =
        ArrayList<UserCuratedMixersBaseModel>()

    @ColumnInfo(name = "recipesIngredients")
    var recipesIngredients: String? = ""

    constructor()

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
        likedByYou = getJsonInt(jsonObject, "isLikedByYou")
        byMixologist = getJsonInt(jsonObject, "byMixologist")
        val custom_recipe_ingredient_base: JsonArray? =
            getJsonArray(jsonObject, "custom_recipe_ingredient_base")
        barsys_360_recipe = getJsonString(jsonObject, "is_barsys_360_recipe")
        zero_proof = getJsonString(jsonObject, "is_zero_proof")
        
        if (custom_recipe_ingredient_base != null) {
            userCuratedIngredientsBaseModels =
                getCuratedUserIngredientsBase(custom_recipe_ingredient_base)
        }
        val custom_recipe_ingredient_garnish: JsonArray? =
            getJsonArray(jsonObject, "custom_recipe_ingredient_garnish")
        if (custom_recipe_ingredient_garnish != null) {
            userCuratedIngredientsGarnishModels =
                getCuratedUserIngredientsGarnish(custom_recipe_ingredient_garnish)
        }
        val custom_recipe_ingredient_mixer: JsonArray? =
            getJsonArray(jsonObject, "custom_recipe_ingredient_mixer")
        if (custom_recipe_ingredient_mixer != null) {
            userCuratedMixersBaseModels = getCuratedUserMixersBase(custom_recipe_ingredient_mixer)
        }
    }

}
