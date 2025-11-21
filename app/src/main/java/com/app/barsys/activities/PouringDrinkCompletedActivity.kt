package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StatEventIngredients
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class PouringDrinkCompletedActivity : BaseActivity(), ConnectionListener {

    private lateinit var closeImg: ImageView
    private var recipeModel: RecipeModel? = null
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var isDeviceConnected = true
    private var isFromParentChildCheck: Boolean = false
    private var parentChildMap = HashMap<Int, Int>()
    private var parentChildJson: String = ""
    private var isFromMixologist: Boolean = false
    private var recipeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_drink_completed)
        ConnectionReceiver.bindListener(this)
        activity = this

        recipeId = intent.getIntExtra("recipeId", 0)
        isFromMixologist = intent.getBooleanExtra("from_mixologist", false)
        if (recipeId > 0) {
            if (isFromMixologist) {
                recipeModel = Config.getMixologistRecipe(this, recipeId)
            } else {
                recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)

                if (recipeModel != null) {
                    recipeModel?.curatedIngredientsGarnishModels =
                        (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                            ?.getAllRequired(recipeModel!!.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                } else {
                    recipeModel = Constants.setCustomRecipeData(this, recipeId)
                }
            }
        } else {
            mixerItemList =
                (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            liquorItemList =
                (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!

            recipeModel = createCustomRecipeModel(mixerItemList, liquorItemList)
        }

        isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
        if (isFromParentChildCheck) {
            parentChildJson = intent.getStringExtra("parentChildMapJson")!!
            if (parentChildJson.isNotEmpty()) {
                val gson = Gson()
                val type = object : TypeToken<HashMap<Int, Int>>() {}.type
                parentChildMap = gson.fromJson(parentChildJson, type)
            }
        }

        init()
    }

    /*fun updateToStationQuantity(message: String) {
        try {
            Log.e("checkMsgForCoaster", "callMethod2: ")
            val parsedData = Constants.parseMessage(message)
            parsedData.forEach { (stationName, quantity) ->

                AppDatabase.getDatabase(this)?.stationDao()!!.update(
                    stationName.toString(), quantity
                )
                Log.e("checkStationData", "Station Name: " + stationName)
                Log.e("checkStationData", "Quantities: " + quantity)
                val stationModel =
                    AppDatabase.getDatabase(this)!!.stationDao().getAll(stationName.toString())
                if (stationModel != null) {
                    updateStations(
                        this,
                        stationModel,
                        Constants.PutStations
                    )
                }
            }

        } catch (e: IllegalArgumentException) {
            println(e.message)
        }
    }*/

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        val cocktailsName: TextView = findViewById(R.id.cocktails_name_tv)
        val ingredient_tv: TextView = findViewById(R.id.ingredient_tv)
        val makeAgainTv: TextView = findViewById(R.id.make_again_tv)
        val customizeTv: TextView = findViewById(R.id.customize_tv)
        val item_name_tv: TextView = findViewById(R.id.item_name_tv)
        val info_tv: TextView = findViewById(R.id.info_tv)
        val doneTv: TextView = findViewById(R.id.done_tv)
        val statEventIngredients: ArrayList<StatEventIngredients>? =
            intent.getParcelableArrayListExtra("statEventIngredients")

        cocktailsName.text = recipeModel!!.name

        if (recipeModel!!.isCustom == 1) {
            val garnishModels: List<UserCuratedIngredientsGarnishModel> =
                AppDatabase.getDatabase(this)!!.userCuratedIngredientsGarnishDao()
                    .getAllNotRequired(recipeModel!!.id)
            val stringBuilder = StringBuilder()

            for (i in garnishModels.indices) {
                val name = AppDatabase.getDatabase(this)!!.garnishDao()!!
                    .getNameById(garnishModels[i].fkIngredientGarnish)
                if (i + 1 == garnishModels.size) {
                    stringBuilder.append(name)
                } else {
                    stringBuilder.append(name).append("\n")
                }
            }

            ingredient_tv.text = stringBuilder.toString().trim()

        } else {
            ingredient_tv.text = Config.getNonRequiredGarnish(this, recipeModel!!.id, true)[0]
        }

        if (ingredient_tv.text.toString().trim().isEmpty()) {
            info_tv.visibility = View.GONE
            item_name_tv.text = "Your drink is completed. Enjoy!"
        }

        makeAgainTv.setOnClickListener {
            if (!isDeviceConnected) {
                showToast(resources.getString(R.string.str_no_device_is_connected))
                return@setOnClickListener
            } else if (BarsysApplication.drinkStarted) {
                showToast(resources.getString(R.string.str_please_lift_glass_to_complete_the_previous_make_process))
                return@setOnClickListener
            }

            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {

                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    var isLiqueurQuantityLow = false
                    var isMixerQuantityLow = false
                    val stationList = AppDatabase.getDatabase(this)?.stationDao()?.all
                    if (!stationList.isNullOrEmpty() && (recipeModel?.curatedIngredientsBaseModels!!.isNotEmpty() ||
                                recipeModel?.curatedMixersBaseModels!!.isNotEmpty())
                    ) {
                        for (item in stationList) {
                            for (lq in recipeModel?.curatedIngredientsBaseModels!!) {
                                if (item.quentity < lq.baseQuantValue && item.ingredient == lq.fkIngredientBase) {
                                    isLiqueurQuantityLow = true
                                    break
                                }
                            }
                            for (lq in recipeModel?.curatedMixersBaseModels!!) {
                                if (item.quentity < lq.mixerQuantValue && item.ingredient == lq.fkIngredientMixer) {
                                    isMixerQuantityLow = true
                                    break
                                }
                            }
                        }
                        if (isMixerQuantityLow || isLiqueurQuantityLow) {
                            showToast(getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                            return@setOnClickListener
                        }
                    }
                }

                UserNewEventService.craftMakeAgainAnalyticsEvent(context = this, userLegacyEventID = "Nil", userNewEventID = "Nil")
                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeId", recipeModel!!.id)
                intent.putExtra("isFromMakeAgain", true)
                intent.putExtra("from_mixologist", isFromMixologist)
                if (recipeModel!!.id == 0) {
                    intent.putExtra("liquorItemList", liquorItemList)
                    intent.putExtra("mixerItemList", mixerItemList)
                }
                /*val isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
                if (isFromParentChildCheck) {
                    val parentChildMapJson = intent.getStringExtra("parentChildMapJson")
                    intent.putExtra("isFromParentChildCheck", true)
                    intent.putExtra("parentChildMapJson", parentChildMapJson)
                }*/
                if (isFromParentChildCheck) {
                    intent.putExtra("isFromParentChildCheck", isFromParentChildCheck)
                    intent.putExtra("parentChildMapJson", parentChildJson)
                }
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
                finish()

            } else {
                showToast(resources.getString(R.string.str_device_not_connected))
            }

        }

        if (HomeActivity.isFromPartyMode) {
            customizeTv.visibility = View.GONE
        }

        customizeTv.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }

            if (BarsysApplication.drinkStarted) {
                showToast(resources.getString(R.string.str_please_lift_glass_to_complete_the_previous_make_process))
                return@setOnClickListener
            }

            if (recipeModel!!.id != 0) {
                if (RecipeActivity.isFromRecipeActivity) {
                    val broadcastIntent = Intent("customRecipeBroadcastReceiver")
                    sendBroadcast(broadcastIntent)
                } else if (HomeActivity.isFromHomeActivity) {
                    val homeScreenBroadCast = Intent("homeScreenCustomizeBroadCastReceiver")
                    homeScreenBroadCast.putExtra("recipeId", recipeId)
                    homeScreenBroadCast.putExtra("tab", 2)
                    homeScreenBroadCast.putExtra("fromRecipeDetails", true)
                    if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                        homeScreenBroadCast.putExtra("isFromParentChildCheck", true)
                        homeScreenBroadCast.putExtra(
                            "parentChildMapJson",
                            Gson().toJson(parentChildMap)
                        )
                    }
                    homeScreenBroadCast.putExtra("isCustom", recipeModel?.isCustom == 1)
                    sendBroadcast(homeScreenBroadCast)
                } else {
                    val craftChipBroadCast = Intent("craftChipBroadCastReceiver")
                    sendBroadcast(craftChipBroadCast)
                }
            }
            UserNewEventService.craftCustomiseAnalyticsEvent(context = this)
            finish()
        }

        doneTv.setOnClickListener {
            RecipeActivity.isFromRecipeActivity = false
            HomeActivity.isFromHomeActivity = false

            if (BarsysApplication.drinkStarted) {
                showToast(resources.getString(R.string.str_please_lift_glass_to_complete_the_previous_make_process))
                return@setOnClickListener
            }
            if (recipeModel!!.id == 0) {
                if (BarsysApplication.whichDeviceSelect != Constants.IS_BARSYS_360) {
                    val broadcastIntent = Intent("deleteRecipeBroadcastReceiver")
                    sendBroadcast(broadcastIntent)
                }
                try {
                    updateMake(
                        0,
                        0,
                        false,
                        ArrayList(),
                        recipeModel!!.isFromCreate,
                        1,
                        statEventIngredients!!
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }

            } else {
                if (recipeModel!!.isCustom == 1) {
                    try {
                        updateMake(
                            0,
                            recipeModel!!.id,
                            false,
                            ArrayList(),
                            recipeModel!!.isFromCreate,
                            1,
                            statEventIngredients!!
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    try {
                        updateMake(
                            recipeModel!!.id,
                            0,
                            false,
                            ArrayList(),
                            recipeModel!!.isFromCreate,
                            1,
                            statEventIngredients!!
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

            }

            finish()
        }

        closeImg.setOnClickListener {
            RecipeActivity.isFromRecipeActivity = false
            HomeActivity.isFromHomeActivity = false

            if (BarsysApplication.drinkStarted) {
                showToast(resources.getString(R.string.str_please_lift_glass_to_complete_the_previous_make_process))
                return@setOnClickListener
            }
            finish()
        }
    }

    override fun onConnectionChanged(state: Boolean) {
        isDeviceConnected = state
        if (!isDeviceConnected) {
            BarsysApplication.whichDeviceSelect = -1
            BarsysApplication.drinkStarted = false
        }
    }

}