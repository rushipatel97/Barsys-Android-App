package com.app.barsys.activities

import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.MedyoDataModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.Gson
import com.google.gson.JsonElement
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class MedyoRecipeActivity : BaseActivity(), ResponseInterface, MixListDetailsAdapter.CraftCallBack,
    ProgressListener, ConnectionListener {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var medyoDetailsRv: RecyclerView
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()

    /*private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medyo_recipe)
        setLocalBroadCast()
        init()
        setData()
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("craftChipBroadCastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(craftChipBroadCastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(craftChipBroadCastReceiver, intentFilter)
        }
    }

    private val craftChipBroadCastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // Handle the broadcast received from the service
            if ("craftChipBroadCastReceiver" == intent.action) {
                val resultIntent = Intent()
                resultIntent.putExtra("tab", 2)
                resultIntent.putExtra("recipeId", recipeModel.id)
                resultIntent.putExtra("fromRecipeDetails", true)
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    resultIntent.putExtra("isFromParentChildCheck", true)
                    resultIntent.putExtra("parentChildMapJson", Gson().toJson(parentChildMap))
                }
                resultIntent.putExtra("isCustom", recipeModel.isCustom == 1)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    private fun setData() {
        val position = intent.getIntExtra("position", 0)
        val fkUserId = Config.getPrefInt(Constants.userId)

        when (position) {
            0 -> {
                getCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
            }

            1 -> {
                getPopularCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
            }

            2 -> {
                getWeeklyCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
            }
        }
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)
        activity = this
        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        moreIv = findViewById(R.id.moreIv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        medyoDetailsRv = findViewById(R.id.medyoDetailsRv)
        recipeModel = RecipeModel()

        backImg.setOnClickListener { finish() }

        val title = intent.getStringExtra("title")

        titleTv.text = title

        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getCocktailMedyo", true)) {
            val response = parseJson(jsonElement!!)
            val recipeModels: ArrayList<RecipeModel> = ArrayList()

            if (response == null) {
                noDataFoundTv.visibility = View.VISIBLE
                return
            }

            for (item in response.items) {
                AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(item.itemId.toInt())?.let {
                    recipeModels.add(
                        it
                    )
                }
            }

            if (!recipeModels.isNullOrEmpty()) {
                val readyAdapter =
                    MixListDetailsAdapter(
                        Config.getRecipes(this, recipeModels),
                        activity as MedyoRecipeActivity,
                        this
                    )
                val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                medyoDetailsRv.layoutManager = layoutManager
                medyoDetailsRv.adapter = readyAdapter
                medyoDetailsRv.onFlingListener = null

                AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                    medyoDetailsRv,
                    this,
                    Config.getRecipes(this, recipeModels),
                    medyoDetailsRv.layoutManager as LinearLayoutManager
                )
            }
        }
    }

    private fun parseJson(jsonString: JsonElement): MedyoDataModel? {
        if (jsonString.isJsonObject) {
            return Gson().fromJson(jsonString, MedyoDataModel::class.java)
        } else {
            return null
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            setResult(RESULT_OK, data)
            finish()
        }
    }

    override fun onCraftClick(recipeId: Int) {
        if (!Commons.isSuccessLogin(this)) {
            Commons.showLoginAskingDialog(this)
            return
        } else {
            if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                return
            }
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                val stationModelList =
                    AppDatabase.getDatabase(this)!!.stationDao().all
                var isIngredientsQtyAvailable = false
                var isMixerQtyAvailable = false
                var isCheckParentChild = false
                isItemAvailable = false
                val allIds: MutableList<Int> = java.util.ArrayList()
                mixerallIds.clear()
                mixerallIds = java.util.ArrayList()
                parentChildMap.clear()

                recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!
                recipeModel.curatedIngredientsGarnishModels =
                    (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                        ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!

                recipeModel = Config.getRecipe(this, recipeModel)

                if (stationModelList.isNotEmpty()) {
                    val filteredIngredients = recipeModel.curatedIngredientsBaseModels.filter {
                        it.fkIngredientBase != 0
                    }

                    if (filteredIngredients.isNotEmpty()) {
                        for (liquor in filteredIngredients) {
                            allIds.add(liquor.fkIngredientBase)
                        }
                        /* for (liquor in filteredIngredients) {
                             isItemAvailable = Constants.isStationInIngredientsList(
                                 stationModelList as ArrayList<StationModel>,
                                 liquor
                             )
                             if (!isItemAvailable) {
                                 break
                             }
                         }*/
                    }
                    mixerallIds.clear()

                    if (isItemAvailable && recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                        for (mixer in recipeModel.curatedMixersBaseModels) {
                            mixerallIds.add(mixer.fkIngredientMixer)
                        }

                        for (mixer in recipeModel.curatedMixersBaseModels) {
                            isItemAvailable = Constants.isStationInMixerList(
                                stationModelList as ArrayList<StationModel>,
                                mixer
                            )
                            if (!isItemAvailable) {
                                break
                            }
                        }
                    } else {
                        for (mixer in recipeModel.curatedMixersBaseModels) {
                            mixerallIds.add(mixer.fkIngredientMixer)
                        }
                    }

                    if (!isItemAvailable) {
                        isCheckParentChild = true
                        myProgressDialog = MyProgressDialog.show(this, "", "")
                        setLogic(object : MixDetailsActivity.LogicCallback {
                            override fun onLogicCompleted() {
                                // UI thread par ProgressDialog ko dismiss karna

                                Handler(Looper.getMainLooper()).post {
                                    isCheckParentChild = false
                                    if (allIds.isNotEmpty() && parentChildMap.isNotEmpty()) {
                                        outer@ for ((originalId, stationId) in parentChildMap) {
                                            for (itemIngredients in filteredIngredients) {
                                                if (itemIngredients.fkIngredientBase == originalId) {
                                                    isIngredientsQtyAvailable =
                                                        Constants.isQtyInParentChildList(
                                                            stationModelList as ArrayList<StationModel>,
                                                            stationId,
                                                            itemIngredients.baseQuantValue
                                                        )
                                                    if (!isIngredientsQtyAvailable) {
                                                        break@outer
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (mixerallIds.isNotEmpty() && parentChildMap.isNotEmpty()) {
                                        outer@ for ((originalId, stationId) in parentChildMap) {
                                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                                if (mixer.fkIngredientMixer == originalId) {
                                                    isMixerQtyAvailable =
                                                        Constants.isQtyInParentChildList(
                                                            stationModelList as ArrayList<StationModel>,
                                                            stationId,
                                                            mixer.mixerQuantValue
                                                        )
                                                    if (!isMixerQtyAvailable) {
                                                        break@outer
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Log.d(
                                        "TAG",
                                        "onCraftClick: $isItemAvailable, $isMixerQtyAvailable, $isIngredientsQtyAvailable"
                                    )
                                    if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                        val gson = Gson()
                                        val parentChildMapJson = gson.toJson(parentChildMap)
                                        Log.d("TAG", "onLogicCompleted: hello - 1")
                                        val intent = Intent(
                                            applicationContext,
                                            PouringActivity::class.java
                                        )
                                        intent.putExtra("recipeId", recipeModel.id)
                                        intent.putExtra("isFromParentChildCheck", true)
                                        intent.putExtra(
                                            "parentChildMapJson",
                                            parentChildMapJson
                                        )
                                        startActivityForResult(
                                            intent,
                                            Constants.MoreOptionRequestCode
                                        )
                                    } else {
                                        Log.d("TAG", "onLogicCompleted: hello - 1 - err")
                                        if (!isItemAvailable) {
                                            showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                                        } else {
                                            showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                        }
                                    }

                                    if (myProgressDialog != null && myProgressDialog!!.isShowing) {
                                        myProgressDialog!!.dismiss()
                                    }
                                }
                            }
                        }, allIds, stationModelList)

                    }

                    if (filteredIngredients.isNotEmpty()) {
                        for (liquor in filteredIngredients) {
                            isIngredientsQtyAvailable = Constants.isQtyInIngredientsList(
                                stationModelList as ArrayList<StationModel>,
                                liquor,
                                isIngredientsQtyAvailable
                            )
                            if (!isIngredientsQtyAvailable) {
                                break
                            }
                        }
                    } else {
                        isIngredientsQtyAvailable = true
                    }

                    if (recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                        for (mixer in recipeModel.curatedMixersBaseModels) {
                            isMixerQtyAvailable = Constants.isQtyInMixerList(
                                stationModelList as ArrayList<StationModel>,
                                mixer,
                                isMixerQtyAvailable
                            )
                            if (!isMixerQtyAvailable) {
                                break
                            }
                        }
                    } else {
                        isMixerQtyAvailable = true
                    }
                    UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")

                    if (!isCheckParentChild) {
                        Log.d("TAG", "onLogicCompleted: hello - 2")
                        if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                            val intent = Intent(this, PouringActivity::class.java)
                            intent.putExtra("recipeId", recipeModel.id)
                            startActivityForResult(intent, Constants.MoreOptionRequestCode)
                        } else {
                            Log.d("TAG", "onLogicCompleted: hello - 2 - err")
                            if (!isItemAvailable) {
                                showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                            } else {
                                showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                            }

                        }
                    }
                } else {
                    showToast(resources.getString(R.string.str_please_add_ingredients_into_station))
                }
            } else {
                UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")
                val intent = Intent(this, PouringActivity::class.java)
                //  intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("recipeId", recipeId)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }

        } else {
            //showToast(resources.getString(R.string.str_device_not_connected))
            openDeviceConnectPopup()
        }
    }

    private fun openDeviceConnectPopup() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connection_ask)

        val connectTv = dialog.findViewById<TextView>(R.id.connectTv)
        val buyProductTv = dialog.findViewById<TextView>(R.id.buyProductTv)
        val okTv = dialog.findViewById<TextView>(R.id.okTv)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)

        connectTv.setOnClickListener {
            dialog.dismiss()
            openDialog()
        }

        okTv.setOnClickListener {
            dialog.dismiss()
        }

        buyProductTv.setOnClickListener {
            dialog.dismiss()
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }

            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/collections")
            intent.putExtra("terms", "Products")
            startActivity(intent)
        }
        val radius = 20f

        val decorView = window.decorView
        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        dialog.show()
    }

    private fun openDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_choose_device)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val barsysCoasterLayout = dialog.findViewById<LinearLayout>(R.id.barsys_coaster_layout)
        val barsys360Layout = dialog.findViewById<LinearLayout>(R.id.barsys360Layout)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()
            /*val isCoasterOnBoardOpen1 = Config.getPrefBoolean(Constants.isCoasterOnBoardOpen)
            if (!isCoasterOnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
                callBackFromFlutterCode()

                BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
                Config.setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
                Constants.openFlutterCode("device_onboarding_only_coaster", this)
                return@setOnClickListener
            }*/

            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()
            /*val is360OnBoardOpen1 = Config.getPrefBoolean(Constants.is360OnBoardOpen)
            if (!is360OnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
                callBackFromFlutterCode()

                BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360
                Config.setPrefBoolean(Constants.is360OnBoardOpen, true)
                Constants.openFlutterCode("device_onboarding_only_360", this)
                return@setOnClickListener
            }*/

            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false

            //openDialog2(HashMap())
        }

        dialog.show()
    }

    fun openDialog2(hashMap2: HashMap<String, BLEdevice>) {
        if (searchableDeviceDialog == null || !searchableDeviceDialog!!.isShowing) {
            //searchableDeviceDialog!!.dismiss()
            searchableDeviceDialog = Dialog(this, R.style.CustomDialogStyle)
            searchableDeviceDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            searchableDeviceDialog!!.setCancelable(false)
            searchableDeviceDialog!!.setContentView(R.layout.dialog_device_listing)
            searchableDeviceDialog!!.show()
        }
        val closeImageView = searchableDeviceDialog!!.findViewById<ImageView>(R.id.closeImageView)
        val backImageView = searchableDeviceDialog!!.findViewById<ImageView>(R.id.backImageView)
        val deviceDemoImg = searchableDeviceDialog!!.findViewById<ImageView>(R.id.deviceDemoImg)
        val recyclerView = searchableDeviceDialog!!.findViewById<RecyclerView>(R.id.recyclerView)
        val lookingDeviceTv = searchableDeviceDialog!!.findViewById<TextView>(R.id.lookingDeviceTv)
        val deviceTypeName = searchableDeviceDialog!!.findViewById<TextView>(R.id.deviceTypeName)
        val blurView = searchableDeviceDialog!!.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceTypeName.text = "Barsys 360"
            deviceDemoImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
        }

        if (hashMap2.isEmpty()) {
            lookingDeviceTv.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            backImageView.visibility = View.VISIBLE
        } else {
            lookingDeviceTv.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            backImageView.visibility = View.VISIBLE

            val list: java.util.ArrayList<BLEdevice> = java.util.ArrayList<BLEdevice>()
            for (key in hashMap2.keys) {
                list.add(hashMap2[key]!!)
            }
            val adapter =
                AvailableMachineAdapter(list, BluetoothService.mBindedService, activity, null)
            adapter.dialog = searchableDeviceDialog
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter

            if (countDownTimer == null) {
                startCountdown()
            }

        }

        searchableDeviceDialog!!.setOnDismissListener {
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                countDownTimer = null
                BarsysApplication.isSearchDialogCancel = true
            }
        }
        backImageView.setOnClickListener {
            BarsysApplication.isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                countDownTimer = null
            }
            searchableDeviceDialog!!.dismiss()
            openDialog()
        }

        closeImageView.setOnClickListener {
            BarsysApplication.isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
            }
            searchableDeviceDialog!!.dismiss()
        }
    }

    private fun startCountdown() {
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }
        countDownTimer = object : CountDownTimer(60000, 5000) {

            override fun onTick(millisUntilFinished: Long) {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                } else {
                    if (BluetoothService.mBindedService != null) {
                        if (!BarsysApplication.isSearchWorking) {
                            Log.e("bluetoothCheck", "onTick: ")
                            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                            BluetoothService.mBindedService!!.scanLeDeviceNew(
                                true,
                                bluetoothAdapter,
                                activity,
                                100
                            )
                        }
                    }
                }
            }

            override fun onFinish() {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                    countDownTimer = null
                } else {
                    startCountdown()
                }
            }
        }.start()
    }

    /*private fun callBackFromFlutterCode() {
        flutterEngine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint.createDefault()
        )
        FlutterEngineCache.getInstance().put("my_engine_id", flutterEngine)

        channel =
            MethodChannel(
                flutterEngine.dartExecutor.binaryMessenger,
                "com.barsysapp/deviceSetup"
            )
        channel.setMethodCallHandler { call, result ->
            when (call.method) {
                "skipPressed", "finishPressed" -> {
                    completion()
                }

                else -> result.notImplemented()
            }
        }
    }

    private fun completion() {
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER || BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
        }

    }*/

    private fun setLogic(
        callback: MixDetailsActivity.LogicCallback,
        allIds: MutableList<Int>,
        stationModelList: List<StationModel>
    ) {
        Handler(Looper.getMainLooper()).postDelayed({
            val parentChain: List<IngredientsTable> =
                Constants.getParentChain(this, allIds)
            /* val childChain: List<IngredientsTable> =
                 Constants.getChildChain(this, allIds)*/
            if (parentChain.isNotEmpty()) {
                for (id in allIds) {
                    val ingredient =
                        AppDatabase.getDatabase(this)?.ingredientsDao()?.getIngredientById(id)
                    //outer@ while (true) {
                    if (ingredient != null) {
                        if (ingredient.parent_ingredient_id != 0) {
                            outer@ for (stationItem in stationModelList) {
                                if (id == stationItem.ingredient || ingredient.parent_ingredient_id == stationItem.ingredient) {
                                    parentChildMap[id] = stationItem.ingredient
                                    break@outer
                                }
                            }
                            /*ingredient =
                                AppDatabase.getDatabase(this)?.ingredientsDao()
                                    ?.getIngredientById(ingredient.parent_ingredient_id)*/
                        }
                    }
                    //   }
                }
            }
            /*if (childChain.isNotEmpty()) {
                for (id in allIds) {
                    val children =
                        AppDatabase.getDatabase(this)?.ingredientsDao()
                            ?.getIngredientsByParentId(id)
                    if (children != null) {
                        outer@ for (child in children) {
                            if (!child.name.contains("flavored", true) && !child.name.contains(
                                    "infused",
                                    true
                                )
                            ) {
                                for (stationItem in stationModelList) {
                                    if (id == stationItem.ingredient || child.id == stationItem.ingredient) {
                                        parentChildMap[id] = stationItem.ingredient
                                        break@outer
                                    }
                                }
                            }
                        }
                    }
                }
            }*/


            /*  parentChain?.let { allIds.addAll(it.map { item -> item.id }) }
              childChain?.let { allIds.addAll(it.map { item -> item.id }) }

              isItemAvailable = isStationInParentIngredientsList(
                  allIds,
                  stationModelList as ArrayList<StationModel>
              )*/
            var isMatchOriginalId = false
            var isMatchStationId = false
            outer@ for (id in allIds) {
                isMatchOriginalId = false
                for ((originalId, stationId) in parentChildMap) {
                    if (id == originalId) {
                        isMatchOriginalId = true
                        for (station in stationModelList) {
                            isMatchStationId = false
                            if (station.ingredient == stationId) {
                                isMatchStationId = true
                                isItemAvailable = true
                                break
                            }
                        }
                        if (!isMatchStationId) {
                            isItemAvailable = false
                            break@outer
                        }
                    }
                }

                if (!isMatchOriginalId) {
                    isItemAvailable = false
                    break@outer
                }
            }

            if (allIds.isEmpty() && !isItemAvailable) {
                isItemAvailable = true
            }

            if (isItemAvailable && recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                //mixerallIds.clear()
                //mixerallIds.addAll(getParentChildMixListData(mixerallIds, stationModelList))
                mixerallIds = getParentChildMixListData(mixerallIds, stationModelList)
                if (mixerallIds.isNotEmpty()) {
                    Log.d("TAG", "setLogic: mixer_all_ids_not_empty")
                    val mixerallIdsTemp: MutableList<Int> = java.util.ArrayList()
                    for (id in mixerallIds) {
                        if (parentChildMap.containsKey(id)) {
                            // If the id is found in parentChildMap, add the corresponding StationId to mixerallIdsTemp
                            mixerallIdsTemp.add(parentChildMap[id]!!)
                        } else {
                            // If the id is not found in parentChildMap, add the OriginalId itself to mixerallIdsTemp
                            mixerallIdsTemp.add(id)
                        }
                    }
                    if (mixerallIdsTemp.isEmpty()) {
                        mixerallIdsTemp.addAll(mixerallIds)
                    }
                    isItemAvailable = Constants.isStationInParentIngredientsList2(
                        mixerallIdsTemp,
                        stationModelList as ArrayList<StationModel>
                    )
                }

            }
            callback.onLogicCompleted()
        }, 10)

    }

    private fun getParentChildMixListData(
        mixerallIds: MutableList<Int>,
        stationModelList: List<StationModel>
    ): MutableList<Int> {
        val parentChainMixer: List<MixersTable> =
            Constants.getParentMixerChain(this, mixerallIds)
        /* val childChainMixer: List<MixersTable> =
             Constants.getChildChainMixer(this, mixerallIds)*/
        var mixerallIdsToAdd: MutableList<Int> = java.util.ArrayList()

        if (parentChainMixer.isNotEmpty()) {
            /* for (id in mixerallIds) {
                 var ingredient =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(id)
                 outer@ while (true) {
                     if (ingredient != null) {
                         if (ingredient.parent_ingredient_id != 0 && !ingredient.name.contains(
                                 "flavored",
                                 true
                             ) && !ingredient.name.contains(
                                 "infused", true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if (id == stationItem.ingredient || ingredient.parent_ingredient_id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient

                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIds.add(stationItem.ingredient)
                                     }
                                     break@outer
                                     Log.e("justCheck", "getParentChildMixListData: ")
                                 }
                             }
                             ingredient =
                                 AppDatabase.getDatabase(this)?.mixersDao()
                                     ?.getIngredientsById(ingredient.parent_ingredient_id)
                         } else {
                             break@outer
                         }
                     }
                 }
             }*/
            val iterator = mixerallIds.iterator()
            while (iterator.hasNext()) {
                val id = iterator.next()
                var ingredient = AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(id)

                //   outer@ while (true) {
                if (ingredient != null) {
                    if (ingredient.parent_ingredient_id != 0) {
                        outer@ for (stationItem in stationModelList) {
                            if ((id == stationItem.ingredient && stationItem.type.equals("1")) || (ingredient.parent_ingredient_id == stationItem.ingredient && stationItem.type.equals(
                                    "1"
                                ))
                            ) {
                                parentChildMap[id] = stationItem.ingredient

                                if (!mixerallIds.contains(stationItem.ingredient)) {
                                    // Instead of modifying the list directly, collect the items to add
                                    mixerallIdsToAdd.add(stationItem.ingredient)
                                }
                                break@outer
                            }
                        }
                        /*ingredient = AppDatabase.getDatabase(this)?.mixersDao()
                            ?.getIngredientsById(ingredient.parent_ingredient_id)*/
                    }
                }
                //}
            }

            mixerallIds.addAll(mixerallIdsToAdd)

        }

        /* if (childChainMixer.isNotEmpty()) {
             for (id in mixerallIds) {
                 val children =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsByParentId(id)
                 if (children != null) {
                     outer@ for (child in children) {
                         if (!child.name.contains("flavored", true) && !child.name.contains(
                                 "infused",
                                 true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if (id == stationItem.ingredient || child.id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient
                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIds.add(stationItem.ingredient)
                                     }
                                     break@outer
                                 }
                             }
                         } else {
                             break@outer
                         }
                     }
                 }
             }
         }*/
        /* if (childChainMixer.isNotEmpty()) {
             val iterator = mixerallIds.iterator()
             val mixerallIdsToAdd2 = mutableListOf<Int>() // Collect items to add later

             while (iterator.hasNext()) {
                 val id = iterator.next()
                 val children =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsByParentId(id)
                 if (children != null) {
                     outer@ for (child in children) {
                         if (!child.name.contains("flavored", true) && !child.name.contains(
                                 "infused",
                                 true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if ((id == stationItem.ingredient && stationItem.type.equals("1")) || child.id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient
                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIdsToAdd2.add(stationItem.ingredient) // Collect the item to add later
                                     }
                                     break@outer
                                 }
                             }
                         } else {
                             break@outer
                         }
                     }
                 }
             }

             mixerallIds.addAll(mixerallIdsToAdd2)
         }*/

        return mixerallIds
    }

    override fun onConnectionChanged(state: Boolean) {}

    override fun onProgress(progress: Int, text: String) {}
}