package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "explore_video")
class ExploreVideoModel {
    @PrimaryKey(autoGenerate = true)
    var id = 0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "fkPostId")
    var fkPostId = 0

    @ColumnInfo(name = "url")
    var url: String? = null

    @ColumnInfo(name = "thumbimage")
    var thumbimage: String? = null

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "productLink")
    var productLink: String? = null

    @ColumnInfo(name = "type")
    var type: String? = null
    private fun decodeJson(jsonObject: JsonObject) {
        url = Config.getJsonString(jsonObject, "url")
        thumbimage = Config.getJsonString(jsonObject, "thumbimage")
        name = Config.getJsonString(jsonObject, "name")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        fkPostId = Config.getJsonInt(jsonObject, "fkPostId")
        productLink = Config.getJsonString(jsonObject, "productLink")
        type = Config.getJsonString(jsonObject, "type")
    }

    companion object {
        fun getAllExploreVideos(jsonElement: JsonElement): ArrayList<ExploreVideoModel> {
            val ices = ArrayList<ExploreVideoModel>()
            if (jsonElement is JsonObject) {
                val jsonArray = jsonElement.getAsJsonObject()["data"].asJsonArray
                for (i in 0 until jsonArray.size()) {
                    val ice = ExploreVideoModel()
                    ice.decodeJson(jsonArray[i].asJsonObject)
                    ices.add(ice)
                }
            }
            return ices
        }
    }
}
