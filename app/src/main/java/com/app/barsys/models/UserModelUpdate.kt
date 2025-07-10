package com.app.barsys.models

import android.os.Parcel
import android.os.Parcelable
import com.app.barsys.utils.Config.Companion.getJsonDouble
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonLong
import com.app.barsys.utils.Config.Companion.getJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

/*class UserModelUpdate : Parcelable {
    var id = 0
    var username: String? = null
    var email: String? = null
    var password: String? = null
    var usertype = 0
    var hasHardware = 0
    var aboutMe: String? = null
    var phone_number: String? = null
    var is_phone_verify: String? = null
    var userCoverImage: String? = null
    var userDisplayImage: String? = null
    var appleId: String? = null
    var dateOfBirth: Long = 0
    var facebook_profile_url: String? = null
    var twitter_profile_url: String? = null
    var instagram_profile_url: String? = null
    var termsAccepted: String? = null
    var is_user_migration_dob_updated: String? = null
    var is_user_migration_user_name_updated: String? = null
    var is_user_migration_preference_updated: String? = null
    var countrating = 0.0

    constructor(phone_number: String?, dateOfBirth: Long, is_user_migration_dob_updated: String) {
        this.phone_number = phone_number
        this.dateOfBirth = dateOfBirth
        this.is_user_migration_dob_updated = is_user_migration_dob_updated
    }

    constructor(
        username: String?,
        dateOfBirth: Long,
        is_user_migration_user_name_updated: String,
        temp: String
    ) {
        this.username = username
        this.dateOfBirth = dateOfBirth
        this.is_user_migration_user_name_updated = is_user_migration_user_name_updated
    }


    constructor()

    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        username = getJsonString(jsonObject, "username")
        email = getJsonString(jsonObject, "email")
        password = getJsonString(jsonObject, "password")
        usertype = getJsonInt(jsonObject, "usertype")
        hasHardware = getJsonInt(jsonObject, "hasHardware")
        aboutMe = getJsonString(jsonObject, "aboutMe")
        phone_number = getJsonString(jsonObject, "phone_number")
        is_phone_verify = getJsonString(jsonObject, "is_phone_verify")
        userCoverImage = getJsonString(jsonObject, "userCoverImage")
        userDisplayImage = getJsonString(jsonObject, "userDisplayImage")
        appleId = getJsonString(jsonObject, "appleId")
        dateOfBirth = getJsonLong(jsonObject, "dateOfBirth")
        facebook_profile_url = getJsonString(jsonObject, "facebook_profile_url")
        twitter_profile_url = getJsonString(jsonObject, "twitter_profile_url")
        instagram_profile_url = getJsonString(jsonObject, "instagram_profile_url")
        termsAccepted = getJsonString(jsonObject, "termsAccepted")
        is_user_migration_dob_updated = getJsonString(jsonObject, "is_user_migration_dob_updated")
        is_user_migration_user_name_updated =
            getJsonString(jsonObject, "is_user_migration_user_name_updated")
        is_user_migration_preference_updated =
            getJsonString(jsonObject, "is_user_migration_preference_updated")
        countrating = getJsonDouble(jsonObject, "countrating")
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(username)
        dest.writeString(email)
        dest.writeString(password)
        dest.writeInt(usertype)
        dest.writeInt(hasHardware)
        dest.writeString(aboutMe)
        dest.writeString(phone_number)
        dest.writeString(is_phone_verify)
        dest.writeString(userCoverImage)
        dest.writeString(userDisplayImage)
        dest.writeString(appleId)
        dest.writeLong(dateOfBirth)
        dest.writeString(facebook_profile_url)
        dest.writeString(twitter_profile_url)
        dest.writeString(instagram_profile_url)
        dest.writeString(termsAccepted)
        dest.writeString(is_user_migration_dob_updated)
        dest.writeString(is_user_migration_user_name_updated)
        dest.writeString(is_user_migration_preference_updated)
        dest.writeDouble(countrating)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        username = source.readString()
        email = source.readString()
        password = source.readString()
        usertype = source.readInt()
        hasHardware = source.readInt()
        aboutMe = source.readString()
        phone_number = source.readString()
        is_phone_verify = source.readString()
        userCoverImage = source.readString()
        userDisplayImage = source.readString()
        appleId = source.readString()
        dateOfBirth = source.readLong()
        facebook_profile_url = source.readString()
        twitter_profile_url = source.readString()
        instagram_profile_url = source.readString()
        termsAccepted = source.readString()
        countrating = source.readDouble()
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        username = `in`.readString()
        email = `in`.readString()
        password = `in`.readString()
        usertype = `in`.readInt()
        hasHardware = `in`.readInt()
        aboutMe = `in`.readString()
        phone_number = `in`.readString()
        is_phone_verify = `in`.readString()
        userCoverImage = `in`.readString()
        userDisplayImage = `in`.readString()
        appleId = `in`.readString()
        dateOfBirth = `in`.readLong()
        facebook_profile_url = `in`.readString()
        twitter_profile_url = `in`.readString()
        instagram_profile_url = `in`.readString()
        termsAccepted = `in`.readString()
        is_user_migration_dob_updated = `in`.readString()
        is_user_migration_user_name_updated = `in`.readString()
        is_user_migration_preference_updated = `in`.readString()
        countrating = `in`.readDouble()
    }

    constructor(username: String?, email: String?, phone_number: String?, displayImage: String?) {
        this.username = username
        this.email = email
        this.phone_number = phone_number
        this.userDisplayImage = displayImage
    }

    fun getUser(jsonElement: JsonElement): UserModelUpdate? {
        if (jsonElement is JsonObject) {
            val jsonObject = jsonElement.getAsJsonObject()
            val userGarnish = UserModelUpdate()
            userGarnish.decodeJson(jsonObject)
            return userGarnish
        }
        return null
    }

    companion object CREATOR : Parcelable.Creator<UserModelUpdate> {
        override fun createFromParcel(parcel: Parcel): UserModelUpdate {
            return UserModelUpdate(parcel)
        }

        override fun newArray(size: Int): Array<UserModelUpdate?> {
            return arrayOfNulls(size)
        }

        fun getUser(jsonElement: JsonElement): UserModelUpdate? {
            if (jsonElement is JsonObject) {
                val jsonObject = jsonElement.getAsJsonObject()
                val userGarnish = UserModelUpdate()
                userGarnish.decodeJson(jsonObject)
                return userGarnish
            }
            return null
        }
    }
}*/



