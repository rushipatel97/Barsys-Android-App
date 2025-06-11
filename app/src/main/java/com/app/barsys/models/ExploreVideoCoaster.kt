package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class ExploreVideoCoaster {
        @PrimaryKey(autoGenerate = true)
        var id = 0

        @ColumnInfo(name = "title")
        var title: String? = null

        @ColumnInfo(name = "link")
        var link: String? = null

        private fun decodeJson(jsonObject: JsonObject) {
            title = Config.getJsonString(jsonObject, "title")
            link = Config.getJsonString(jsonObject, "link")
        }

        companion object {
            fun getAllExploreVideos(jsonElement: JsonElement): ArrayList<ExploreVideoCoaster> {
                val videos = ArrayList<ExploreVideoCoaster>()
                if (jsonElement is JsonArray) {
                    for (jsonItem in jsonElement) {
                        val video = ExploreVideoCoaster()
                        video.decodeJson(jsonItem.asJsonObject)
                        videos.add(video)
                    }
                }
                return videos
            }
        }
    }
