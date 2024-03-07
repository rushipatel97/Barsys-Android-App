package com.app.barsys.models

import com.app.barsys.utils.Config
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class SessionModel {
    var id = 0
    var userISP: String? = null
    var userLocation: String? = null
    var logInDate: Long = 0
    var logOffDate: Long = 0
    var fkUserId = 0

    constructor(
        id: Int,
        userISP: String?,
        userLocation: String?,
        logInDate: Long,
        logOffDate: Long,
        fkUserId: Int
    ) {
        this.id = id
        this.userISP = userISP
        this.userLocation = userLocation
        this.logInDate = logInDate
        this.logOffDate = logOffDate
        this.fkUserId = fkUserId
    }

    constructor()

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        userISP = Config.getJsonString(jsonObject, "userISP")
        userLocation = Config.getJsonString(jsonObject, "userLocation")
        logInDate = Config.getJsonLong(jsonObject, "logInDate")
        logOffDate = Config.getJsonLong(jsonObject, "logOffDate")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
    }

    companion object {
        fun getSession(jsonElement: JsonElement): SessionModel {
            val sessionModel = SessionModel()
            if (jsonElement is JsonObject) {
                sessionModel.decodeJson(jsonElement.getAsJsonObject())
            }
            return sessionModel
        }
    }
}
