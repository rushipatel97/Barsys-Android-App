package com.app.barsys.models

import com.google.gson.annotations.SerializedName

data class EventsResponseModel (
    @SerializedName("created_at")
    var createdAt: String? = null,
    @SerializedName("event")
    var event: String? = null,
    @SerializedName("event_id")
    var eventId: String? = null,
    @SerializedName("message")
    var message: String? = null,
    @SerializedName("properties_parsed")
    var propertiesParsed: Boolean? = null,
    @SerializedName("properties_type")
    var propertiesType: String? = null,
    @SerializedName("schema_version")
    var schemaVersion: String? = null,
    @SerializedName("status")
    var status: String? = null
)