package com.app.barsys

import com.google.gson.annotations.SerializedName

data class ChatVisionRequest(
    @SerializedName("user_id") val user_id: String,
    @SerializedName("image_url") val image_url: String,
    @SerializedName("prompt") val prompt: String
)
