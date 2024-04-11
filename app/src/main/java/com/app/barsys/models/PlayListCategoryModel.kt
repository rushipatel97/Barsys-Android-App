package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "playlistrecipes")
class PlayListCategoryModel {
    @PrimaryKey(autoGenerate = true)
    var id = 0

    @ColumnInfo(name = "fkPlayList")
    var fkPlayList = 0

    @ColumnInfo(name = "fkRecipeDisp")
    var fkRecipeDisp = 0
    fun decodeJson(jsonObject: JsonObject?, fkPlayList: Int) {
        this.fkPlayList = fkPlayList
        fkRecipeDisp = getJsonInt(jsonObject, "fkRecipeDisp")
    }

    companion object {
        fun getArrayPlayList(
            jsonElement: JsonElement,
            fkPlayList: Int
        ): ArrayList<PlayListCategoryModel> {
            val playListCategoryModels = ArrayList<PlayListCategoryModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val playListCategoryModel = PlayListCategoryModel()
                    playListCategoryModel.decodeJson(jsonArray[i].asJsonObject, fkPlayList)
                    playListCategoryModels.add(playListCategoryModel)
                }
            }
            return playListCategoryModels
        }
    }
}
