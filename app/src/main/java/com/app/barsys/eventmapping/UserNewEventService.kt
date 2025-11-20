package com.app.barsys.eventmapping


import android.content.Context
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserMixerModel
import com.app.barsys.models.UserModel
import com.app.barsys.utils.EventMappingHelper.getUnit
import com.app.barsys.utils.EventMappingHelper.sendAnalyticsEvent

enum class AppEvent(val value: String) {
    bluetooth_connected("bluetooth_connected"),
    bluetooth_disconnected("bluetooth_disconnected"),
    bluetooth_connection_lost("bluetooth_connection_lost"),

    login_get_otp("login_get_otp"),
    login_resend_OTP("login_resend_OTP"),
    login_fail("login_fail"),
    login_successful("login_successful"),
    login_redirect("login_redirect"),

    signup_begin("signup_begin"),
    view_signup_terms_of_service("view_signup_terms_of_service"),
    view_signup_privacy_policy("view_signup_privacy_policy"),
    signup_get_otp("signup_get_otp"),
    signup_resend_otp("signup_resend_otp"),
    signup_fail("signup_fail"),
    signup_successful("signup_successful"),

    craft_begin("craft_begin"),
    craft_glass_placed("craft_glass_placed"),
    craft_glass_lifted("craft_glass_lifted"),
    craft_cancelled("craft_cancelled"),
    craft_completed("craft_completed"),
    craft_make_again("craft_make_again"),
    craft_customise("craft_customise"),

    view_recipe("view_recipe"),
    view_mixlist("view_mixlist")
}

object UserNewEventService {

    fun loginSuccessfulAnalyticsEvent(context: Context, phoneNumber: String? = null) {
        val properties = phoneNumber?.let {
            PropertiesEvent(phoneNumber = it)
        } ?: PropertiesEvent()   // empty {}
        sendAnalyticsEvent(context, AppEvent.signup_begin.toString(), properties)
    }

