package com.app.barsys.eventmapping

import com.google.gson.annotations.SerializedName

// MARK: - Root Model
data class AnalyticsRequest(
    @SerializedName("debug") val debug: Boolean,
    @SerializedName("device") val device: DeviceEvent,
    @SerializedName("event") val event: String,
    @SerializedName("parent_event_id") val parentEventId: String? = null,
    @SerializedName("legacy_event_id") val legacyEventId: String? = null,
    @SerializedName("properties") val properties: PropertiesEvent? = null,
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
    @SerializedName("user_agent") val userAgent: String,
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

// MARK: - Properties
data class PropertiesEvent(
    // User Info
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("date_of_birth") val dateOfBirth: String? = null,
    @SerializedName("phone_number") val phoneNumber: String? = null,

    // Recipe Info
    @SerializedName("recipe_id") var recipeId: String? = null,
    @SerializedName("recipe_name") var recipeName: String? = null,
    @SerializedName("recipe_img") var recipeImg: String? = null,
    @SerializedName("ingredients") var ingredients: List<IngredientsEvent>? = null,
    @SerializedName("mixlist_id") var mixlistId: String? = null,
    @SerializedName("mixlist_name") var mixlistName: String? = null,
    @SerializedName("mixlist_img") var mixlistImg: String? = null,
    @SerializedName("recipe") var recipe: List<PropertiesEvent>? = null,
    @SerializedName("volume_ml") val volumeMl: Int?=null,
    // Crafting Info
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
    @SerializedName("primary_ingredient_type") val primaryIngredientType: String? = null,
    @SerializedName("secondary_ingredient_type") val secondaryIngredientType: String? = null,
    @SerializedName("perishable") val perishable: Boolean? = null,
    @SerializedName("poured_ingredients") val poured_ingredients: Boolean,
    @SerializedName("quantity") val quantity: String? = null,
    @SerializedName("unit_of_measurement") val unitOfMeasurement: String? = null
)

// MARK: - Analytics Event Response
data class AnalyticsEventResponse(
    @SerializedName("event_id") val eventID: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("event") val event: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("properties_parsed") val propertiesParsed: Boolean? = null,
    @SerializedName("schema_version") val schemaVersion: String? = null,
    @SerializedName("status") val status: String? = null
)


/*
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
    val properties: PropertiesEvent?,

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
    val recipeId: String?=null,

    @SerializedName("recipe_name")
    val recipeName: String?=null,

    @SerializedName("volume_ml")
    val volumeMl: Int?=null,

    @SerializedName("ingredients")
    val ingredients: List<IngredientEvent>?=null,

    @SerializedName("result")
    val result: String?=null,

    @SerializedName("phone_number")
    val phone_number: String?=null,

    @SerializedName("source")
    val source: String?=null,
)

data class IngredientEvent(
    @SerializedName("ingredient_id")
    val ingredientId: String?=null,

    @SerializedName("name")
    val name: String?=null,

    @SerializedName("ingredient_name")
    val ingredient_name: String?=null,

    @SerializedName("primary_ingredient_type")
    val primary_ingredient_type: String?=null,

    @SerializedName("secondary_ingredient_type")
    val secondary_ingredient_type: String?=null,

    @SerializedName("perishable")
    val perishable: String?=null,

    @SerializedName("quantity")
    val quantity: String?=null,

    @SerializedName("unit_of_measurement")
    val unit_of_measurement: String?=null,

    @SerializedName("ml")
    val ml: String? = null
)
*/
