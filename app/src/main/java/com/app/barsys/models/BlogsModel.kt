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

@Entity(tableName = "blogs")
class BlogsModel : Parcelable {
    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "title")
    var title: String? = null

    @ColumnInfo(name = "description")
    var description: String? = null

    @ColumnInfo(name = "introduction_heading")
    var introduction_heading: String? = null

    @ColumnInfo(name = "introduction_description")
    var introduction_description: String? = null

    @ColumnInfo(name = "whattopair1_heading")
    var whattopair1_heading: String? = null

    @ColumnInfo(name = "whattopair1_description")
    var whattopair1_description: String? = null

    @ColumnInfo(name = "whattopair2_heading")
    var whattopair2_heading: String? = null

    @ColumnInfo(name = "whattopair2_description")
    var whattopair2_description: String? = null

    @ColumnInfo(name = "history_description")
    var history_description: String? = null

    @ColumnInfo(name = "heading")
    var heading: String? = null

    @ColumnInfo(name = "heading1")
    var heading1: String? = null

    @ColumnInfo(name = "description1")
    var description1: String? = null

    @ColumnInfo(name = "description2")
    var description2: String? = null

    @ColumnInfo(name = "description3")
    var description3: String? = null

    @ColumnInfo(name = "heading2")
    var heading2: String? = null

    @ColumnInfo(name = "heading3")
    var heading3: String? = null

    @ColumnInfo(name = "conclusion")
    var conclusion: String? = null

    @ColumnInfo(name = "image_url")
    var image_url: String? = null

    @ColumnInfo(name = "video_url")
    var video_url: String? = null

    @ColumnInfo(name = "tags")
    var tags: String? = null

    @ColumnInfo(name = "readtime")
    var readtime: String? = null

    @ColumnInfo(name = "history")
    var history: String? = null

    @ColumnInfo(name = "ingredient")
    var ingredient: String? = null

    @ColumnInfo(name = "glass")
    var glass: String? = null

    @ColumnInfo(name = "instructions")
    var instructions: String? = null

    @ColumnInfo(name = "toptips")
    var toptips: String? = null

    @ColumnInfo(name = "creativeway")
    var creativeway: String? = null

    @ColumnInfo(name = "whattopair")
    var whattopair: String? = null

    @ColumnInfo(name = "ingredientimage")
    var ingredientimage: String? = null

    @ColumnInfo(name = "viewcount")
    var viewcount: String? = null

    @ColumnInfo(name = "isLikedByYou")
    var likedByYou = 0

    @ColumnInfo(name = "slug")
    var slug : String? = null

    @Ignore
    var whatToPairModel1: ArrayList<WhatToPairModel> = ArrayList<WhatToPairModel>()

    @Ignore
    var whatToPairModel2: ArrayList<WhatToPairModel> = ArrayList<WhatToPairModel>()

    @Ignore
    var recipeModel: ArrayList<RecipeModel> = ArrayList()

    @Ignore
    var userModel: UserModelUpdate? = null

    @Ignore
    var thumbimage: String? = ""
    fun decodeJson(jsonObject: JsonObject?) {
        id = Config.getJsonInt(jsonObject, "id")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        title = Config.getJsonString(jsonObject, "title")
        description = Config.getJsonString(jsonObject, "description")
        introduction_heading = Config.getJsonString(jsonObject, "introduction_heading")
        introduction_description = Config.getJsonString(jsonObject, "introduction_description")
        whattopair1_heading = Config.getJsonString(jsonObject, "whattopair1_heading")
        whattopair1_description = Config.getJsonString(jsonObject, "whattopair1_description")
        whattopair2_heading = Config.getJsonString(jsonObject, "whattopair2_heading")
        whattopair2_description = Config.getJsonString(jsonObject, "whattopair2_description")
        history_description = Config.getJsonString(jsonObject, "history_description")
        heading = Config.getJsonString(jsonObject, "heading")
        heading1 = Config.getJsonString(jsonObject, "heading1")
        heading2 = Config.getJsonString(jsonObject, "heading2")
        heading3 = Config.getJsonString(jsonObject, "heading3")
        description1 = Config.getJsonString(jsonObject, "description1")
        description2 = Config.getJsonString(jsonObject, "description2")
        description3 = Config.getJsonString(jsonObject, "description3")
        conclusion = Config.getJsonString(jsonObject, "conclusion")
        image_url = Config.getJsonString(jsonObject, "image_url")
        video_url = Config.getJsonString(jsonObject, "video_url")
        thumbimage = Config.getJsonString(jsonObject, "thumbimage")
        tags = Config.getJsonString(jsonObject, "tags")
        readtime = Config.getJsonString(jsonObject, "readtime")
        history = Config.getJsonString(jsonObject, "history")
        ingredient = Config.getJsonString(jsonObject, "ingredient")
        glass = Config.getJsonString(jsonObject, "glass")
        instructions = Config.getJsonString(jsonObject, "instructions")
        toptips = Config.getJsonString(jsonObject, "toptips")
        creativeway = Config.getJsonString(jsonObject, "creativeway")
        whattopair = Config.getJsonString(jsonObject, "whattopair")
        ingredientimage = Config.getJsonString(jsonObject, "ingredientimage")
        viewcount = Config.getJsonString(jsonObject, "viewcount")
        slug = Config.getJsonString(jsonObject, "slug")
        likedByYou = Config.getJsonInt(jsonObject, "isLikedByYou")
        val whattopair1list: JsonArray? = Config.getJsonArray(jsonObject, "whattopair1list")
        val whattopair2list: JsonArray? = Config.getJsonArray(jsonObject, "whattopair2list")
        val recipelist: JsonArray? = Config.getJsonArray(jsonObject, "recipelist")
        val UserInfo: JsonObject? = Config.getJsonObject(jsonObject, "UserInfo")
        whatToPairModel1 = ArrayList<WhatToPairModel>()
        if (whattopair1list != null) {
            whatToPairModel1 = WhatToPairModel.getWhatToPair(whattopair1list)
        }
        whatToPairModel2 = ArrayList<WhatToPairModel>()
        if (whattopair2list != null) {
            whatToPairModel2 = WhatToPairModel.getWhatToPair(whattopair2list)
        }
        recipeModel = ArrayList<RecipeModel>()
        if (recipelist != null) {
            recipeModel = RecipeModel().getAllRecipe(recipelist)
        }
        if (UserInfo != null) {
            userModel = UserModelUpdate.getUser(UserInfo)
        }
    }

    constructor()

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(fkUserId)
        dest.writeString(title)
        dest.writeString(description)
        dest.writeString(introduction_heading)
        dest.writeString(introduction_description)
        dest.writeString(whattopair1_heading)
        dest.writeString(whattopair1_description)
        dest.writeString(whattopair2_heading)
        dest.writeString(whattopair2_description)
        dest.writeString(history_description)
        dest.writeString(heading)
        dest.writeString(heading1)
        dest.writeString(heading2)
        dest.writeString(heading3)
        dest.writeString(slug)
        dest.writeString(description1)
        dest.writeString(description2)
        dest.writeString(description3)
        dest.writeString(conclusion)
        dest.writeString(image_url)
        dest.writeString(video_url)
        dest.writeString(tags)
        dest.writeString(readtime)
        dest.writeString(history)
        dest.writeString(ingredient)
        dest.writeString(glass)
        dest.writeString(instructions)
        dest.writeString(toptips)
        dest.writeString(creativeway)
        dest.writeString(whattopair)
        dest.writeString(ingredientimage)
        dest.writeString(viewcount)
        dest.writeTypedList(whatToPairModel1)
        dest.writeTypedList(whatToPairModel2)
        dest.writeParcelable(userModel, flags)
        dest.writeString(thumbimage)
        dest.writeInt(likedByYou)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        fkUserId = source.readInt()
        title = source.readString()
        description = source.readString()
        introduction_heading = source.readString()
        introduction_description = source.readString()
        whattopair1_heading = source.readString()
        whattopair1_description = source.readString()
        whattopair2_heading = source.readString()
        whattopair2_description = source.readString()
        history_description = source.readString()
        slug = source.readString()
        heading = source.readString()
        heading1 = source.readString()
        heading2 = source.readString()
        heading3 = source.readString()
        description1 = source.readString()
        description2 = source.readString()
        description3 = source.readString()
        conclusion = source.readString()
        image_url = source.readString()
        video_url = source.readString()
        tags = source.readString()
        readtime = source.readString()
        history = source.readString()
        ingredient = source.readString()
        glass = source.readString()
        instructions = source.readString()
        toptips = source.readString()
        creativeway = source.readString()
        whattopair = source.readString()
        ingredientimage = source.readString()
        viewcount = source.readString()
        whatToPairModel1 = source.createTypedArrayList<WhatToPairModel>(WhatToPairModel.CREATOR)!!
        whatToPairModel2 = source.createTypedArrayList<WhatToPairModel>(WhatToPairModel.CREATOR)!!
        userModel = source.readParcelable(UserModelUpdate::class.java.getClassLoader())
        thumbimage = source.readString()
        likedByYou = source.readInt()
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        fkUserId = `in`.readInt()
        slug = `in`.readString()
        title = `in`.readString()
        description = `in`.readString()
        introduction_heading = `in`.readString()
        introduction_description = `in`.readString()
        whattopair1_heading = `in`.readString()
        whattopair1_description = `in`.readString()
        whattopair2_heading = `in`.readString()
        whattopair2_description = `in`.readString()
        history_description = `in`.readString()
        heading = `in`.readString()
        heading1 = `in`.readString()
        heading2 = `in`.readString()
        heading3 = `in`.readString()
        description1 = `in`.readString()
        description2 = `in`.readString()
        description3 = `in`.readString()
        conclusion = `in`.readString()
        image_url = `in`.readString()
        video_url = `in`.readString()
        tags = `in`.readString()
        readtime = `in`.readString()
        history = `in`.readString()
        ingredient = `in`.readString()
        glass = `in`.readString()
        instructions = `in`.readString()
        toptips = `in`.readString()
        creativeway = `in`.readString()
        whattopair = `in`.readString()
        ingredientimage = `in`.readString()
        viewcount = `in`.readString()
        whatToPairModel1 = `in`.createTypedArrayList<WhatToPairModel>(WhatToPairModel.CREATOR)!!
        whatToPairModel2 = `in`.createTypedArrayList<WhatToPairModel>(WhatToPairModel.CREATOR)!!
        userModel = `in`.readParcelable(UserModelUpdate::class.java.getClassLoader())
        thumbimage = `in`.readString()
        likedByYou = `in`.readInt()
    }

    companion object CREATOR : Parcelable.Creator<BlogsModel> {
        override fun createFromParcel(parcel: Parcel): BlogsModel {
            return BlogsModel(parcel)
        }

        override fun newArray(size: Int): Array<BlogsModel?> {
            return arrayOfNulls(size)
        }

        fun getBlogs(jsonElement: JsonElement): ArrayList<BlogsModel> {
            val addressModels = ArrayList<BlogsModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val addressModel = BlogsModel()
                    addressModel.decodeJson(jsonArray[i].asJsonObject)
                    addressModels.add(addressModel)
                }
            }
            return addressModels
        }

        fun getBlog(jsonElement: JsonElement): BlogsModel? {
            if (jsonElement is JsonObject) {
                val addressModel = BlogsModel()
                addressModel.decodeJson(jsonElement.getAsJsonObject())
                return addressModel
            }
            return null
        }
    }
}