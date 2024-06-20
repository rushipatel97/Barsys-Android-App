package com.app.barsys.models

import android.annotation.SuppressLint
import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject


@Entity(tableName = "postCountModel")
class PostCountModel : Parcelable {
    @PrimaryKey(autoGenerate = true)
    var id = 0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "fk_post_id")
    var fk_post_id = 0

    @ColumnInfo(name = "count")
    var count = 0

    @ColumnInfo(name = "post_type")
    var post_type: String? = null

    constructor(fkUserId: Int, fk_post_id: Int, post_type: String?, count: Int) {
        this.fkUserId = fkUserId
        this.fk_post_id = fk_post_id
        this.post_type = post_type
        this.count = count
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        fkUserId = `in`.readInt()
        fk_post_id = `in`.readInt()
        count = `in`.readInt()
        post_type = `in`.readString()
    }

    constructor()

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkUserId)
        dest.writeInt(fk_post_id)
        dest.writeInt(count)
        dest.writeString(post_type)
    }

    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        count = Config.getJsonInt(jsonObject, "count")
        fk_post_id = Config.getJsonInt(jsonObject, "fk_post_id")
        post_type = Config.getJsonString(jsonObject, "post_type")
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<PostCountModel> {
        override fun createFromParcel(parcel: Parcel): PostCountModel {
            return PostCountModel(parcel)
        }

        override fun newArray(size: Int): Array<PostCountModel?> {
            return arrayOfNulls(size)
        }

        fun getPostCountList(jsonElement: JsonElement): ArrayList<PostCountModel> {
            val addressModels = ArrayList<PostCountModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = PostCountModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }
    }
}

