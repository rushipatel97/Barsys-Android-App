package com.app.barsys.eventmapping


import android.content.Context
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EventMappingHelper.getUnit
import com.app.barsys.utils.EventMappingHelper.sendAnalyticsEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class AppEvent(val value: String) {

    //Signup Key
    signup_begin("signup_begin"),
    view_signup_privacy_policy("view_signup_privacy_policy"), view_signup_terms_of_service("view_signup_terms_of_service"),
    signup_get_otp("signup_get_otp"),
    signup_resend_otp("signup_resend_otp"),
    signup_fail("signup_fail"),
    signup_successful("signup_successful"),

    //Login Key
    login_redirect("login_redirect"), login_get_otp("login_get_otp"), login_resend_OTP("login_resend_OTP"), login_fail(
        "login_fail"
    ),
    login_successful("login_successful"),

    //BLE Key
    bluetooth_connected("bluetooth_connected"), bluetooth_disconnected("bluetooth_disconnected"), bluetooth_connection_lost(
        "bluetooth_connection_lost"
    ),

    //Craft Key
    craft_begin("craft_begin"),
    craft_glass_placed("craft_glass_placed"),
    craft_glass_lifted("craft_glass_lifted"),
    craft_cancelled("craft_cancelled"),
    craft_completed("craft_completed"),
    craft_make_again("craft_make_again"),
    craft_customise("craft_customise"),

    //Recipe and mixlist Key
    view_recipe("view_recipe"),
    view_mixlist("view_mixlist")
}

object UserNewEventService {
    fun signupBeginAnalyticsEvent(context: Context, phoneNumber: String? = null) {
        // val properties = phoneNumber?.let { PropertiesEvent(phoneNumber = it) } ?: PropertiesEvent(phoneNumber = null)
        sendAnalyticsEvent(context, AppEvent.signup_begin.toString())
    }

    fun privacyPolicyAnalyticsEvent(context: Context) {
        val event = AppEvent.view_signup_privacy_policy
        sendAnalyticsEvent(context, event.toString())
    }

    fun termsOfServiceAnalyticsEvent(context: Context) {
        val event = AppEvent.view_signup_terms_of_service
        sendAnalyticsEvent(context, event.toString())
    }

