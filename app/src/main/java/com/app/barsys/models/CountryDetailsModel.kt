package com.app.barsys.models

import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class CountryDetailsModel {
    var flag: String = ""
    var country: String = ""
    var code: String = ""
    var dial_code: String = ""

    constructor()

    private fun decodeJson(jsonObject: JsonObject) {
        flag = Config.getJsonString(jsonObject, "flag")
        country = Config.getJsonString(jsonObject, "country")
        code = Config.getJsonString(jsonObject, "code")
        dial_code = Config.getJsonString(jsonObject, "dial_code")
    }

    fun getAllCountryDetails(jsonElement: JsonElement): ArrayList<CountryDetailsModel> {
        val countryDetails = ArrayList<CountryDetailsModel>()
        if (jsonElement is JsonArray) {
            val jsonArray = jsonElement.getAsJsonArray()
            for (i in 0 until jsonArray.size()) {
                val countryDetailsModel = CountryDetailsModel()
                countryDetailsModel.decodeJson(jsonArray[i].asJsonObject)
                countryDetails.add(countryDetailsModel)
            }
        }
        return countryDetails
    }
}