class UserModelUpdate : Parcelable {
    var id = 0
    var username: String? = null
    var email: String? = null
    var password: String? = null
    var usertype: String? = null  // Change to String because the API returns it as a string
    var hasHardware: String? = null  // Change to String because the API returns it as a string
    var aboutMe: String? = null
    var phone_number: String? = null
    var is_phone_verify: String? = null
    var userCoverImage: String? = null
    var userDisplayImage: String? = null
    var appleId: String? = null
    var dateOfBirth: Long = 0
    var facebook_profile_url: String? = null
    var twitter_profile_url: String? = null
    var instagram_profile_url: String? = null
    var termsAccepted: String? = null
    var is_user_migration_dob_updated: String? = null
    var is_user_migration_user_name_updated: String? = null
    var is_user_migration_preference_updated: String? = null
    var countrating = 0.0


    var isPreferenceQuestionDone = 1

    @SerializedName("isPreferenceQuestionAnswer")
    var isPreferenceQuestionAnswer: List<PreferenceQuestionAnswer>? = null

    constructor(phone_number: String?, dateOfBirth: Long, is_user_migration_dob_updated: String) {
        this.phone_number = phone_number
        this.dateOfBirth = dateOfBirth
        this.is_user_migration_dob_updated = is_user_migration_dob_updated
    }

    constructor(
        username: String?,
        dateOfBirth: Long,
        is_user_migration_user_name_updated: String,
        temp: String
    ) {
        this.username = username
        this.dateOfBirth = dateOfBirth
        this.is_user_migration_user_name_updated = is_user_migration_user_name_updated
    }


    constructor()

