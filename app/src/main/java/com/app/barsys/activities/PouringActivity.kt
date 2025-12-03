package com.app.barsys.activities

import android.animation.ObjectAnimator
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.isSendMessage
import com.app.barsys.application.BarsysApplication.Companion.message
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.FrequentlyUsedIngredientsModel
import com.app.barsys.database.FrequentlyUsedIngredientsRepository
import com.app.barsys.eventmapping.DrinksListModel
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StatEvent
import com.app.barsys.models.StatEventIngredients
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Act
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.userLegacyEventID
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.urbanairship.UAirship
import com.urbanairship.analytics.CustomEvent
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import kotlin.concurrent.thread
import kotlin.math.round

class PouringActivity : BaseActivity(), ResponseInterface, ProgressListener, ConnectionListener {

    private lateinit var closeImg: ImageView
    private lateinit var lockIv: ImageView
    private lateinit var nowCraftTv: TextView
    private lateinit var ingredientNameTextView: TextView
    private lateinit var qtyTv: TextView
    private lateinit var addTv: TextView
    private lateinit var infoTv: TextView
    private lateinit var cocktailsNameTv: TextView
    private lateinit var progressLayout: LinearLayout
    private lateinit var context: Context
    private var totalCount = 4
    private var lastmessage = ""
    private val progressBars = java.util.ArrayList<ProgressBar>()
    private val names = java.util.ArrayList<String>()
    private val quantity = java.util.ArrayList<String>()
    private val ids = java.util.ArrayList<Int>()
    private val sendIds = java.util.ArrayList<Int>()
    private val basesMixers = java.util.ArrayList<Boolean>()
    private var isCancelled = false
    private var isWaitingForGlass = true
    private var pos = 0
    private var recipeModel: RecipeModel? = null
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var countDownTimer: CountDownTimer? = null
    private var isFromMakeAgain: Boolean = false
    private var isFromBarsys360: Boolean = false
    private var isFromParentChildCheck: Boolean = false
    private var parentChildJson: String = ""
    private var isMlSelect: Boolean = false
    private var statEventIngredients: ArrayList<StatEventIngredients> = ArrayList()
    private var deviceName = ""
    private lateinit var repository: FrequentlyUsedIngredientsRepository
    private var isFromMixologist: Boolean = false
    private var drinksListArr = mutableListOf<DrinksListModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring)

        repository = FrequentlyUsedIngredientsRepository(applicationContext)
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)

        isFromMakeAgain = intent.getBooleanExtra("isFromMakeAgain", false)
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        //activity = this
        if (isFromMakeAgain) {
            setOnResume()
            Handler().postDelayed(Runnable {
                mBindedService!!.startCommand()
            }, 2000)
        } else {
            setOnResume()
        }
        init()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (mBindedService != null && mBindedService!!.btConnect) {
            mBindedService!!.isCancellDrink = true
            mBindedService!!.sendMessage("202")
        }
    }


    private fun init() {
        deviceName = if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            "360"
        } else {
            "coaster"
        }
        registerScreenName(javaClass.simpleName)

        if (deviceName == "360") {
            Config.callAddActivity(
                this@PouringActivity,
                Act.craft360.value,
                Config.getPrefString(Constants.deviceName360)
            )
        } else {
            Config.callAddActivity(
                this@PouringActivity,
                Act.craftCoaster.value,
                Config.getPrefString(Constants.deviceNameCoaster)
            )
        }

        closeImg = findViewById(R.id.close_img)
        lockIv = findViewById(R.id.lockIv)
        nowCraftTv = findViewById(R.id.now_craft_tv)
        ingredientNameTextView = findViewById(R.id.item_name_tv)
        progressLayout = findViewById(R.id.progressLayout)
        addTv = findViewById(R.id.add_tv)
        qtyTv = findViewById(R.id.qty_tv)
        infoTv = findViewById(R.id.info_tv)
        cocktailsNameTv = findViewById(R.id.cocktails_name_tv)

        closeImg.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.isCancellDrink = true
                mBindedService!!.sendMessage("202,401")
            }
        }
        /*if (Commons.isHostModeEnable()) {
            lockIv.visibility = View.VISIBLE
        } else {
            lockIv.visibility = View.GONE
        }*/

        context = this

        val recipeId = intent.getIntExtra("recipeId", 0)
        isFromMixologist = intent.getBooleanExtra("from_mixologist", false)
        if (recipeId != 0) {
            if (isFromMixologist) {
                recipeModel = Config.getMixologistRecipe(this, recipeId)
            } else {
                recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)
                if (recipeModel != null) {
                    recipeModel!!.curatedIngredientsGarnishModels =
                        (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                            ?.getAllRequired(recipeModel!!.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!

                    if (recipeModel!!.id != 0) {
                        recipeModel!!.curatedIngredientsBaseModels =
                            AppDatabase.getDatabase(this)?.curatedIngredientsBaseDao()
                                ?.getAll(recipeModel!!.id) as ArrayList<CuratedIngredientsBaseModel>
                        recipeModel!!.curatedMixersBaseModels =
                            AppDatabase.getDatabase(this)?.curatedIngredientsMixerDao()
                                ?.getAll(recipeModel!!.id) as ArrayList<CuratedMixersBaseModel>
                    }
                    statsEventApiCall(recipeId, 0, 3)
                } else {
                    recipeModel = Constants.setCustomRecipeData(this, recipeId)
                    statsEventApiCall(0, recipeId, 3)
                }
            }
        } else {
            mixerItemList =
                (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            liquorItemList =
                (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            val liquors = liquorItemList.mapNotNull { it.title }
            airshipCustomMakeEvent()
            val repository = FrequentlyUsedIngredientsRepository(this) // or get from DI / singleton
            addIngredient(repository, liquors)

            recipeModel = createCustomRecipeModel(mixerItemList, liquorItemList)
            statsCustomMakeEventApiCall(liquorItemList, mixerItemList)
        }

        if (recipeModel == null) {
            return
        }

        if (recipeModel!!.curatedIngredientsBaseModels.isNotEmpty() ||
            recipeModel!!.curatedMixersBaseModels.isNotEmpty()
        ) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                isFromBarsys360 = true
                isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
                if (isFromParentChildCheck) {
                    parentChildJson = intent.getStringExtra("parentChildMapJson")!!
                    message = if (parentChildJson.isNotEmpty()) {
                        val gson = Gson()
                        val type = object : TypeToken<HashMap<Int, Int>>() {}.type
                        val parentChildMap: HashMap<Int, Int> = gson.fromJson(parentChildJson, type)
                        makeStringFor360(
                            recipeModel!!.curatedIngredientsBaseModels,
                            recipeModel!!.curatedMixersBaseModels,
                            parentChildMap
                        )
                    } else {
                        makeStringFor360(
                            recipeModel!!.curatedIngredientsBaseModels,
                            recipeModel!!.curatedMixersBaseModels
                        )
                    }
                } else {
                    message = makeStringFor360(
                        recipeModel!!.curatedIngredientsBaseModels,
                        recipeModel!!.curatedMixersBaseModels
                    )
                }

                Log.e("messageFor360", ": " + message)
            } else {
                isFromBarsys360 = false

                message = makeString(
                    recipeModel!!.curatedIngredientsBaseModels,
                    recipeModel!!.curatedMixersBaseModels
                )
            }


            if (message.equals("", ignoreCase = true)) {
                finish()
                return
            }
        } else {
            finish()
            return
        }

        if (recipeModel == null || recipeModel!!.name == null) {
            finish()
            return
        }

        cocktailsNameTv.text = recipeModel!!.name

        totalCount =
            recipeModel!!.curatedIngredientsBaseModels.size + recipeModel!!.curatedMixersBaseModels.size
        setProgressBar()

        for (i in 0 until recipeModel!!.curatedIngredientsBaseModels.size) {
            names.add(recipeModel!!.curatedIngredientsBaseModels[i].name!!)
            quantity.add(recipeModel!!.curatedIngredientsBaseModels[i].baseQuantValue.toString())
            ids.add(recipeModel!!.curatedIngredientsBaseModels[i].fkIngredientBase)
            basesMixers.add(true)
        }

        for (i in 0 until recipeModel!!.curatedMixersBaseModels.size) {
            names.add(recipeModel!!.curatedMixersBaseModels[i].name!!)
            quantity.add(recipeModel!!.curatedMixersBaseModels[i].mixerQuantValue.toString())
            ids.add(recipeModel!!.curatedMixersBaseModels[i].fkIngredientMixer)
            basesMixers.add(false)
        }

        activity = this

        isSendMessage = true
        if (!isFromMakeAgain) {
            mBindedService!!.startCommand()
        }

    }

    fun sendCommand(s: String) {
        if (s.equals("202,401", ignoreCase = true)) {
            runOnUiThread {
                if (mBindedService != null && mBindedService!!.isCancellDrink) {
                    mBindedService!!.isCancellDrink = false
                    showDrinkCancelled()
                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_drink_cancelled_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_system_reset_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
          UserNewEventService.craftCancelledAnalyticsEvent(this,recipeModel, drinksListArr)
            cancelledWithOutCompletionCustomEvent()
        } else if (s.equals("Bluetooth", ignoreCase = true)) {
            mBindedService!!.sendMessage(message)
        } else if (s.equals("BluetoothDisconnect", ignoreCase = true)) {
            showBluetoothDisconnected()
        }
    }

    private fun startAnimationFirst1(
        progressBar: ProgressBar,
        runningIngredient: String,
        quantity: String,
        position: Int
    ) {
        runOnUiThread {
            val progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100)
            progressAnimator.setDuration(500)
            progressAnimator.interpolator = LinearInterpolator()
            progressAnimator.start()
            Handler(Looper.getMainLooper()).post {
                ingredientNameTextView.text = runningIngredient
                println("Name==>1 $runningIngredient")
                if (isMlSelect) {
                    val mlqty = round(quantity.toDouble()).toInt()
                    qtyTv.text = "$mlqty ML"
                } else {
                    //  val ozqty = Constants.ozConverter(quantity.toDouble())
                    val ozqty = Constants.getOZToML(quantity)
                    qtyTv.text = "$ozqty OZ"
                }
            }
        }
    }

    fun setReadData(message: String) {
        if (message.contains("217,405") || message.equals("219,405", ignoreCase = true)) {
            //waiting for glass
            isWaitingForGlass = true
            UserNewEventService.craftGlassLiftedAnalyticsEvent(context = this)
            if (message.contains("217,405")) {
                runOnUiThread { showPlaceGlass() }
            } else {
                runOnUiThread { showPlaceGlassWithInfo() }
            }

            Log.e("checkGlass", "waiting glass: " + message)
        } else if (message.equals("217,401", ignoreCase = true) || message.equals(
                "219,401",
                ignoreCase = true
            )
        ) {
            //glass placed
            isWaitingForGlass = false
            runOnUiThread { showfullLayout() }
            if (message.equals("219,401", ignoreCase = true)) {
                runOnUiThread {
                    if (names.size > pos) {
                        ingredientNameTextView.text = names[pos]
                        println("Name==>2 ${ingredientNameTextView.text.toString()}")
                        if (isMlSelect) {
                            val mlqty = round(quantity[pos].toDouble()).toInt()
                            qtyTv.text = mlqty.toString() + " ML"
                        } else {
                            val ozqty = Constants.getOZToML(quantity[pos])
                            qtyTv.text = ozqty + " OZ"
                        }
                    }
                }
            }
            Log.e("checkGlass", "placed: " + message)
            UserNewEventService.craftGlassLiftedAnalyticsEvent(context = this)
        } else if (message.equals("218,$pos,405", ignoreCase = true)) {
            // First ingredient can be poured
            runOnUiThread {
                if (names.size > pos) {
                    ingredientNameTextView.text = names[pos]
                    println("Name==>3 ${ingredientNameTextView.text.toString()}")
                    if (isMlSelect) {
                        val mlqty = round(quantity[pos].toDouble()).toInt()
                        qtyTv.text = mlqty.toString() + " ML"
                    } else {
                        val ozqty = Constants.getOZToML(quantity[pos])
                        qtyTv.text = ozqty.toString() + " OZ"
                    }
                }
            }
        } else if (message.startsWith("231,")) {
            if (lastmessage.equals(message, ignoreCase = true)) {
                return
            }
            lastmessage = message
            if (totalCount > pos) {
                sendIds.add(ids[pos])
                if (pos + 1 > names.size) {
                    drinksListArr.add(
                        DrinksListModel(
                            id = pos,          // or any id you want
                            index = pos,
                            name = names[pos + 1],
                            quantity =  quantity[pos + 1].toDouble(),
                            pouredQuantity =  quantity[pos + 1].toDouble(),
                            type = "ingredient",     // set correct type
                            isCompleted = true
                        )
                    )
                    startAnimationFirst1(progressBars[pos], names[pos + 1], quantity[pos + 1], pos)
                } else {
                    drinksListArr.add(
                        DrinksListModel(
                            id = pos,          // or any id you want
                            index = pos,
                            name = names[pos],
                            quantity =  quantity[pos].toDouble(),
                            pouredQuantity =  quantity[pos].toDouble(),
                            type = "ingredient",     // set correct type
                            isCompleted = true
                        )
                    )
                    startAnimationFirst1(progressBars[pos], names[pos], quantity[pos], pos)
                }
                pos += 1
                try {
                    if (recipeModel?.isCustom === 1) {
                        if (basesMixers.size > pos - 1 && pos - 1 >= 0) {
                            updateMake(
                                0,
                                recipeModel!!.id,
                                basesMixers.get(pos - 1),
                                sendIds,
                                recipeModel!!.isFromCreate,
                                0,
                                statEventIngredients
                            )
                        }
                    } else {
                        if (basesMixers.size > pos - 1 && pos - 1 >= 0) {
                            updateMake(
                                recipeModel!!.id,
                                0,
                                basesMixers.get(pos - 1),
                                sendIds,
                                recipeModel!!.isFromCreate,
                                0,
                                statEventIngredients
                            )
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else if (message.equals("218,401", ignoreCase = true)) {
            //drink complete
        } else if (message.contains("221,405")) {
            //glass can be removed
            if (lastmessage.equals(message, ignoreCase = true)) {
                return
            }
            lastmessage = message
            runOnUiThread {
                if (isCancelled) {
                    isCancelled = false
                    return@runOnUiThread
                }
                var isAdditionalIngredient = false

                for (additional in recipeModel!!.curatedIngredientsGarnishModels) {
                    if (additional.requiredExtra == 1) {
                        isAdditionalIngredient = true
                        break
                    }
                }
               UserNewEventService.craftCompletedAnalyticsEvent(context = this,recipeModel, drinksPouredArray = drinksListArr)

                if (isAdditionalIngredient) {
                    val intent = Intent(this, PouringCompleteActivity::class.java)
                    intent.putExtra("recipeId", recipeModel!!.id)
                    intent.putExtra("statEventIngredients", statEventIngredients)
                    intent.putExtra("from_mixologist", isFromMixologist)
                    if (recipeModel!!.id == 0) {
                        intent.putExtra("liquorItemList", liquorItemList)
                        intent.putExtra("mixerItemList", mixerItemList)
                    }
                    if (isFromParentChildCheck) {
                        intent.putExtra("isFromParentChildCheck", isFromParentChildCheck)
                        intent.putExtra("parentChildMapJson", parentChildJson)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
                    intent.putExtra("recipeId", recipeModel!!.id)
                    intent.putExtra("statEventIngredients", statEventIngredients)
                    intent.putExtra("from_mixologist", isFromMixologist)
                    if (recipeModel!!.id == 0) {
                        intent.putExtra("liquorItemList", liquorItemList)
                        intent.putExtra("mixerItemList", mixerItemList)
                    }
                    if (isFromParentChildCheck) {
                        intent.putExtra("isFromParentChildCheck", isFromParentChildCheck)
                        intent.putExtra("parentChildMapJson", parentChildJson)
                    }
                    startActivity(intent)
                    finish()
                }
            }
            Log.e("checkGlass", "glass can be removed: " + message)
        } else if (message.equals("202,401", ignoreCase = true)) {
            runOnUiThread {
                if (mBindedService != null && mBindedService!!.isCancellDrink) {
                    mBindedService!!.isCancellDrink = false
                    if (!isWaitingForGlass) {
                        showDrinkCancelled()
                    } else {
                        finish()
                    }

                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_drink_cancelled_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    /*Toast.makeText(this, "System Reset Successfully", Toast.LENGTH_SHORT).show()
                    finish()*/
                    showDrinkCancelled()
                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_drink_cancelled_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                isCancelled = true
            }
            UserNewEventService.craftCancelledAnalyticsEvent(this,recipeModel, drinksListArr)
            cancelledWithOutCompletionCustomEvent()
            Log.e("checkGlass", "no msg: " + message)
        } else if (message.equals("221,401", ignoreCase = true)) {
            //glass removed
            Log.e("checkGlass", "glass removed: " + message)
            finish()
        }
    }

    private fun setProgressBar() {
        val paramMain = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        )
        val a = LinearLayout(this)
        a.orientation = LinearLayout.HORIZONTAL
        a.layoutParams = paramMain
        a.weightSum = totalCount.toFloat()
        val param = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1f
        )
        for (i in 0 until totalCount) {
            val firstVsiew = LinearLayout(this)
            firstVsiew.layoutParams = param
            firstVsiew.orientation = LinearLayout.HORIZONTAL
            val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
            progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#C68E73"))
            progressBar.progressDrawable = resources.getDrawable(R.drawable.progressbar)
            progressBar.setPadding(10, 3, 10, 3)
            progressBar.background = resources.getDrawable(R.drawable.progressbar_background)
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 15)
            progressBar.layoutParams = params
            firstVsiew.addView(progressBar)
            a.addView(firstVsiew)
            progressBars.add(progressBar)
        }
        progressLayout.addView(a)
    }

    private fun showBluetoothDisconnected() {
        var message =
            "The coaster is disconnected, please connect to the coaster to craft the recipe."
        if (isFromBarsys360) {
            message =
                "The Barsys360 is disconnected, please connect to the Barsys360 to craft the recipe."
        }
        AlertDialog.Builder(this, R.style.Theme_AppCompat_Dialog_Alert)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(
                android.R.string.ok
            ) { _: DialogInterface?, _: Int -> finish() }
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun makeString(
        cocktailIngredientModels: List<CuratedIngredientsBaseModel>,
        curatedMixersBaseModels: List<CuratedMixersBaseModel>
    ): String {
        //200,45,110,0,0,0,0,0,0,0,0,0,0,0,0
        val stringBuilder = StringBuilder()
        stringBuilder.append("200").append(",")

        //int unit = AppPreferences.getInstance().getPref().getInt("unit", 1);
        for (i in cocktailIngredientModels.indices) {
            var quantity = cocktailIngredientModels[i].baseQuantValue
            if (quantity < 5) {
                quantity = 5.0
            }
            stringBuilder.append(quantity).append(",")
        }
        for (i in curatedMixersBaseModels.indices) {
            var quantity = curatedMixersBaseModels[i].mixerQuantValue
            if (quantity < 5) {
                quantity = 5.0
            }
            stringBuilder.append(quantity).append(",")
        }
        val appendCount = 14 - (cocktailIngredientModels.size + curatedMixersBaseModels.size)
        for (i in 0 until appendCount) {
            if (i + 1 == appendCount) {
                stringBuilder.append("00.00")
            } else {
                stringBuilder.append("00.00").append(",")
            }
        }
        return stringBuilder.toString()
    }

    private fun makeStringFor360(
        cocktailIngredientModels: List<CuratedIngredientsBaseModel>,
        curatedMixersBaseModels: List<CuratedMixersBaseModel>
    ): String {
        //200,1,20,2,0,3,15,4,0,5,25,6,55,0,0

        val stationModelList =
            AppDatabase.getDatabase(this)!!.stationDao().all
        val result = mutableListOf<String>()
        result.add("200")

        for (station in stationModelList) {
            val ingredient =
                cocktailIngredientModels.find {
                    it.fkIngredientBase == station.ingredient && station.type.equals(
                        "0"
                    )
                }
            if (ingredient != null) {
                result.add(station.station_name.toString())
                result.add(ingredient.baseQuantValue.toString())
            }
        }

        for (station in stationModelList) {
            val ingredient =
                curatedMixersBaseModels.find {
                    it.fkIngredientMixer == station.ingredient && station.type.equals(
                        "1"
                    )
                }
            if (ingredient != null) {
                result.add(station.station_name.toString())
                result.add(ingredient.mixerQuantValue.toString())
            }
        }

        while (result.size < 15) {
            result.add("0")
        }

        return result.joinToString(",")
    }

    private fun makeStringFor360(
        cocktailIngredientModels: List<CuratedIngredientsBaseModel>,
        curatedMixersBaseModels: List<CuratedMixersBaseModel>,
        parentChildMap: HashMap<Int, Int>
    ): String {
        //200,1,20,2,0,3,15,4,0,5,25,6,55,0,0

        val stationModelList =
            AppDatabase.getDatabase(this)!!.stationDao().all
        val result = mutableListOf<String>()
        result.add("200")

        for (station in stationModelList) {
            val ingredient =
                cocktailIngredientModels.find {
                    it.fkIngredientBase == station.ingredient && station.type.equals(
                        "0"
                    )
                }
            if (ingredient != null) {
                result.add(station.station_name.toString())
                result.add(ingredient.baseQuantValue.toString())
            } else {
                for ((originalId, stationId) in parentChildMap) {
                    if (stationId == station.ingredient) {
                        val ingredient1 =
                            cocktailIngredientModels.find {
                                it.fkIngredientBase == originalId && station.type.equals(
                                    "0"
                                )
                            }
                        if (ingredient1 != null) {
                            result.add(station.station_name.toString())
                            result.add(ingredient1.baseQuantValue.toString())
                        }
                    }
                }
            }
        }

        for (station in stationModelList) {
            val ingredient =
                curatedMixersBaseModels.find {
                    it.fkIngredientMixer == station.ingredient && station.type.equals(
                        "1"
                    )
                }
            if (ingredient != null) {
                result.add(station.station_name.toString())
                result.add(ingredient.mixerQuantValue.toString())
            } else {
                for ((originalId, stationId) in parentChildMap) {
                    if (stationId == station.ingredient) {
                        val ingredient1 =
                            curatedMixersBaseModels.find {
                                it.fkIngredientMixer == originalId && station.type.equals(
                                    "1"
                                )
                            }
                        if (ingredient1 != null) {
                            result.add(station.station_name.toString())
                            result.add(ingredient1.mixerQuantValue.toString())
                        }
                    }
                }
            }
        }

        while (result.size < 15) {
            result.add("0")
        }

        return result.joinToString(",")
    }

    private fun startCountdown() {
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }
        countDownTimer = object : CountDownTimer(60000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                if (mBindedService != null && mBindedService!!.btConnect) {
                } else {
                    showToast(resources.getString(R.string.str_device_disconnected))
                    countDownTimer!!.cancel()
                    finish()
                }
            }

            override fun onFinish() {
                // Countdown finished
                // Check your condition here
                if (mBindedService != null && mBindedService!!.btConnect) {
                    startCountdown()
                } else {
                    showToast(resources.getString(R.string.str_device_disconnected))
                    countDownTimer!!.cancel()
                    finish()
                }
            }
        }.start()
    }

    private fun showPlaceGlass() {
        ingredientNameTextView.visibility = View.VISIBLE
        cocktailsNameTv.visibility = View.VISIBLE
        ingredientNameTextView.text = "Place Glass"

        addTv.visibility = View.GONE
        qtyTv.visibility = View.GONE
        infoTv.visibility = View.GONE
        progressLayout.visibility = View.GONE
        UserNewEventService.craftGlassPlacedAnalyticsEvent(context = this)

    }

    private fun showPlaceGlassWithInfo() {
        ingredientNameTextView.visibility = View.VISIBLE
        cocktailsNameTv.visibility = View.VISIBLE
        ingredientNameTextView.text = "Place Glass"

        addTv.visibility = View.GONE
        qtyTv.visibility = View.GONE
        infoTv.visibility = View.VISIBLE
        infoTv.text = "Place the glass again to resume the drink"
        progressLayout.visibility = View.GONE
    }

    private fun showDrinkCancelled() {
        ingredientNameTextView.visibility = View.VISIBLE
        cocktailsNameTv.visibility = View.VISIBLE
        cocktailsNameTv.text = "Drink Cancelled"
        ingredientNameTextView.text = "Remove glass to close the screens"

        addTv.visibility = View.GONE
        qtyTv.visibility = View.GONE
        infoTv.visibility = View.GONE
        progressLayout.visibility = View.GONE
        closeImg.visibility = View.GONE

        startCountdown()

    }

    private fun showfullLayout() {
        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            addTv.visibility = View.GONE
            infoTv.visibility = View.GONE
        } else {
            addTv.visibility = View.VISIBLE
            infoTv.visibility = View.VISIBLE
            infoTv.text = "Pour until the coaster flashes green."
        }
        cocktailsNameTv.visibility = View.VISIBLE
        qtyTv.visibility = View.VISIBLE
        ingredientNameTextView.visibility = View.VISIBLE
        progressLayout.visibility = View.VISIBLE
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            whichDeviceSelect = -1
            connectionLostCustomEvent()
        }
    }

    override fun onProgress(progress: Int, text: String) {
    }

    override fun onDestroy() {
        super.onDestroy()
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }

    }

    fun updateToStationQuantity(message: String) {
        try {
            val parsedData = Constants.parseMessage(message)
            parsedData.forEach { (stationName, quantity) ->

                Log.e("checkMsgForCoaster", "stationName: " + stationName)
                Log.e("checkMsgForCoaster", "quantity: " + quantity)

                val stationModel =
                    AppDatabase.getDatabase(this)?.stationDao()?.getAll(stationName.toString())
                if (stationModel != null) {
                    if (stationModel.quentity >= quantity) {
                        stationModel.quentity = stationModel.quentity - quantity
                        if (stationModel.quentity <= 0) {
                            stationModel.quentity = 0.0
                        }
                    } else {
                        stationModel.quentity = 0.0
                    }

                    AppDatabase.getDatabase(this)?.stationDao()!!.update(
                        stationName.toString(), stationModel.quentity
                    )
                    /*val stationModel1 =
                   AppDatabase.getDatabase(this)!!.stationDao().getAll(stationName.toString())
               if (stationModel1 != null) {
                   updateStations(
                       this,
                       stationModel1,
                       Constants.PutStations
                   )
               }*/
                    (activity as BaseActivity).updateStations(
                        this,
                        stationModel,
                        Constants.PutStations
                    )
                }
            }

        } catch (e: IllegalArgumentException) {
            runOnUiThread {
                Toast.makeText(activity, "" + e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.StatUserEventMake, true)) {
            if (jsonElement is JsonObject) {
                BarsysApplication.makeId = Config.getJsonInt(jsonElement, "id")
                userLegacyEventID = BarsysApplication.makeId.toString()
                UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = BarsysApplication.makeId.toString())
                val statEvent = StatEvent.getStatEventModel(jsonElement)
                statEventIngredients.clear()
                if (statEvent != null && !statEvent.stat_user_event_make_ingredient.isNullOrEmpty()) {
                    statEventIngredients = statEvent.stat_user_event_make_ingredient
                }

            }
        }
    }

    fun airshipCustomMakeEvent() {
        kotlin.runCatching {
            thread(start = true) {
                // Get user data (Replace with actual method to fetch user data)
                val userID = Config.getPrefInt(Constants.userId).toString()
                val userName = Config.getPrefString(Constants.userName)
                mixerItemList =
                    (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
                liquorItemList =
                    (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
                // Filter the drinks list based on type
                val mixers = mixerItemList.map { it.title }
                val liquors = liquorItemList.map { it.title }

                // Create the event object
                val properties = mapOf(
                    "user_id" to userID,
                    "user_name" to (userName ?: ""),
                    // "device_name" to (BluetoothManager.shared.connectedPeripheral?.name ?: ""),
                    "recipe_name" to (recipeModel?.name ?: ""),
                    "base_spirits" to liquors,
                    "mixers" to mixers,
                    "complete_on_date" to Date()
                )
                println("properties==> $properties")
                //custom event track
                val builder = CustomEvent.newBuilder("drink_crafted") //"device_connection_seen"
                val customEvent = builder.build()
                customEvent.properties[mapOf(
                    "user_id" to userID,
                    "user_name" to (userName ?: ""),
                    // "device_name" to (BluetoothManager.shared.connectedPeripheral?.name ?: ""),
                    "recipe_name" to (recipeModel?.name ?: ""),
                    "base_spirits" to liquors,
                    "mixers" to mixers,
                    "complete_on_date" to Date()
                ).toString()]
                customEvent.track()
            }
        }
    }

    //call on cancle
    fun cancelledWithOutCompletionCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("drink_cancelled_by_user")
        builder.addProperty("Device_type", deviceName)
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Recipe_name", recipeModel?.name.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }

    fun connectionLostCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("drink_cancelled_due_to_lost_connection")
        builder.addProperty("Device_type", deviceName)
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Recipe_name", recipeModel?.name.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun addIngredient(
        repository: FrequentlyUsedIngredientsRepository,
        ingredientNames: List<String>
    ) {
        kotlin.runCatching {
            ingredientNames.forEach { name ->
                GlobalScope.launch {
                    val result = repository.getIngredientFromName(name)
                    if (result != null) {
                        if (result.dateAfterTwoMonths >= System.currentTimeMillis() / 1000 && result.count >= 250) {
                            repository.deleteIngredient(result.name)
                            // Call addIngridientToAirship() with the name here
                            addIngridientToAirship(result.name)
                        } else {
                            val updatedData = FrequentlyUsedIngredientsModel(
                                name = result.name,
                                count = result.count + 1,
                                createdAt = result.createdAt,
                                dateAfterTwoMonths = result.dateAfterTwoMonths
                            )
                            repository.saveIngredientArray(listOf(updatedData))
                        }
                    } else {
                        val currentTimestamp = (System.currentTimeMillis() / 1000).toInt()
                        val futureTimestamp = timestampAfterMonths(2)
                        val newIngredient = FrequentlyUsedIngredientsModel(
                            name = name,
                            count = 1,
                            createdAt = currentTimestamp,
                            dateAfterTwoMonths = futureTimestamp
                        )
                        repository.saveIngredientArray(listOf(newIngredient))
                    }
                }
            }
        }
    }

    private fun timestampAfterMonths(months: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, months)
        return (calendar.timeInMillis / 1000).toInt()
    }

    private fun addIngridientToAirship(tag: String) {
        UAirship.shared().channel.editTagGroups().addTag("tag", tag).apply()
    }

}