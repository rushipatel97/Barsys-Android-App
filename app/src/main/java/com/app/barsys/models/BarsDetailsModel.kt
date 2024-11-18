package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class BarsDetailsModel() : Parcelable {

    var id: Int = 0
    var fkUserId: Int = 0
    var name: String? = null
    var description: String? = null
    var location: String? = null
    var videoUrl: String? = null
    var thumbImage: String? = null

    var whatToPairModel1: ArrayList<WhatToPairModel> = ArrayList()
    var whatToPairModel2: ArrayList<WhatToPairModel> = ArrayList()
    var recipeModel: ArrayList<RecipeModel> = ArrayList()

    // Parses JSON and populates the model fields
    fun decodeJson(jsonObject: JsonObject?) {
        jsonObject?.let {
            id = Config.getJsonInt(it, "id")
            fkUserId = Config.getJsonInt(it, "fkUserId")
            name = Config.getJsonString(it, "name")
            description = Config.getJsonString(it, "description")
            location = Config.getJsonString(it, "location")
            videoUrl = Config.getJsonString(it, "video_url")
            thumbImage = Config.getJsonString(it, "thumbimage")

            whatToPairModel1 = parseWhatToPairList(it, "whattopair1list")
            whatToPairModel2 = parseWhatToPairList(it, "whattopair2list")
            recipeModel = parseRecipeList(it, "recipes")
        }
    }

    private fun parseWhatToPairList(
        jsonObject: JsonObject,
        key: String
    ): ArrayList<WhatToPairModel> {
        val jsonArray = Config.getJsonArray(jsonObject, key)
        return if (jsonArray != null) WhatToPairModel.getWhatToPair(jsonArray) else ArrayList()
    }

    private fun parseRecipeList(jsonObject: JsonObject, key: String): ArrayList<RecipeModel> {
        val jsonArray = Config.getJsonArray(jsonObject, key)
        return if (jsonArray != null) RecipeModel().getAllRecipe(jsonArray) else ArrayList()
    }

    constructor(parcel: Parcel) : this() {
        id = parcel.readInt()
        fkUserId = parcel.readInt()
        name = parcel.readString()
        description = parcel.readString()
        location = parcel.readString()
        videoUrl = parcel.readString()
        whatToPairModel1 = parcel.createTypedArrayList(WhatToPairModel.CREATOR) ?: ArrayList()
        whatToPairModel2 = parcel.createTypedArrayList(WhatToPairModel.CREATOR) ?: ArrayList()
        thumbImage = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(fkUserId)
        parcel.writeString(name)
        parcel.writeString(description)
        parcel.writeString(location)
        parcel.writeString(videoUrl)
        parcel.writeTypedList(whatToPairModel1)
        parcel.writeTypedList(whatToPairModel2)
        parcel.writeString(thumbImage)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<BarsDetailsModel> {
        override fun createFromParcel(parcel: Parcel): BarsDetailsModel = BarsDetailsModel(parcel)
        override fun newArray(size: Int): Array<BarsDetailsModel?> = arrayOfNulls(size)

        // JSON conversion functions
        fun getBarsList(jsonElement: JsonElement): ArrayList<BarsDetailsModel> {
            val barsDetailsList = ArrayList<BarsDetailsModel>()
            if (jsonElement is JsonArray) {
                jsonElement.forEach { element ->
                    val model = BarsDetailsModel()
                    model.decodeJson(element.asJsonObject)
                    barsDetailsList.add(model)
                }
            }
            return barsDetailsList
        }

        fun getBarsBySlug(jsonElement: JsonElement): BarsDetailsModel? {
            return if (jsonElement is JsonObject) {
                BarsDetailsModel().apply { decodeJson(jsonElement) }
            } else null
        }
    }
}