    fun loginDirectlyAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(context, AppEvent.login_redirect.toString())
    }

    fun getLoginOTPAnalyticsEvent(context: Context, phoneNumber: String?) {
        val properties = phoneNumber?.let { PropertiesEvent(phoneNumber = it) }
        sendAnalyticsEvent(context, AppEvent.login_get_otp.toString(),properties!!)
    }

    fun resendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_resend_OTP.toString(), properties)
    }

    fun loginFailAnalyticsEvent(context: Context, phoneNumber: String? = null) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_fail.toString(), properties)
    }

    fun signupFailAnalyticsEvent(context: Context) {
        sendAnalyticsEvent(context, AppEvent.signup_fail.toString())
    }

    fun loginSuccessfulAnalyticsEventWithPhone(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_successful.toString(), properties)
    }

    fun signupResendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_resend_otp.toString(), properties)
    }

    fun signupGetOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_get_otp.toString(), properties)
    }

    fun termsOfServiceAnalyticsEvent(context: Context) {
        val event =AppEvent.view_signup_terms_of_service

        sendAnalyticsEvent(context, event.toString())
    }
    fun privacyPolicyAnalyticsEvent(context: Context) {
        val event = AppEvent.view_signup_privacy_policy
        sendAnalyticsEvent(context, event.toString())
    }

    fun signupSuccessfulOTPAnalyticsEvent(context: Context, loggedInUser: UserModel?) {
        val properties = PropertiesEvent(
            fullName = loggedInUser?.username ?: "",
            dateOfBirth = loggedInUser?.dateOfBirth?.toString() ?: "",
            phoneNumber = loggedInUser?.phone_number ?: ""
        )
        sendAnalyticsEvent(context, AppEvent.signup_successful.toString(), properties)
    }

    fun deviceConnectedAnalyticsEvent(
        context: Context,
        legacyId: String? = null,
        
    ) {
        sendAnalyticsEvent(
            context,
            AppEvent.bluetooth_connected.toString(),
            legacyEventId = legacyId
        )
    }

    fun deviceDisconnectedAnalyticsEvent(
        context: Context,
        legacyId: String? = null,
        
    ) {
        sendAnalyticsEvent(
            context,
            AppEvent.bluetooth_disconnected.toString(),
            legacyEventId = legacyId
        )
    }

    fun deviceConnectionLostAnalyticsEvent(
        context: Context,
        legacyId: String? = null,
        
    ) {
        sendAnalyticsEvent(
            context,
            AppEvent.bluetooth_connection_lost.toString(),
            legacyEventId = legacyId
        )
    }

    // Recipe event
    fun recipeAnalyticsEvent(
        context: Context,
        recipe: RecipeModel? = null,
        legacyId: String? = null,
        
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
                            primaryIngredientType = "base",
                            secondaryIngredientType =  it.name ?: "",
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
        userMixList: UserInventoryMixerModel?,
        barsysMixList: UserInventoryMixerModel?,
        
    ) {
        val properties = PropertiesEvent().apply {

            mixlistId = barsysMixList?.id?.toString() ?: userMixList?.id?.toString()
            mixlistName = barsysMixList?.name ?: userMixList?.name
            mixlistImg = userMixList?.image ?: ""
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
        legacyId: String? = null,
        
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
        userNewEventID: String,
        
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
        userNewEventID: String,
        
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
        userNewEventID: String,
        
    ) {
        sendAnalyticsEvent(
            context, AppEvent.craft_make_again.toString(),
            legacyEventId = userLegacyEventID,
            parentEventId = userNewEventID
        )
    }

 /*   fun craftCompletedAnalyticsEvent(
        context: Context, recipe: RecipeModel? = null,
        drinksPouredArray: List<DrinksListModel> = emptyList(),
        userLegacyEventID: String,
        userNewEventID: String,
        
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            pouredIngredients = mutableListOf<PouredIngredientEvent>().apply {
                recipe?.curatedIngredientsBaseModels?.forEach { base ->
                    drinksPouredArray.find { it.name.equals(base.name, ignoreCase = true) }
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
                    drinksPouredArray.find { it.name.equals(mixer.name, ignoreCase = true) }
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
        context: Context, recipe: RecipeModel? = null,
        drinksPouredArray: List<DrinksListModel> = emptyList(),
        userLegacyEventID: String,
        userNewEventID: String,
        
    ) {
        val properties = PropertiesEvent().apply {
            recipeId = recipe?.id?.toString() ?: "0"

            recipeName = recipe?.name ?: ""
            pouredIngredients = mutableListOf<PouredIngredientEvent>()
            unpouredIngredients = mutableListOf<UnpouredIngredientEvent>()

            recipe?.curatedIngredientsBaseModels?.forEach { base ->
                val poured = drinksPouredArray.find { it.name.equals(base.name, ignoreCase = true) }
                if (poured?.isCompleted == true) {
                    pouredIngredients?.add(
                        PouredIngredientEvent(
                            ingredientName = base.name ?: "",
                            primaryIngredientType = "base",
                            secondaryIngredientType = "base",
                            perishable = false,
                            pouredQuantity = poured.pouredQuantity,
                            unitOfMeasurement = "ML"
                        )
                    )
                } else {
                    unpouredIngredients?.add(
                        UnPouredIngredientEvent(
                            ingredientName = base.name ?: "",
                            primaryIngredientType = "base",
                            secondaryIngredientType = "base",
                            perishable = false
                        )
                    )
                }
            }

            recipe?.curatedMixersBaseModels?.forEach { mixer ->
                val poured =
                    drinksPouredArray.find { it.name.equals(mixer.name, ignoreCase = true) }
                if (poured?.isCompleted == true) {
                    pouredIngredients?.add(
                        PouredIngredientEvent(
                            ingredientName = mixer.name ?: "",
                            primaryIngredientType = "mixer",
                            secondaryIngredientType = "mixer",
                            perishable = true,
                            pouredQuantity = poured.pouredQuantity,
                            unitOfMeasurement = "ML"
                        )
                    )
                } else {
                    unpouredIngredients?.add(
                        UnpouredIngredientEvent(
                            ingredientName = mixer.name ?: "",
                            primaryIngredientType = "mixer",
                            secondaryIngredientType = "mixer",
                            perishable = true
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
    }*/
}