    private fun decodeJson(jsonObject: JsonObject) {
        id = getJsonInt(jsonObject, "id")
        username = getJsonString(jsonObject, "username")
        email = getJsonString(jsonObject, "email")
        password = getJsonString(jsonObject, "password")
        usertype = getJsonString(jsonObject, "usertype")  // Change to String
        hasHardware = getJsonString(jsonObject, "hasHardware")  // Change to String
        aboutMe = getJsonString(jsonObject, "aboutMe")
        phone_number = getJsonString(jsonObject, "phone_number")
        is_phone_verify = getJsonString(jsonObject, "is_phone_verify")
        userCoverImage = getJsonString(jsonObject, "userCoverImage")
        userDisplayImage = getJsonString(jsonObject, "userDisplayImage")
        appleId = getJsonString(jsonObject, "appleId")
        dateOfBirth = getJsonLong(jsonObject, "dateOfBirth")
        facebook_profile_url = getJsonString(jsonObject, "facebook_profile_url")
        twitter_profile_url = getJsonString(jsonObject, "twitter_profile_url")
        instagram_profile_url = getJsonString(jsonObject, "instagram_profile_url")
        termsAccepted = getJsonString(jsonObject, "termsAccepted")
        is_user_migration_dob_updated = getJsonString(jsonObject, "is_user_migration_dob_updated")
        is_user_migration_user_name_updated =
            getJsonString(jsonObject, "is_user_migration_user_name_updated")
        is_user_migration_preference_updated =
            getJsonString(jsonObject, "is_user_migration_preference_updated")
        countrating = getJsonDouble(jsonObject, "countrating")
        isPreferenceQuestionDone = getJsonInt(jsonObject, "isPreferenceQuestionDone")

        if (jsonObject.has("isPreferenceQuestionAnswer")) {
            val questionAnswerArray = jsonObject.getAsJsonArray("isPreferenceQuestionAnswer")
            isPreferenceQuestionAnswer = mutableListOf()
            for (element in questionAnswerArray) {
                val questionJson = element.asJsonObject
                val questionAnswer = PreferenceQuestionAnswer(
                    id = getJsonInt(questionJson, "id"),
                    fk_preferences_questions_answer_options_id = getJsonString(
                        questionJson,
                        "fk_preferences_questions_answer_options_id"
                    ),
                    question = getJsonString(questionJson, "question"),
                    answerlist = parseAnswerList(questionJson.getAsJsonArray("answerlist"))
                )
                (isPreferenceQuestionAnswer as MutableList<PreferenceQuestionAnswer>).add(
                    questionAnswer
                )
            }
        }
    }

    private fun parseAnswerList(answerArray: JsonArray): List<PreferenceAnswer> {
        val answerList = mutableListOf<PreferenceAnswer>()
        for (element in answerArray) {
            val answerJson = element.asJsonObject
            val answer = PreferenceAnswer(
                id = getJsonInt(answerJson, "id"),
                title = getJsonString(answerJson, "title"),
                descriptions = getJsonString(answerJson, "descriptions")
            )
            answerList.add(answer)
        }
        return answerList
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(username)
        dest.writeString(email)
        dest.writeString(password)
        dest.writeString(usertype)
        dest.writeString(hasHardware)
        dest.writeString(aboutMe)
        dest.writeString(phone_number)
        dest.writeString(is_phone_verify)
        dest.writeString(userCoverImage)
        dest.writeString(userDisplayImage)
        dest.writeString(appleId)
        dest.writeLong(dateOfBirth)
        dest.writeString(facebook_profile_url)
        dest.writeString(twitter_profile_url)
        dest.writeString(instagram_profile_url)
        dest.writeString(termsAccepted)
        dest.writeString(is_user_migration_dob_updated)
        dest.writeString(is_user_migration_user_name_updated)
        dest.writeString(is_user_migration_preference_updated)
        dest.writeDouble(countrating)
        dest.writeInt(isPreferenceQuestionDone)

        dest.writeList(isPreferenceQuestionAnswer)
    }

    fun readFromParcel(source: Parcel) {
        id = source.readInt()
        username = source.readString()
        email = source.readString()
        password = source.readString()
        usertype = source.readString()
        hasHardware = source.readString()
        aboutMe = source.readString()
        phone_number = source.readString()
        is_phone_verify = source.readString()
        userCoverImage = source.readString()
        userDisplayImage = source.readString()
        appleId = source.readString()
        dateOfBirth = source.readLong()
        facebook_profile_url = source.readString()
        twitter_profile_url = source.readString()
        instagram_profile_url = source.readString()
        termsAccepted = source.readString()
        countrating = source.readDouble()
        isPreferenceQuestionDone = source.readInt()
        isPreferenceQuestionAnswer = mutableListOf()
        source.readList(
            isPreferenceQuestionAnswer as MutableList<PreferenceQuestionAnswer>,
            PreferenceQuestionAnswer::class.java.classLoader
        )
    }

