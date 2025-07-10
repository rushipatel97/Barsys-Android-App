package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class OptionAnswerModel : Parcelable {
    var id = 0
    var fk_preferences_questions_id = 0
    var title: String? = null
    var descriptions: String? = null

    constructor(parcel: Parcel) {
        id = parcel.readInt()
        fk_preferences_questions_id = parcel.readInt()
        title = parcel.readString()
        descriptions = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(fk_preferences_questions_id)
        parcel.writeString(title)
        parcel.writeString(descriptions)
    }

    override fun describeContents(): Int {
        return 0
    }

    constructor()

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fk_preferences_questions_id = Config.getJsonInt(jsonObject, "fk_preferences_questions_id")
        title = Config.getJsonString(jsonObject, "title")
        descriptions = Config.getJsonString(jsonObject, "descriptions")
    }


    companion object CREATOR : Parcelable.Creator<OptionAnswerModel> {
        override fun createFromParcel(parcel: Parcel): OptionAnswerModel {
            return OptionAnswerModel(parcel)
        }

        override fun newArray(size: Int): Array<OptionAnswerModel?> {
            return arrayOfNulls(size)
        }

        fun getOptionAnswerList(jsonElement: JsonElement): ArrayList<OptionAnswerModel> {
            val addressModels = ArrayList<OptionAnswerModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = OptionAnswerModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }

    }
}