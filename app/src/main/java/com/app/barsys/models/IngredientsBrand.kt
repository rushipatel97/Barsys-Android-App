package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "ingredients_brand")
class IngredientsBrand {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "brandName")
    var brandName: String? = null

    @ColumnInfo(name = "isParentCompany")
    var parentCompany = 0

    @ColumnInfo(name = "parentCompanyName")
    var parentCompanyName = 0

    @ColumnInfo(name = "brandIcon")
    var brandIcon: String? = null

    @ColumnInfo(name = "brandCoverImage")
    var brandCoverImage: String? = null

    @ColumnInfo(name = "brandPageImage")
    var brandPageImage: String? = null

    @ColumnInfo(name = "brandInfo")
    var brandInfo: String? = null

    @ColumnInfo(name = "addedByAdminId")
    var addedByAdminId = 0

    @ColumnInfo(name = "lastModifiedByAdminId")
    var lastModifiedByAdminId = 0

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "facebook_profile_url")
    var facebook_profile_url: String? = null

    @ColumnInfo(name = "twitter_profile_url")
    var twitter_profile_url: String? = null

    @ColumnInfo(name = "instagram_profile_url")
    var instagram_profile_url: String? = null
    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        brandName = Config.getJsonString(jsonObject, "brandName")
        parentCompany = Config.getJsonInt(jsonObject, "isParentCompany")
        parentCompanyName = Config.getJsonInt(jsonObject, "parentCompanyName")
        brandIcon = Config.getJsonString(jsonObject, "brandIcon")
        brandCoverImage = Config.getJsonString(jsonObject, "brandCoverImage")
        brandPageImage = Config.getJsonString(jsonObject, "brandPageImage")
        brandInfo = Config.getJsonString(jsonObject, "brandInfo")
        addedByAdminId = Config.getJsonInt(jsonObject, "addedByAdminId")
        lastModifiedByAdminId = Config.getJsonInt(jsonObject, "lastModifiedByAdminId")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
        facebook_profile_url = Config.getJsonString(jsonObject, "facebook_profile_url")
        twitter_profile_url = Config.getJsonString(jsonObject, "twitter_profile_url")
        instagram_profile_url = Config.getJsonString(jsonObject, "instagram_profile_url")
    }

    companion object {
        fun getIngredientsBrand(jsonElement: JsonElement): ArrayList<IngredientsBrand> {
            val ingredientsBrands = ArrayList<IngredientsBrand>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val ingredientsBrand = IngredientsBrand()
                    ingredientsBrand.decodeJson(jsonArray[i].asJsonObject)
                    ingredientsBrands.add(ingredientsBrand)
                }
            }
            return ingredientsBrands
        }
    }
}