    protected constructor(`in`: Parcel) {
        id = `in`.readInt()
        username = `in`.readString()
        email = `in`.readString()
        password = `in`.readString()
        usertype = `in`.readString()
        hasHardware = `in`.readString()
        aboutMe = `in`.readString()
        phone_number = `in`.readString()
        is_phone_verify = `in`.readString()
        userCoverImage = `in`.readString()
        userDisplayImage = `in`.readString()
        appleId = `in`.readString()
        dateOfBirth = `in`.readLong()
        facebook_profile_url = `in`.readString()
        twitter_profile_url = `in`.readString()
        instagram_profile_url = `in`.readString()
        termsAccepted = `in`.readString()
        is_user_migration_dob_updated = `in`.readString()
        is_user_migration_user_name_updated = `in`.readString()
        is_user_migration_preference_updated = `in`.readString()
        countrating = `in`.readDouble()
        isPreferenceQuestionDone = `in`.readInt()
        isPreferenceQuestionAnswer = mutableListOf()
        `in`.readList(
            isPreferenceQuestionAnswer as MutableList<PreferenceQuestionAnswer>,
            PreferenceQuestionAnswer::class.java.classLoader
        )
    }

    constructor(username: String?, email: String?, phone_number: String?, displayImage: String?) {
        this.username = username
        this.email = email
        this.phone_number = phone_number
        this.userDisplayImage = displayImage
    }

    fun getUser(jsonElement: JsonElement): UserModelUpdate? {
        if (jsonElement is JsonObject) {
            val jsonObject =
                jsonElement.getAsJsonObject().getAsJsonObject("user") // Extract "user" object
            val userGarnish = UserModelUpdate()
            userGarnish.decodeJson(jsonObject)
            return userGarnish
        }
        return null
    }

    companion object CREATOR : Parcelable.Creator<UserModelUpdate> {
        override fun createFromParcel(parcel: Parcel): UserModelUpdate {
            return UserModelUpdate(parcel)
        }

        override fun newArray(size: Int): Array<UserModelUpdate?> {
            return arrayOfNulls(size)
        }

        fun getUser(jsonElement: JsonElement): UserModelUpdate? {
            if (jsonElement is JsonObject) {
                val jsonObject = jsonElement.getAsJsonObject()
                val userGarnish = UserModelUpdate()
                userGarnish.decodeJson(jsonObject)
                return userGarnish
            }
            return null
        }
    }
}

data class PreferenceAnswer(
    var id: Int = 0, var title: String? = null, var descriptions: String? = null
)

// Model for the question and its associated answers
data class PreferenceQuestionAnswer(
    var id: Int = 0,
    var fk_preferences_questions_answer_options_id: String? = null,
    var question: String? = null,
    var answerlist: List<PreferenceAnswer>? = null
)

fun getJsonString(jsonObject: JsonObject, key: String): String? {
    return if (jsonObject.has(key) && !jsonObject.get(key).isJsonNull) {
        jsonObject.get(key).asString
    } else {
        null
    }
}

fun getJsonInt(jsonObject: JsonObject, key: String): Int {
    return if (jsonObject.has(key) && !jsonObject.get(key).isJsonNull) {
        jsonObject.get(key).asInt
    } else {
        0  // or any default value you want
    }
}

fun getJsonLong(jsonObject: JsonObject, key: String): Long {
    return if (jsonObject.has(key) && !jsonObject.get(key).isJsonNull) {
        jsonObject.get(key).asLong
    } else {
        0L  // or any default value you want
    }
}

fun getJsonDouble(jsonObject: JsonObject, key: String): Double {
    return if (jsonObject.has(key) && !jsonObject.get(key).isJsonNull) {
        jsonObject.get(key).asDouble
    } else {
        0.0  // or any default value you want
    }
}

fun getJsonBoolean(jsonObject: JsonObject, key: String): Boolean {
    return if (jsonObject.has(key) && !jsonObject.get(key).isJsonNull) {
        jsonObject.get(key).asBoolean
    } else {
        false  // or any default value you want
    }
}