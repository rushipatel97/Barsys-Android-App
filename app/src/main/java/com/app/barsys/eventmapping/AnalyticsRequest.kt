package com.app.barsys.eventmapping

import com.google.gson.annotations.SerializedName

data class AnalyticsRequest(
    @SerializedName("schema_version")
    val schemaVersion: String,

    @SerializedName("event")
    val event: String,

    @SerializedName("timestamp")
    val timestamp: String,

    @SerializedName("source")
    val source: SourceEvent,

    @SerializedName("user")
    val user: UserEvent,

    @SerializedName("session")
    val session: SessionEvent,

    @SerializedName("device")
    val device: DeviceEvent,

    @SerializedName("properties")
    val properties: PropertiesEvent,

    @SerializedName("debug")
    val debug: Boolean,

    @SerializedName("parent_event_id")
    val parentEventId: String?
)

data class SourceEvent(
    @SerializedName("product")
    val product: String,

    @SerializedName("version")
    val version: String,

    @SerializedName("environment")
    val environment: String
)

data class UserEvent(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("anonymous_id")
    val anonymousId: String,

    @SerializedName("account_id")
    val accountId: String,

    @SerializedName("locale")
    val locale: String,

    @SerializedName("timezone")
    val timezone: String
)

data class SessionEvent(
    @SerializedName("session_id")
    val sessionId: String,

    @SerializedName("ip")
    val ip: String,

    @SerializedName("user_agent")
    val userAgent: String,

    @SerializedName("network")
    val network: String
)

data class DeviceEvent(
    @SerializedName("device_id")
    val deviceId: String,

    @SerializedName("device_type")
    val deviceType: String,

    @SerializedName("os")
    val os: String,

    @SerializedName("os_version")
    val osVersion: String
)

data class PropertiesEvent(
    @SerializedName("recipe_id")
    val recipeId: String,

    @SerializedName("recipe_name")
    val recipeName: String,

    @SerializedName("volume_ml")
    val volumeMl: Int,

    @SerializedName("ingredients")
    val ingredients: List<IngredientEvent>,

    @SerializedName("result")
    val result: String
)

data class IngredientEvent(
    @SerializedName("ingredient_id")
    val ingredientId: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("ml")
    val ml: Int
)
