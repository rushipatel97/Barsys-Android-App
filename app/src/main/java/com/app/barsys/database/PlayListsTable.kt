package com.app.barsys.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config.Companion.getJsonArray
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "playlists")
class PlayListsTable {
    @PrimaryKey(autoGenerate = true)
    var id = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "playListId")
    var playListId = 0

    @ColumnInfo(name = "playListImage")
    var playListImage: String? = null

    @ColumnInfo(name = "description")
    var description: String? = null

    @ColumnInfo(name = "isLikedByYou")
    var likedByYou = 0

    @ColumnInfo(name = "isStarterKit")
    var starterKit: Int = 0

    @Ignore
    var recipes = ArrayList<Int>()

    @Ignore
    var viewType: Int? = null

    @Ignore
    var totalIngredients: Int? = null

    fun decodeJson(jsonObject: JsonObject?) {
        playListId = getJsonInt(jsonObject, "id")
        name = getJsonString(jsonObject, "playListName")
        playListImage = getJsonString(jsonObject, "playListImage")
        description = getJsonString(jsonObject, "description")
        likedByYou = getJsonInt(jsonObject, "isLikedByYou")
        starterKit = getJsonInt(jsonObject, "isStarterKit")
        recipes = ArrayList()
        val recipesArr: JsonArray? = getJsonArray(jsonObject, "recipes")
        if (recipesArr != null) {
            for (i in 0 until recipesArr.size()) {
                if (recipesArr[i] is JsonObject) {
                } else {
                    recipes.add(recipesArr[i].asInt)
                }
            }
        }
    }

    companion object {
        fun getPlayLists(jsonElement: JsonElement): ArrayList<PlayListsTable> {
            val recipeModelss = ArrayList<PlayListsTable>()
            if (jsonElement is JsonObject) {
                val jsonArray = jsonElement.getAsJsonObject()["data"].asJsonArray
                for (i in 0 until jsonArray.size()) {
                    val recipeModels = PlayListsTable()
                    recipeModels.decodeJson(jsonArray[i].asJsonObject)
                    recipeModelss.add(recipeModels)
                }
            }
            return recipeModelss
        }

        fun getPlayList(jsonElement: JsonElement): PlayListsTable? {
            if (jsonElement is JsonObject) {
                val recipeModels = PlayListsTable()
                recipeModels.decodeJson(jsonElement.asJsonObject)
                return recipeModels
            }
            return null
        }

        fun getPlayListArray(jsonArray: JsonArray): ArrayList<PlayListsTable> {
            val recipeModelss = ArrayList<PlayListsTable>()
            for (i in 0 until jsonArray.size()) {
                val recipeModels = PlayListsTable()
                recipeModels.decodeJson(jsonArray[i].asJsonObject)
                recipeModelss.add(recipeModels)
            }
            return recipeModelss
        }
    }
}