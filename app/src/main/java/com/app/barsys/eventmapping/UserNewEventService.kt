package com.app.barsys.eventmapping


import android.content.Context
import android.util.Log
import com.app.barsys.application.BarsysApplication
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.deviceDisconnectByUser
import com.app.barsys.utils.Constants.deviceNameConect
import com.app.barsys.utils.Constants.deviceTypeConect
import com.app.barsys.utils.Constants.parentEvent
import com.app.barsys.utils.Constants.userLegacyEventID
import com.app.barsys.utils.EventMappingHelper.getUnit
import com.app.barsys.utils.EventMappingHelper.sendAnalyticsEvent
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class AppEvent(val value: String) {

    //Signup Key
    signup_begin("signup_begin"),
    view_signup_privacy_policy("view_signup_privacy_policy"),
    view_signup_terms_of_service("view_signup_terms_of_service"),
    signup_get_otp("signup_get_otp"),
    signup_resend_otp("signup_resend_otp"),
    signup_fail("signup_fail"),
    signup_successful("signup_successful"),

    //Login Key
    login_redirect("login_redirect"),
    login_get_otp("login_get_otp"),
    login_resend_OTP("login_resend_OTP"),
    login_fail(
        "login_fail"
    ),
    login_successful("login_successful"),

    //BLE Key
    bluetooth_connected("bluetooth_connected"),
    bluetooth_disconnected("bluetooth_disconnected"),
    bluetooth_connection_lost(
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
        val properties = PropertiesEvent()
        // val properties = phoneNumber?.let { PropertiesEvent(phoneNumber = it) } ?: PropertiesEvent(phoneNumber = null)
        sendAnalyticsEvent(context, AppEvent.signup_begin.toString(),"null",properties)
    }

    fun privacyPolicyAnalyticsEvent(context: Context) {
        val properties = PropertiesEvent()
        val event = AppEvent.view_signup_privacy_policy
        sendAnalyticsEvent(context, event.toString(),"null",properties)
    }

    fun termsOfServiceAnalyticsEvent(context: Context) {
        val properties = PropertiesEvent()
        val event = AppEvent.view_signup_terms_of_service
        sendAnalyticsEvent(context, event.toString(),"null",properties)
    }

    fun signupGetOTPAnalyticsEvent(context: Context,userName: String) {
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val phoneNumber = Config.getPrefString(Constants.phoneNumber)
        val date = Date(dateOfBirth * 1000)
        val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formattedDate = sdf.format(date)
        val properties = PropertiesEvent(fullName = userName, dateOfBirth = formattedDate, phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_get_otp.toString(),"null", properties)
    }

    fun signupResendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent()
        //   val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.signup_resend_otp.toString(),"null",properties)
    }

    fun signupFailAnalyticsEvent(context: Context) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(context, AppEvent.signup_fail.toString(),"null",properties)
    }

    fun signupSuccessfulAnalyticsEvent(context: Context) {
        val userName = Config.getPrefString(Constants.userName)
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val phoneNumber = Config.getPrefString(Constants.phoneNumber)
        val date = Date(dateOfBirth * 1000)
        val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formattedDate = sdf.format(date)
        val properties = PropertiesEvent(
            fullName = userName ?: "",
            dateOfBirth = formattedDate ?: "",
            phoneNumber = phoneNumber ?: ""
        )
        sendAnalyticsEvent(context, AppEvent.signup_successful.toString(), "null",properties)
    }
    fun loginDirectlyAnalyticsEvent(context: Context) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(context, AppEvent.login_redirect.toString(),"null",properties)
    }
    fun getLoginOTPAnalyticsEvent(context: Context, phoneNumber: String?) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_get_otp.toString(), "null",properties!!)
    }
    fun resendOTPAnalyticsEvent(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_resend_OTP.toString(), "null",properties)
    }
    fun loginFailAnalyticsEvent(context: Context, phoneNumber: String? = null) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_fail.toString(), "null",properties)
    }
    fun loginSuccessfulAnalyticsEventWithPhone(context: Context, phoneNumber: String) {
        val properties = PropertiesEvent(phoneNumber = phoneNumber)
        sendAnalyticsEvent(context, AppEvent.login_successful.toString(), "null",properties)
    }
    fun deviceConnectedAnalyticsEvent(context: Context, machineName: String,
                                     deviceType: String) {
        deviceTypeConect =deviceType ?: "nil"
        deviceNameConect = machineName ?: "nil"

        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context,
            AppEvent.bluetooth_connected.toString(),"null",properties
        )
    }

    fun deviceDisconnectedAnalyticsEvent(context: Context) {
        deviceDisconnectByUser = 1
        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context, AppEvent.bluetooth_disconnected.toString(),"null",properties
        )
    }

    fun deviceConnectionLostAnalyticsEvent(context: Context) {
        deviceDisconnectByUser = 0
        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context, AppEvent.bluetooth_connection_lost.toString(),"null",properties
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

            //    val addedNames = mutableSetOf<String>()

                recipe?.curatedIngredientsBaseModels?.forEach {
                    val name = it.name ?: ""
                //    if (addedNames.add(name)) {
                        add(
                            IngredientsEvent(
                                ingredientName = name,
                                primaryIngredientType = "base",
                                secondaryIngredientType = name,
                                perishable = false,
                                poured_ingredients = false,
                                quantity = it.baseQuantValue?.toString() ?: "0.0",
                                unitOfMeasurement = "ml" // FIXED
                            )
                        )
                    //}
                }

                recipe?.curatedMixersBaseModels?.forEach {
                    val name = it.name ?: ""
                  //  if (addedNames.add(name)) {
                        add(
                            IngredientsEvent(
                                ingredientName = name,
                                primaryIngredientType = "mixer",
                                secondaryIngredientType = name,
                                perishable = true,
                                poured_ingredients = false,
                                quantity = it.mixerQuantValue?.toString() ?: "0.0",
                                unitOfMeasurement = "ml" // FIXED
                            )
                        )
                  //  }
                }

                recipe?.curatedIngredientsGarnishModels?.forEach { garnish ->
                    val name = garnish.name ?: ""
                //    if (addedNames.add(name)) {
                        val garnishMetric = getUnit((garnish.garnishQuantMetric ?: "").toString())
                        add(
                            IngredientsEvent(
                                ingredientName = name,
                                primaryIngredientType = if (garnish.requiredExtra == 1) "additional_garnish" else "garnish",
                                secondaryIngredientType = name,
                                perishable = false,
                                poured_ingredients = false,
                                quantity = garnish.garnishQuantValue?.toString() ?: "0.0",
                                unitOfMeasurement =garnishMetric.lowercase() // FIXED
                            )
                        )
                //    }
                }
            }

        }
        sendAnalyticsEvent(
            context,
            AppEvent.view_recipe.toString(),
            "Barsys",properties,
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
            println("VIewList-->${recipes!![0].curatedIngredientsBaseModels}")
            mixlistId = barsysMixListId ?: ""
            mixlistName = barsysMixListName ?: ""
            mixlistImg = barsysMixListImg ?: ""

            recipe = mutableListOf<PropertiesEvent>().apply {
                recipes?.forEach { recipe ->
                    val recipeProperties = PropertiesEvent().apply {
                        recipeId = recipe.id?.toString() ?: "0"
                        recipeName = recipe.name ?: ""
                        Log.e("ING_BASE", recipe.curatedIngredientsBaseModels.toString())
                        Log.e("ING_MIXERS", recipe.curatedMixersBaseModels.toString())
                        Log.e("ING_GARNISH", recipe.curatedIngredientsGarnishModels.toString())
                        ingredients = mutableListOf<IngredientsEvent>().apply {

                            val addedNames = mutableSetOf<String>()

                            recipe?.curatedIngredientsBaseModels?.forEach {
                                val name = it.name ?: ""
                                if (addedNames.add(name)) {
                                    add(
                                        IngredientsEvent(
                                            ingredientName = name,
                                            primaryIngredientType = "base",
                                            secondaryIngredientType = name,
                                            perishable = false,
                                            poured_ingredients = false,
                                            quantity = it.baseQuantValue?.toString() ?: "0.0",
                                            unitOfMeasurement = "ml" // FIXED
                                        )
                                    )
                                }
                            }

                            recipe?.curatedMixersBaseModels?.forEach {
                                val name = it.name ?: ""
                                if (addedNames.add(name)) {
                                    add(
                                        IngredientsEvent(
                                            ingredientName = name,
                                            primaryIngredientType = "mixer",
                                            secondaryIngredientType = name,
                                            perishable = true,
                                            poured_ingredients = false,
                                            quantity = it.mixerQuantValue?.toString() ?: "0.0",
                                            unitOfMeasurement = "ml" // FIXED
                                        )
                                    )
                                }
                            }

                            recipe?.curatedIngredientsGarnishModels?.forEach { garnish ->
                                val name = garnish.name ?: ""
                                if (addedNames.add(name)) {
                                    val garnishMetric = getUnit((garnish.garnishQuantMetric ?: "").toString())
                                    add(
                                        IngredientsEvent(
                                            ingredientName = name,
                                            primaryIngredientType = if (garnish.requiredExtra == 1) "additional_garnish" else "garnish",
                                            secondaryIngredientType = name,
                                            perishable = false,
                                            poured_ingredients = false,
                                            quantity = garnish.garnishQuantValue?.toString() ?: "0.0",
                                            unitOfMeasurement =garnishMetric.lowercase() // FIXED
                                        )
                                    )
                                }
                            }

                        }
                    }
                    add(recipeProperties)
                }
            }
        }
        sendAnalyticsEvent(context, AppEvent.view_mixlist.toString(), "Barsys",properties)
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
                            unitOfMeasurement = "ml"
                        )
                    )
                }
            }
        }
        sendAnalyticsEvent(
            context,
            AppEvent.craft_begin.toString(),
            "Barsys", properties,
            legacyEventId = legacyId
        )
    }

    fun craftGlassPlacedAnalyticsEvent(
        context: Context,
    ) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context, AppEvent.craft_glass_placed.toString(),"Barsys",properties,
            legacyEventId = userLegacyEventID,
            parentEventId = parentEvent

        )
    }

    fun craftGlassLiftedAnalyticsEvent(
        context: Context,
    ) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context, AppEvent.craft_glass_lifted.toString(),"Barsys",properties,
            legacyEventId = userLegacyEventID,
            parentEventId = parentEvent

        )
    }

    fun craftMakeAgainAnalyticsEvent(
        context: Context,
    ) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(
            context, AppEvent.craft_make_again.toString(),"Barsys",properties,
            legacyEventId = userLegacyEventID,
            parentEventId = parentEvent
        )
    }

    fun craftCustomiseAnalyticsEvent(context: Context) {
        val properties = PropertiesEvent()
        sendAnalyticsEvent(context, AppEvent.craft_customise.toString(),"Barsys",properties)
    }

 fun craftCompletedAnalyticsEvent(
        context: Context,  recipe: RecipeModel? = null,
        drinksPouredArray: List<DrinksListModel> = emptyList()
    ) {
        val properties = PropertiesEvent()
        val ingredients = mutableListOf<IngredientsEvent>()

        properties.recipeId = recipe?.id?.toString() ?: "0"
        properties.recipeName = recipe?.name ?: ""
        properties.recipeImg = recipe?.image ?: ""

        recipe?.curatedIngredientsBaseModels?.forEach { base ->
            val findIndex = drinksPouredArray.indexOfFirst {
                it.name.equals(base.name, ignoreCase = true)
            }
            if (findIndex != -1) {
                val poured = drinksPouredArray[findIndex]
                val parentName = AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(
                    base.fkIngredientBase ?: 0
                )
                val dataRequest = IngredientsEvent(
                    ingredientName = base.name ?: "",
                    primaryIngredientType = "base",
                    secondaryIngredientType = parentName,
                    perishable = false,
                    quantity = poured.pouredQuantity.toString(),
                    unitOfMeasurement = "ml",
                    poured_ingredients = true
                )
                ingredients.add(dataRequest)
            }
        }

        recipe?.curatedMixersBaseModels?.forEach { mixer ->
            val findIndex = drinksPouredArray.indexOfFirst {
                it.name.equals(mixer.name, ignoreCase = true)
            }
            if (findIndex != -1) {
                val poured = drinksPouredArray[findIndex]
                val parentName =AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(
                    mixer.fkIngredientMixer ?: 0
                )
                val dataRequest = IngredientsEvent(
                    ingredientName = mixer.name ?: "",
                    primaryIngredientType = "mixer",
                    secondaryIngredientType = parentName,
                    perishable = true,
                    quantity = poured.pouredQuantity.toString(),
                    unitOfMeasurement = "ml",
                    poured_ingredients = true
                )
                ingredients.add(dataRequest)
            }
        }

        properties.ingredients = ingredients

        sendAnalyticsEvent(
            context, AppEvent.craft_completed.toString(),
            "Barsys",  properties,
            legacyEventId = "",
            parentEventId = parentEvent
        )

    }
     fun craftCancelledAnalyticsEvent(
         context: Context,
         recipe: RecipeModel? = null,
         drinksPouredArray: List<DrinksListModel> = emptyList()
     ) {
         val properties = PropertiesEvent()
         val ingredients = mutableListOf<IngredientsEvent>()

         properties.recipeId = recipe?.id?.toString() ?: "0"
         properties.recipeName = recipe?.name ?: ""
         properties.recipeImg = recipe?.image ?: ""

         recipe?.curatedIngredientsBaseModels?.forEach { base ->
             val findIndex = drinksPouredArray.indexOfFirst {
                 it.name.equals(base.name, ignoreCase = true)
             }
             if (findIndex != -1) {
                 val poured = drinksPouredArray[findIndex]
                 val parentName = AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(
                     base.fkIngredientBase ?: 0
                 )

                 val dataRequest = IngredientsEvent(
                     ingredientName = base.name ?: "",
                     primaryIngredientType = "base",
                     secondaryIngredientType = parentName,
                     perishable = false,
                     quantity = poured.pouredQuantity.toString(),
                     unitOfMeasurement = "ml",
                     poured_ingredients = poured.isCompleted
                 )
                 ingredients.add(dataRequest)
             }
         }

         recipe?.curatedMixersBaseModels?.forEach { mixer ->
             val findIndex = drinksPouredArray.indexOfFirst {
                 it.name.equals(mixer.name, ignoreCase = true)
             }
             if (findIndex != -1) {
                 val poured = drinksPouredArray[findIndex]
                 val parentName = AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(
                     mixer.fkIngredientMixer ?: 0)

                 val dataRequest = IngredientsEvent(
                     ingredientName = mixer.name ?: "",
                     primaryIngredientType = "mixer",
                     secondaryIngredientType = parentName,
                     perishable = true,
                     quantity = poured.pouredQuantity.toString(),
                     unitOfMeasurement = "ml",
                     poured_ingredients = poured.isCompleted
                 )
                 ingredients.add(dataRequest)
             }
         }

         properties.ingredients = ingredients

         sendAnalyticsEvent(
             context, AppEvent.craft_cancelled.toString(),
             "Barsys",properties,
             legacyEventId = "",
             parentEventId = parentEvent
         )

     }
}
