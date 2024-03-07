package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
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
class RecipeModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "description")
    var description: String? = null

    @ColumnInfo(name = "about")
    var about: String? = null

    @ColumnInfo(name = "image")
    var image: String? = null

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
    var additionalInstrucutions: String? = null

    @ColumnInfo(name = "hasTags")
    var hasTags = 0

    @ColumnInfo(name = "tagName")
    var tagName: String? = null

    @ColumnInfo(name = "mixTechnique")
    var mixTechnique = 0

    @ColumnInfo(name = "mixTechniqueStr")
    var mixTechniqueStr: String? = null

    @ColumnInfo(name = "hasCurrentStatus")
    var hasCurrentStatus = 0

    @ColumnInfo(name = "currentStatus")
    var currentStatus: String? = null

    @ColumnInfo(name = "statusStartDate")
    var statusStartDate: Long = 0

    @ColumnInfo(name = "statusEndDate")
    var statusEndDate: Long = 0

    @ColumnInfo(name = "hasSponsor")
    var hasSponsor = 0

    @ColumnInfo(name = "sponsorName")
    var sponsorName: String? = null

    @ColumnInfo(name = "hasAuthor")
    var hasAuthor = 0

    @ColumnInfo(name = "authorProfession")
    var authorProfession: String? = null

    @ColumnInfo(name = "authorName")
    var authorName: String? = null

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

    @ColumnInfo(name = "lastModifiedByAdminId")
    var lastModifiedByAdminId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "isLikedByYou")
    var likedByYou = 0

    @ColumnInfo(name = "likecount")
    var likecount = 0

    @ColumnInfo(name = "makecount")
    var makecount = 0

    @ColumnInfo(name = "recipesIngredients")
    var recipesIngredients: String? = ""

    @Ignore
    var curatedIngredientsBaseModels: ArrayList<CuratedIngredientsBaseModel> =
        ArrayList<CuratedIngredientsBaseModel>()

    @Ignore
    var curatedIngredientsGarnishModels: ArrayList<CuratedIngredientsGarnishModel> =
        ArrayList<CuratedIngredientsGarnishModel>()

    @Ignore
    var curatedMixersBaseModels: ArrayList<CuratedMixersBaseModel> =
        ArrayList<CuratedMixersBaseModel>()

    @Ignore
    var isFromCreate = 0

    @Ignore
    var isCustom = 0

    @Ignore
    lateinit var userRecipeModel: UserRecipeModel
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
        curatedIngredientsBaseModels = ArrayList<CuratedIngredientsBaseModel>()
        curatedMixersBaseModels = ArrayList<CuratedMixersBaseModel>()
        curatedIngredientsGarnishModels = ArrayList<CuratedIngredientsGarnishModel>()
        val curated_recipe_ingredient_base: JsonArray =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_base")!!
        if (curated_recipe_ingredient_base != null) {
            curatedIngredientsBaseModels = getAllIngredientsBase(curated_recipe_ingredient_base)
        }
        val curated_recipe_ingredient_garnish: JsonArray =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_garnish")!!
        if (curated_recipe_ingredient_garnish != null) {
            curatedIngredientsGarnishModels =
                getAllIngredientsGarnish(curated_recipe_ingredient_garnish)
        }
        val custom_recipe_ingredient_mixer: JsonArray =
            Config.getJsonArray(jsonObject, "curated_recipe_ingredient_mixer")!!
        if (custom_recipe_ingredient_mixer != null) {
            curatedMixersBaseModels = getAllMixers(custom_recipe_ingredient_mixer)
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
        dest.writeString(about)
        dest.writeString(image)
        dest.writeInt(fkPublishedBy)
        dest.writeInt(fkIngredientGlass)
        dest.writeInt(fkVideoMapping)
        dest.writeInt(fkIngredientIce)
        dest.writeDouble(iceQuantValue)
        dest.writeString(additionalInstrucutions)
        dest.writeInt(hasTags)
        dest.writeString(tagName)
        dest.writeInt(mixTechnique)
        dest.writeString(mixTechniqueStr)
        dest.writeInt(hasCurrentStatus)
        dest.writeString(currentStatus)
        dest.writeLong(statusStartDate)
        dest.writeLong(statusEndDate)
        dest.writeInt(hasSponsor)
        dest.writeString(sponsorName)
        dest.writeInt(hasAuthor)
        dest.writeString(authorProfession)
        dest.writeString(authorName)
        dest.writeInt(addedByAdminId)
        dest.writeInt(lastModifiedByAdminId)
        dest.writeString(created)
        dest.writeString(updated)
        dest.writeInt(likedByYou)
        dest.writeInt(likecount)
        dest.writeInt(makecount)
        dest.writeString(recipesIngredients)
        dest.writeTypedList(curatedIngredientsBaseModels)
        dest.writeTypedList(curatedIngredientsGarnishModels)
        dest.writeTypedList(curatedMixersBaseModels)
        dest.writeInt(isFromCreate)
        dest.writeInt(isCustom)
        dest.writeParcelable(userRecipeModel, flags)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        name = source.readString()
        description = source.readString()
        about = source.readString()
        image = source.readString()
        fkPublishedBy = source.readInt()
        fkIngredientGlass = source.readInt()
        fkVideoMapping = source.readInt()
        fkIngredientIce = source.readInt()
        iceQuantValue = source.readDouble()
        additionalInstrucutions = source.readString()
        hasTags = source.readInt()
        tagName = source.readString()
        mixTechnique = source.readInt()
        mixTechniqueStr = source.readString()
        hasCurrentStatus = source.readInt()
        currentStatus = source.readString()
        statusStartDate = source.readLong()
        statusEndDate = source.readLong()
        hasSponsor = source.readInt()
        sponsorName = source.readString()
        hasAuthor = source.readInt()
        authorProfession = source.readString()
        authorName = source.readString()
        addedByAdminId = source.readInt()
        lastModifiedByAdminId = source.readInt()
        created = source.readString()
        updated = source.readString()
        likedByYou = source.readInt()
        likecount = source.readInt()
        makecount = source.readInt()
        recipesIngredients = source.readString()
        curatedIngredientsBaseModels =
            source.createTypedArrayList<CuratedIngredientsBaseModel>(CuratedIngredientsBaseModel.CREATOR)!!
        curatedIngredientsGarnishModels =
            source.createTypedArrayList<CuratedIngredientsGarnishModel>(
                CuratedIngredientsGarnishModel.CREATOR
            )!!
        curatedMixersBaseModels =
            source.createTypedArrayList<CuratedMixersBaseModel>(CuratedMixersBaseModel.CREATOR)!!
        isFromCreate = source.readInt()
        isCustom = source.readInt()
        userRecipeModel = source.readParcelable(UserRecipeModel::class.java.getClassLoader())!!
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        name = `in`.readString()
        description = `in`.readString()
        about = `in`.readString()
        image = `in`.readString()
        fkPublishedBy = `in`.readInt()
        fkIngredientGlass = `in`.readInt()
        fkVideoMapping = `in`.readInt()
        fkIngredientIce = `in`.readInt()
        iceQuantValue = `in`.readDouble()
        additionalInstrucutions = `in`.readString()
        hasTags = `in`.readInt()
        tagName = `in`.readString()
        mixTechnique = `in`.readInt()
        mixTechniqueStr = `in`.readString()
        hasCurrentStatus = `in`.readInt()
        currentStatus = `in`.readString()
        statusStartDate = `in`.readLong()
        statusEndDate = `in`.readLong()
        hasSponsor = `in`.readInt()
        sponsorName = `in`.readString()
        hasAuthor = `in`.readInt()
        authorProfession = `in`.readString()
        authorName = `in`.readString()
        addedByAdminId = `in`.readInt()
        lastModifiedByAdminId = `in`.readInt()
        created = `in`.readString()
        updated = `in`.readString()
        likedByYou = `in`.readInt()
        likecount = `in`.readInt()
        makecount = `in`.readInt()
        recipesIngredients = `in`.readString()
        curatedIngredientsBaseModels =
            `in`.createTypedArrayList<CuratedIngredientsBaseModel>(CuratedIngredientsBaseModel.CREATOR)!!
        curatedIngredientsGarnishModels =
            `in`.createTypedArrayList<CuratedIngredientsGarnishModel>(CuratedIngredientsGarnishModel.CREATOR)!!
        curatedMixersBaseModels =
            `in`.createTypedArrayList<CuratedMixersBaseModel>(CuratedMixersBaseModel.CREATOR)!!
        isFromCreate = `in`.readInt()
        isCustom = `in`.readInt()
        userRecipeModel = `in`.readParcelable(UserRecipeModel::class.java.getClassLoader())!!
    }

    companion object CREATOR : Parcelable.Creator<RecipeModel> {
        override fun createFromParcel(parcel: Parcel): RecipeModel {
            return RecipeModel(parcel)
        }

        override fun newArray(size: Int): Array<RecipeModel?> {
            return arrayOfNulls(size)
        }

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
}