    fun signupGetOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_get_otp.toString(), properties)
    }

    fun signupResendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        //   val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_resend_otp.toString())
    }

    fun signupFailAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(context, AppEvent.signup_fail.toString())
    }

    fun signupSuccessfulAnalyticsEvent(context: Context) {
        val userName = Config.getPrefString(Constants.userName)
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val phoneNumber = Config.getPrefString(Constants.phoneNumber)
        val date = Date(dateOfBirth * 1000)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formattedDate = sdf.format(date)
        val properties = PropertiesEvent(
            fullName = userName ?: "",
            dateOfBirth = formattedDate ?: "",
            phoneNumber = phoneNumber ?: ""
        )
        sendAnalyticsEvent(context, AppEvent.signup_successful.toString(), properties)
    }
    fun loginDirectlyAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(context, AppEvent.login_redirect.toString())
    }
    fun getLoginOTPAnalyticsEvent(context: Context, phoneNumber: String?) {
        val properties = phoneNumber?.let { PropertiesEvent(phoneNumber = it) }
        sendAnalyticsEvent(context, AppEvent.login_get_otp.toString(), properties!!)
    }
    fun resendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_resend_OTP.toString(), properties)
    }
    fun loginFailAnalyticsEvent(context: Context, phoneNumber: String? = null) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_fail.toString(), properties)
    }
    fun loginSuccessfulAnalyticsEventWithPhone(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_successful.toString(), properties)
    }
    fun deviceConnectedAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(
            context,
            AppEvent.bluetooth_connected.toString(),
        )
    }

    fun deviceDisconnectedAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(
            context, AppEvent.bluetooth_disconnected.toString()
        )
    }

    fun deviceConnectionLostAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(
            context, AppEvent.bluetooth_connection_lost.toString()
        )
    }

    // Recipe event
    fun recipeAnalyticsEvent(
        context: Context,
        recipe: RecipeModel? = null,
        legacyId: String? = null
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            recipeImg = recipe?.image ?: ""
            ingredients = mutableListOf<IngredientsEvent>().apply {
                recipe?.curatedIngredientsBaseModels?.forEach {
                    add(
                        IngredientsEvent(
                            ingredientName = it.name ?: "",
                            primaryIngredientType = "base", secondaryIngredientType = it.name ?: "",
                            perishable = false,
                            poured_ingredients = false,
                            quantity = it.baseQuantValue.toString() ?: "0.0",
                            unitOfMeasurement = "ML"
                        )
                    )
                }
                recipe?.curatedMixersBaseModels?.forEach {
                    add(
                        IngredientsEvent(

                            ingredientName = it.name ?: "",
                            primaryIngredientType = "mixer",
                            secondaryIngredientType = it.name ?: "",
                            perishable = true,
                            poured_ingredients = false,
                            quantity = it.mixerQuantValue.toString() ?: "0.0",
                            unitOfMeasurement = "ML"
                        )
                    )
                }
                recipe?.curatedIngredientsGarnishModels?.forEach { garnish ->
                    val garnishMetric = getUnit((garnish.garnishQuantMetric ?: "").toString())
                    val ingredientType =
                        if (garnish.requiredExtra == 1) "additional_garnish" else "garnish"
                    add(
                        IngredientsEvent(
                            ingredientName = garnish.name ?: "",
                            primaryIngredientType = ingredientType,
                            secondaryIngredientType = ingredientType,
                            perishable = false,
                            poured_ingredients = false,
                            quantity = garnish.garnishQuantValue.toString() ?: "0.0",
                            unitOfMeasurement = garnishMetric
                        )
                    )
                }
            }
        }
        sendAnalyticsEvent(
            context,
            AppEvent.view_recipe.toString(),
            properties,
            legacyEventId = legacyId
        )
    }

    fun mixlistAnalyticsEvent(
        context: Context,
        recipes: List<RecipeModel>?,
        barsysMixListId: String?,
        barsysMixListName: String?,
        barsysMixListImg: String?
    ) {
        val properties = PropertiesEvent().apply {

            mixlistId = barsysMixListId ?: ""
            mixlistName = barsysMixListName ?: ""
            mixlistImg = barsysMixListImg ?: ""
            recipe = mutableListOf<PropertiesEvent>().apply {
                recipes?.forEach { recipe ->
                    val recipeProperties = PropertiesEvent().apply {
                        recipeId = recipe.id?.toString() ?: "0"
                        recipeName = recipe.name ?: ""
                        ingredients = mutableListOf<IngredientsEvent>().apply {
                            recipe.curatedIngredientsBaseModels?.forEach { base ->
                                add(
                                    IngredientsEvent(
                                        ingredientName = base.name ?: "",
                                        primaryIngredientType = "base",
                                        secondaryIngredientType = "base",
                                        perishable = false,
                                        poured_ingredients = false,
                                        quantity = base.baseQuantValue.toString() ?: "0.0",
                                        unitOfMeasurement = "ML"
                                    )
                                )
                            }
                            recipe.curatedMixersBaseModels?.forEach { mixer ->
                                add(
                                    IngredientsEvent(
                                        ingredientName = mixer.name ?: "",
                                        primaryIngredientType = "mixer",
                                        secondaryIngredientType = "mixer",
                                        perishable = true,
                                        poured_ingredients = false,
                                        quantity = mixer.mixerQuantValue.toString() ?: "0.0",
                                        unitOfMeasurement = "ML"
                                    )
                                )
                            }
                        }
                    }
                    add(recipeProperties)
                }
            }
        }
        sendAnalyticsEvent(context, AppEvent.view_mixlist.toString(), properties)
    }

    fun craftBeginAnalyticsEvent(
        context: Context,
        recipe: RecipeModel? = null,
        legacyId: String? = null
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            ingredients = mutableListOf<IngredientsEvent>().apply {
                recipe?.curatedIngredientsBaseModels?.forEach { base ->
                    add(
                        IngredientsEvent(
                            ingredientName = base.name ?: "",
                            primaryIngredientType = "base",
                            secondaryIngredientType = "base",
                            perishable = false,
                            poured_ingredients = false,
                            quantity = base.baseQuantValue.toString() ?: "0.0",
                            unitOfMeasurement = "ML"
                        )
                    )
                }
            }
        }
        sendAnalyticsEvent(
            context,
            AppEvent.craft_begin.toString(),
            properties,
            legacyEventId = legacyId
        )
    }

    fun craftGlassPlacedAnalyticsEvent(
        context: Context,
        userLegacyEventID: String,
        userNewEventID: String
    ) {
        sendAnalyticsEvent(
            context, AppEvent.craft_glass_placed.toString(),
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

    fun craftGlassLiftedAnalyticsEvent(
        context: Context,
        userLegacyEventID: String,
        userNewEventID: String
    ) {
        sendAnalyticsEvent(
            context, AppEvent.craft_glass_lifted.toString(),
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

    fun craftMakeAgainAnalyticsEvent(
        context: Context,
        userLegacyEventID: String,
        userNewEventID: String
    ) {
        sendAnalyticsEvent(
            context, AppEvent.craft_make_again.toString(),
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

    fun craftCustomiseAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(context, AppEvent.craft_customise.toString())
    }

    fun craftCompletedAnalyticsEvent(
        context: Context,
        recipe: RecipeModel? = null,
        drinksPouredArray: List<PouredIngredientEvent> = emptyList(),
        userLegacyEventID: String,
        userNewEventID: String
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            pouredIngredients = mutableListOf<PouredIngredientEvent>().apply {
                recipe?.curatedIngredientsBaseModels?.forEach { base ->
                    drinksPouredArray.find {
                        it.ingredientName.equals(
                            base.name,
                            ignoreCase = true
                        )
                    }
                        ?.let { poured ->
                            add(
                                PouredIngredientEvent(
                                    ingredientName = base.name ?: "",
                                    primaryIngredientType = "base",
                                    secondaryIngredientType = "base",
                                    perishable = false,
                                    pouredQuantity = poured.pouredQuantity,
                                    unitOfMeasurement = "ML"
                                )
                            )
                        }
                }
                recipe?.curatedMixersBaseModels?.forEach { mixer ->
                    drinksPouredArray.find {
                        it.ingredientName.equals(
                            mixer.name,
                            ignoreCase = true
                        )
                    }
                        ?.let { poured ->
                            add(
                                PouredIngredientEvent(
                                    ingredientName = mixer.name ?: "",
                                    primaryIngredientType = "mixer",
                                    secondaryIngredientType = "mixer",
                                    perishable = true,
                                    pouredQuantity = poured.pouredQuantity,
                                    unitOfMeasurement = "ML"
                                )
                            )
                        }
                }
                recipe?.curatedIngredientsGarnishModels?.forEach { garnish ->
                    val garnishMetric = getUnit((garnish.garnishQuantMetric ?: "").toString())
                    val ingredientType =
                        if (garnish.requiredExtra == 1) "additional_garnish" else "garnish"
                    add(
                        PouredIngredientEvent(
                            ingredientName = garnish.name ?: "",
                            primaryIngredientType = ingredientType,
                            secondaryIngredientType = ingredientType,
                            perishable = false,
                            pouredQuantity = 0.0,
                            unitOfMeasurement = garnishMetric
                        )
                    )
                }
            }
        }

        sendAnalyticsEvent(
            context, AppEvent.craft_completed.toString(),
            properties,
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

    fun craftCancelledAnalyticsEvent(
        context: Context,
        recipe: RecipeModel? = null,
        drinksPouredArray: List<PouredIngredientEvent> = emptyList(),
        userLegacyEventID: String,
        userNewEventID: String
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            pouredIngredients = mutableListOf<PouredIngredientEvent>().apply {
                recipe?.curatedIngredientsBaseModels?.forEach { base ->
                    drinksPouredArray.find {
                        it.ingredientName.equals(
                            base.name,
                            ignoreCase = true
                        )
                    }?.let { poured ->
                            add(
                                PouredIngredientEvent(
                                    ingredientName = base.name ?: "",
                                    primaryIngredientType = "base",
                                    secondaryIngredientType = "base",
                                    perishable = false,
                                    pouredQuantity = poured.pouredQuantity,
                                    unitOfMeasurement = "ML"
                                )
                            )
                        }
                }
                recipe?.curatedMixersBaseModels?.forEach { mixer ->
                    drinksPouredArray.find {
                        it.ingredientName.equals(
                            mixer.name,
                            ignoreCase = true
                        )
                    }?.let { poured ->
                            add(
                                PouredIngredientEvent(
                                    ingredientName = mixer.name ?: "",
                                    primaryIngredientType = "mixer",
                                    secondaryIngredientType = "mixer",
                                    perishable = true,
                                    pouredQuantity = poured.pouredQuantity,
                                    unitOfMeasurement = "ML"
                                )
                            )
                        }
                }
                recipe?.curatedIngredientsGarnishModels?.forEach { garnish ->
                    val garnishMetric = getUnit((garnish.garnishQuantMetric ?: "").toString())
                    val ingredientType =
                        if (garnish.requiredExtra == 1) "additional_garnish" else "garnish"
                    add(
                        PouredIngredientEvent(
                            ingredientName = garnish.name ?: "",
                            primaryIngredientType = ingredientType,
                            secondaryIngredientType = ingredientType,
                            perishable = false,
                            pouredQuantity = 0.0,
                            unitOfMeasurement = garnishMetric
                        )
                    )
                }
            }
        }

        sendAnalyticsEvent(
            context, AppEvent.craft_cancelled.toString(),
            properties,
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

}
