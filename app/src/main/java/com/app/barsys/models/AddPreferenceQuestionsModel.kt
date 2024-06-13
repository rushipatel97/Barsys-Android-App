package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class AddPreferenceQuestionsModel : Parcelable {
    var id = 0
    var fk_user_id = 0
    var fk_preferences_questions_id = 0
    var fk_preferences_questions_answer_options_id: String? = ""
    var title: String? = null
    var descriptions: String? = null

    constructor(parcel: Parcel) {
        id = parcel.readInt()
        fk_user_id = parcel.readInt()
        fk_preferences_questions_id = parcel.readInt()
        fk_preferences_questions_answer_options_id = parcel.readString()
        title = parcel.readString()
        descriptions = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(fk_user_id)
        parcel.writeInt(fk_preferences_questions_id)
        parcel.writeString(fk_preferences_questions_answer_options_id)
        parcel.writeString(title)
        parcel.writeString(descriptions)
    }

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fk_user_id = Config.getJsonInt(jsonObject, "fk_user_id")
        fk_preferences_questions_id = Config.getJsonInt(jsonObject, "fk_preferences_questions_id")
        fk_preferences_questions_answer_options_id =
            Config.getJsonString(jsonObject, "fk_preferences_questions_answer_options_id")
        title = Config.getJsonString(jsonObject, "title")
        descriptions = Config.getJsonString(jsonObject, "descriptions")
    }

    constructor()

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<AddPreferenceQuestionsModel> {
        override fun createFromParcel(parcel: Parcel): AddPreferenceQuestionsModel {
            return AddPreferenceQuestionsModel(parcel)
        }

        override fun newArray(size: Int): Array<AddPreferenceQuestionsModel?> {
            return arrayOfNulls(size)
        }

        fun getAddPreferenceQuestionList(jsonElement: JsonElement): ArrayList<AddPreferenceQuestionsModel> {
            val addressModels = ArrayList<AddPreferenceQuestionsModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = AddPreferenceQuestionsModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }

        fun getAddPreferenceQuestionModel(jsonElement: JsonElement): AddPreferenceQuestionsModel? {
            if (jsonElement is JsonObject) {
                val addressModel = AddPreferenceQuestionsModel()
                addressModel.decodeJson(jsonElement.getAsJsonObject())
                return addressModel
            }
            return null
        }
    }
}