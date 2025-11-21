package com.app.barsys.eventmapping

import com.google.gson.annotations.SerializedName

// MARK: - Root Model
data class AnalyticsRequest(
    @SerializedName("debug") val debug: Boolean,
    @SerializedName("device") val device: DeviceEvent,
    @SerializedName("event") val event: String,
    @SerializedName("parent_event_id") val parentEventId: String? = null,
    @SerializedName("legacy_event_id") val legacyEventId: String? = null,
    @SerializedName("properties") val properties:Map<String, Any?>,
    @SerializedName("recipe_source") val recipe_source: String? = null,
    @SerializedName("schema_version") val schemaVersion: String,
    @SerializedName("session") val session: SessionEvent,
    @SerializedName("source") val source: SourceEvent,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("user") val user: UsersEvent,

)

// MARK: - Source
data class SourceEvent(
    @SerializedName("product") val product: String,
    @SerializedName("version") val version: String,
    @SerializedName("environment") val environment: String
)

// MARK: - User
data class UsersEvent(
    @SerializedName("user_id") val userId: String,
    @SerializedName("anonymous_id") val anonymousId: String,
    @SerializedName("locale") val locale: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("timezone_offset") val timezoneOffset: String,

)

// MARK: - Session
data class SessionEvent(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("ip") val ip: String,
    @SerializedName("network") val network: String,
    @SerializedName("mobile_type") val mobileType: String,
    @SerializedName("mobile_model") val mobileModel: String,
    @SerializedName("mobile_os") val mobileOs: String,
    @SerializedName("mobile_os_version") val mobileOsVersion: String

)

// MARK: - Device
data class DeviceEvent(
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("device_type") val deviceType: String
)
data class PropertiesEvent(
    @SerializedName("full_name") var fullName: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("date_of_birth") var dateOfBirth: String? = null,
    @SerializedName("phone_number") var phoneNumber: String? = null,

    @SerializedName("recipe_id") var recipeId: String? = null,
    @SerializedName("recipe_name") var recipeName: String? = null,
    @SerializedName("recipe_img") var recipeImg: String? = null,
    @SerializedName("ingredients") var ingredients: List<IngredientsEvent>? = null,
    @SerializedName("mixlist_id") var mixlistId: String? = null,
    @SerializedName("mixlist_name") var mixlistName: String? = null,
    @SerializedName("mixlist_img") var mixlistImg: String? = null,
    @SerializedName("recipe") var recipe: List<PropertiesEvent>? = null,
    @SerializedName("volume_ml") val volumeMl: Int? = null,

    @SerializedName("poured_ingredients") var pouredIngredients: List<PouredIngredientEvent>? = null,
    @SerializedName("Unpoured_ingredients") var unpouredIngredients: List<UnpouredIngredientEvent>? = null
)

// MARK: - Poured Ingredient
data class PouredIngredientEvent(
    @SerializedName("ingredient_name") val ingredientName: String,
    @SerializedName("primary_ingredient_type") val primaryIngredientType: String,
    @SerializedName("secondary_ingredient_type") val secondaryIngredientType: String,
    @SerializedName("perishable") val perishable: Boolean,
    @SerializedName("poured_quantity") val pouredQuantity: Double,
    @SerializedName("unit_of_measurement") val unitOfMeasurement: String
)

// MARK: - Unpoured Ingredient
data class UnpouredIngredientEvent(
    @SerializedName("ingredient_name") val ingredientName: String,
    @SerializedName("primary_ingredient_type") val primaryIngredientType: String,
    @SerializedName("secondary_ingredient_type") val secondaryIngredientType: String,
    @SerializedName("perishable") val perishable: Boolean
)

// MARK: - Ingredient
data class IngredientsEvent(
    @SerializedName("ingredient_name") val ingredientName: String,
    @SerializedName("primary_ingredient_type") val primaryIngredientType: String? = "",
    @SerializedName("secondary_ingredient_type") val secondaryIngredientType: String? = "",
    @SerializedName("perishable") val perishable: Boolean? = false,
    @SerializedName("poured_ingredients") val poured_ingredients: Boolean,
    @SerializedName("quantity") val quantity: String? = "",
    @SerializedName("unit_of_measurement") val unitOfMeasurement: String? = ""
)

// MARK: - Analytics Event Response
data class AnalyticsEventResponse(
    @SerializedName("event_id") val eventID: String,
    @SerializedName("created_at") val createdAt: String? = "",
    @SerializedName("event") val event: String? = "",
    @SerializedName("message") val message: String? = "",
    @SerializedName("properties_parsed") val propertiesParsed: Boolean? = false,
    @SerializedName("schema_version") val schemaVersion: String? = "",
    @SerializedName("status") val status: String? = ""
)

data class DrinksListModel(
    var id: Int = 0,
    val index: Int,
    val name: String,
    val quantity: Double, // Renamed from 'quuantiy' to 'quantity' for correctness
    val type: String,
    var isCompleted: Boolean,
    var pouredQuantity: Double = 0.0
)
