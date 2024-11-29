package com.app.barsys.models

import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject


class VersionModel {
    var id = 0
    var isForceUpdate = 0
    var settingKey: String? = null
    var settingVersion: String? = null
    var created: String? = null
    var updated: String? = null

    fun getVersionList(jsonElement: JsonElement): ArrayList<VersionModel>? {
        val versionModels = ArrayList<VersionModel>()
        if (jsonElement is JsonArray) {
            val jsonArray: JsonArray = jsonElement.getAsJsonArray()
            for (element in jsonArray) {
                val versionModel = VersionModel()
                versionModel.fromJson(element.getAsJsonObject())
                versionModels.add(versionModel)
            }
        }
        return versionModels
    }

    private fun fromJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        isForceUpdate = Config.getJsonInt(jsonObject, "isForceUpdate")
        settingKey = Config.getJsonString(jsonObject, "setting_key")
        settingVersion = Config.getJsonString(jsonObject, "setting_version")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
    }
}