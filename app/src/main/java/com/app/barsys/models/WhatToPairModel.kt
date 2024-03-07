package com.app.barsys.models

import android.annotation.SuppressLint
import android.os.Parcel
import android.os.Parcelable
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject


@SuppressLint("ParcelCreator")
class WhatToPairModel : Parcelable {
    var id = 0
    var newsid = 0
    var title: String? = null
    var description: String? = null
    var image: String? = null
    var pair_type: String? = null
    var created: String? = null
    var updated: String? = null
    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        newsid = Config.getJsonInt(jsonObject, "newsid")
        title = Config.getJsonString(jsonObject, "title")
        description = Config.getJsonString(jsonObject, "description")
        image = Config.getJsonString(jsonObject, "image")
        pair_type = Config.getJsonString(jsonObject, "pair_type")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(newsid)
        dest.writeString(title)
        dest.writeString(description)
        dest.writeString(image)
        dest.writeString(pair_type)
        dest.writeString(created)
        dest.writeString(updated)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        newsid = source.readInt()
        title = source.readString()
        description = source.readString()
        image = source.readString()
        pair_type = source.readString()
        created = source.readString()
        updated = source.readString()
    }

    constructor()
    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        newsid = `in`.readInt()
        title = `in`.readString()
        description = `in`.readString()
        image = `in`.readString()
        pair_type = `in`.readString()
        created = `in`.readString()
        updated = `in`.readString()
    }




    companion object CREATOR : Parcelable.Creator<WhatToPairModel> {
        override fun createFromParcel(parcel: Parcel): WhatToPairModel {
            return WhatToPairModel(parcel)
        }

        override fun newArray(size: Int): Array<WhatToPairModel?> {
            return arrayOfNulls(size)
        }
        fun getWhatToPair(jsonElement: JsonElement): ArrayList<WhatToPairModel> {
            val addressModels = ArrayList<WhatToPairModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = WhatToPairModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }
    }
}
