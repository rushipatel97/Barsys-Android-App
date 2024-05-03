package com.app.barsys.models

import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class CountryTimeZone {
    var countryName: String = ""
    var isoAlpha2: String = ""
    var isoAlpha3: String = ""
    var timeZones: ArrayList<String>? = null

    constructor()

    private fun decodeJson(jsonObject: JsonObject) {
        countryName = Config.getJsonString(jsonObject, "CountryName")
        isoAlpha2 = Config.getJsonString(jsonObject, "IsoAlpha2")
        isoAlpha3 = Config.getJsonString(jsonObject, "IsoAlpha3")
        timeZones =
            convertJsonArrayToStringArrayList(Config.getJsonArray(jsonObject, "TimeZones")!!)
    }

    private fun convertJsonArrayToStringArrayList(jsonArray: JsonArray): ArrayList<String> {
        val arrayList = ArrayList<String>()

        // Iterate through each element in the JsonArray
        for (jsonElement in jsonArray) {
            // Assuming each element is a string, you may need to handle different types accordingly
            val jsonString = jsonElement.asString
            arrayList.add(jsonString)
        }

        return arrayList
    }

    fun getAllCountryTimeZoneList(jsonElement: JsonElement): ArrayList<CountryTimeZone> {
        val countryDetails = ArrayList<CountryTimeZone>()
        if (jsonElement is JsonArray) {
            val jsonArray = jsonElement.getAsJsonArray()
            for (i in 0 until jsonArray.size()) {
                val countryDetailsModel = CountryTimeZone()
                countryDetailsModel.decodeJson(jsonArray[i].asJsonObject)
                countryDetails.add(countryDetailsModel)
            }
        }
        return countryDetails
    }
}