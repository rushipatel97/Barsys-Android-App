package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class PreferenceQuestionsModel : Parcelable {
    var id = 0
    var title: String? = null
    var descriptions: String? = null
    var answer_type: String? = null
    var optionAnswerModelList: ArrayList<OptionAnswerModel> = ArrayList<OptionAnswerModel>()

    constructor(parcel: Parcel) {
        id = parcel.readInt()
        title = parcel.readString()
        descriptions = parcel.readString()
        answer_type = parcel.readString()
        optionAnswerModelList =
            parcel.createTypedArrayList<OptionAnswerModel>(OptionAnswerModel.CREATOR)!!
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(title)
        parcel.writeString(descriptions)
        parcel.writeString(answer_type)
    }

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        title = Config.getJsonString(jsonObject, "title")
        descriptions = Config.getJsonString(jsonObject, "descriptions")
        answer_type = Config.getJsonString(jsonObject, "answer_type")
        val optionAnswerModelListTemp: JsonArray? =
            Config.getJsonArray(jsonObject, "optionAnswerInfo")
        optionAnswerModelList = ArrayList<OptionAnswerModel>()

        if (optionAnswerModelListTemp != null) {
            optionAnswerModelList = OptionAnswerModel.getOptionAnswerList(optionAnswerModelListTemp)
        }
    }

    constructor()

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<PreferenceQuestionsModel> {
        override fun createFromParcel(parcel: Parcel): PreferenceQuestionsModel {
            return PreferenceQuestionsModel(parcel)
        }

        override fun newArray(size: Int): Array<PreferenceQuestionsModel?> {
            return arrayOfNulls(size)
        }

        fun getPreferenceQuestionList(jsonElement: JsonElement): ArrayList<PreferenceQuestionsModel> {
            val addressModels = ArrayList<PreferenceQuestionsModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = PreferenceQuestionsModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }
    }
}