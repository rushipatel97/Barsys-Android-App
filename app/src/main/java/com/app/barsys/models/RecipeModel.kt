package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.models.CuratedIngredientsBaseModel.CREATOR.getAllIngredientsBase
import com.app.barsys.models.CuratedIngredientsGarnishModel.CREATOR.getAllIngredientsGarnish
import com.app.barsys.models.CuratedMixersBaseModel.CREATOR.getAllMixers
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "receipe")
class RecipeModel {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String = ""

    @ColumnInfo(name = "description")
    var description: String = ""

    @ColumnInfo(name = "about")
    var about: String = ""

    @ColumnInfo(name = "image")
    var image: String = ""

    @ColumnInfo(name = "fkPublishedBy")
    var fkPublishedBy = 0

    @ColumnInfo(name = "fkVideoMapping")
    var fkVideoMapping = 0

    @ColumnInfo(name = "fkIngredientGlass")
    var fkIngredientGlass = 0

    @ColumnInfo(name = "fkIngredientIce")
    var fkIngredientIce = 0

    @ColumnInfo(name = "iceQuantValue")
    var iceQuantValue = 0.0

    @ColumnInfo(name = "additionalInstrucutions")
    var additionalInstrucutions: String = ""

    @ColumnInfo(name = "hasTags")
    var hasTags = 0

    @ColumnInfo(name = "tagName")
    var tagName: String = ""

    @ColumnInfo(name = "mixTechnique")
    var mixTechnique = 0

    @ColumnInfo(name = "mixTechniqueStr")
    var mixTechniqueStr: String = ""

    @ColumnInfo(name = "hasCurrentStatus")
    var hasCurrentStatus = 0

    @ColumnInfo(name = "currentStatus")
    var currentStatus: String = ""

    @ColumnInfo(name = "statusStartDate")
    var statusStartDate: Long = 0

    @ColumnInfo(name = "statusEndDate")
    var statusEndDate: Long = 0

    @ColumnInfo(name = "hasSponsor")
    var hasSponsor = 0

    @ColumnInfo(name = "sponsorName")
    var sponsorName: String = ""

    @ColumnInfo(name = "hasAuthor")
    var hasAuthor = 0

    @ColumnInfo(name = "authorProfession")
    var authorProfession: String = ""

    @ColumnInfo(name = "authorName")
    var authorName: String = ""

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

    @ColumnInfo(name = "lastModifiedByAdminId")
    var lastModifiedByAdminId = 0

    @ColumnInfo(name = "created")
    var created: String = ""

    @ColumnInfo(name = "updated")
    var updated: String = ""

    @ColumnInfo(name = "isLikedByYou")
    var likedByYou = 0

    @ColumnInfo(name = "likecount")
    var likecount = 0

    @ColumnInfo(name = "makecount")
    var makecount = 0

    @ColumnInfo(name = "recipesIngredients")
    var recipesIngredients: String? = ""

    @ColumnInfo(name = "slug")
    var slug: String = ""

    @Ignore
    var curatedIngredientsBaseModels: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

    @Ignore
    var curatedIngredientsGarnishModels: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

    @Ignore
    var curatedMixersBaseModels: ArrayList<CuratedMixersBaseModel> = ArrayList()

    @Ignore
    var isFromCreate = 0

    @Ignore
    var isCustom = 0

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        name = Config.getJsonString(jsonObject, "name")
        description = Config.getJsonString(jsonObject, "description")
        about = Config.getJsonString(jsonObject, "about")
        image = Config.getJsonString(jsonObject, "image")
        fkPublishedBy = Config.getJsonInt(jsonObject, "fkPublishedBy")
        fkIngredientGlass = Config.getJsonInt(jsonObject, "fkIngredientGlass")
        fkVideoMapping = Config.getJsonInt(jsonObject, "fkVideoMapping")
        fkIngredientIce = Config.getJsonInt(jsonObject, "fkIngredientIce")
        iceQuantValue = Config.getJsonDouble(jsonObject, "iceQuantValue")
        additionalInstrucutions = Config.getJsonString(jsonObject, "additionalInstrucutions")
        hasTags = Config.getJsonInt(jsonObject, "hasTags")
        tagName = Config.getJsonString(jsonObject, "tagName")
        mixTechniqueStr = Config.getJsonString(jsonObject, "mixTechnique")
        hasCurrentStatus = Config.getJsonInt(jsonObject, "hasCurrentStatus")
        currentStatus = Config.getJsonString(jsonObject, "currentStatus")
        statusStartDate = Config.getJsonLong(jsonObject, "statusStartDate")
        statusEndDate = Config.getJsonLong(jsonObject, "statusEndDate")
        hasSponsor = Config.getJsonInt(jsonObject, "hasSponsor")
        sponsorName = Config.getJsonString(jsonObject, "sponsorName")
        hasAuthor = Config.getJsonInt(jsonObject, "hasAuthor")
        authorProfession = Config.getJsonString(jsonObject, "authorProfession")
        authorName = Config.getJsonString(jsonObject, "authorName")
        addedByAdminId = Config.getJsonInt(jsonObject, "addedByAdminId")
        lastModifiedByAdminId = Config.getJsonInt(jsonObject, "lastModifiedByAdminId")
        likedByYou = Config.getJsonInt(jsonObject, "isLikedByYou")
        makecount = Config.getJsonInt(jsonObject, "makecount")
        likecount = Config.getJsonInt(jsonObject, "likecount")
        slug = Config.getJsonString(jsonObject, "slug")

        curatedIngredientsBaseModels = ArrayList()
        curatedMixersBaseModels = ArrayList()
        curatedIngredientsGarnishModels = ArrayList()

        val curated_recipe_ingredient_base: JsonArray? =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_base")!!
        if (curated_recipe_ingredient_base != null) {
            curatedIngredientsBaseModels = getAllIngredientsBase(curated_recipe_ingredient_base)
        }

        val curated_recipe_ingredient_garnish: JsonArray? =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_garnish")!!
        if (curated_recipe_ingredient_garnish != null) {
            curatedIngredientsGarnishModels =
                getAllIngredientsGarnish(curated_recipe_ingredient_garnish)
        }

        val custom_recipe_ingredient_mixer: JsonArray? =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_mixer")!!
        if (custom_recipe_ingredient_mixer != null) {
            curatedMixersBaseModels = getAllMixers(custom_recipe_ingredient_mixer)
        }
    }

    constructor()

    fun getAllRecipe(jsonElement: JsonElement): ArrayList<RecipeModel> {
        val recipeModels = ArrayList<RecipeModel>()
        if (jsonElement is JsonArray) {
            val jsonArray = jsonElement.getAsJsonArray()
            for (i in 0 until jsonArray.size()) {
                val recipeModel = RecipeModel()
                recipeModel.decodeJson(jsonArray[i].asJsonObject)
                recipeModels.add(recipeModel)
            }
        }
        return recipeModels
    }

    fun getRecipe(jsonObject: JsonObject?): RecipeModel {
        val recipeModel = RecipeModel()
        recipeModel.decodeJson(jsonObject)
        return recipeModel
    }
}
