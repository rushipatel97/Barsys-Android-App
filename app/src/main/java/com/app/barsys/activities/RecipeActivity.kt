package com.app.barsys.activities

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.MyMixListForDialogAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.RecipeDetailsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsysInstacartModelForRecipe
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.PostShareModel
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Act
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.checkPerishableIngredientsInStationsDialog
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BarsysInstacartCall
import com.app.barsys.utils.Constants.MULTIPLE_MIX_LIST_ID
import com.app.barsys.utils.Constants.PostShareApiCall
import com.app.barsys.utils.Constants.ZipCodeCall
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.Constants.isStationInParentIngredientsList2
import com.app.barsys.utils.Constants.phoneNumber
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EventMappingHelper
import com.app.barsys.utils.FreeMixerDialog
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.urbanairship.analytics.CustomEvent
import com.urbanairship.json.JsonValue
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlin.concurrent.thread

class RecipeActivity : BaseActivity(), ProgressListener, ConnectionListener, ResponseInterface {
    private lateinit var backImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var addMixListImg: ImageView
    private lateinit var moreImg: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var craftTv: TextView
    private lateinit var aboutTv: TextView
    private lateinit var recipeTv: TextView
    private lateinit var titleTv: TextView
    private lateinit var party_mode_craftTv: TextView
    private lateinit var recipeViewPager: ViewPager
    private lateinit var party_mode_bottomOptionLayout: RelativeLayout
    private lateinit var bottomOptionLayout: RelativeLayout
    private lateinit var recipeModel: RecipeModel
    private var isCustom = false
    var recipeId = 0
    private var myProgressDialog: MyProgressDialog? = null
    private var cranberryIntegers = java.util.ArrayList<Int>()
    private var grapeFruitIntegers = java.util.ArrayList<Int>()
    private var lemonadeIntegers = java.util.ArrayList<Int>()
    private var limeIntegers = java.util.ArrayList<Int>()
    private var orangeIntegers = java.util.ArrayList<Int>()
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null

    /*private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/
    private var zipCodeText: String? = null
    private lateinit var zipDialog: Dialog
    private lateinit var btnBuyWithInstacart: TextView
    private var servings: Float = 10F
    private var isFromMixologist: Boolean = false
    private var fromPartyModeMixlists: Boolean = false

    companion object {
        var isFromRecipeActivity = false
    }

    interface LogicCallback {
        fun onLogicCompleted()
    }

    fun saveDeviceNameCoaster(machineName: String) {
        Config.setPrefString(Constants.deviceNameCoaster, machineName)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe)

        activity = this
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)
        if (intent.hasExtra("isScreen")) {
            isCraftScreenRedirection = intent.getStringExtra("isScreen")!!
            if (isCraftScreenRedirection == "CraftFragment") {
                MULTIPLE_MIX_LIST_ID = 0
            }
            Log.d("IntentCheck==>", "isScreen key made che: $isCraftScreenRedirection")
        }
        fromPartyModeMixlists =
            intent.getBooleanExtra(Constants.isFromPartyModeMixlistDetails, false)
        recipeId = intent.getIntExtra("recipeId", 0)
        isCustom = intent.getBooleanExtra("isCustom", false)
        isFromMixologist = intent.getBooleanExtra(Constants.isFromMixologist, false)

        if (isCustom) {
            if (isFromMixologist) {
                recipeModel = Config.getMixologistRecipe(this, recipeId)
            } else {
                setCustomRecipeData()
            }
            setLocalBroadCast()
            init()
            if (getPrefString(Constants.authToken)?.isNotEmpty() == true) {
                statsEventApiCall(0, recipeModel.id, 2)
            }
            return
        } else {
            if (!isFromMixologist) {
                recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!
                recipeModel.curatedIngredientsGarnishModels =
                    (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                        ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                if (getPrefString(Constants.authToken)?.isNotEmpty() == true) {
                    statsEventApiCall(recipeModel.id, 0, 2)
                }
            }
        }

        recipeModel = Config.getRecipe(this, recipeModel)

        setLocalBroadCast()
        init()
        storeIngredients()
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("customRecipeBroadcastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(customRecipeBroadcastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(customRecipeBroadcastReceiver, intentFilter)
        }
    }

    val customRecipeBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {

            // Handle the broadcast received from the service
            if ("customRecipeBroadcastReceiver" == intent.action) {
                val resultIntent = Intent()
                resultIntent.putExtra("tab", 2)
                resultIntent.putExtra("recipeId", recipeModel.id)
                resultIntent.putExtra("fromRecipeDetails", true)
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    resultIntent.putExtra("isFromParentChildCheck", true)
                    resultIntent.putExtra("parentChildMapJson", Gson().toJson(parentChildMap))
                }
                resultIntent.putExtra("isCustom", isCustom)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    private fun setCustomRecipeData() {
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!

        recipeModel = RecipeModel()
        recipeModel.name = userRecipeModel.name
        recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
        recipeModel.isCustom = 1
        recipeModel.id = userRecipeModel.id
        recipeModel.image = userRecipeModel.image
        recipeModel.description = userRecipeModel.description
        recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
        recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
        recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
        recipeModel.authorName = userRecipeModel.authorName
        recipeModel.likedByYou = userRecipeModel.likedByYou

        val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

        val userCuratedMixersBaseModels =
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedMixersBaseModels!!) {
            val curatedMixer = CuratedMixersBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.mixerQuantValue = mixer.mixerQuantValue
            curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
            curatedMixer.name = mixer.name
            curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer
            mixers.add(curatedMixer)
        }
        recipeModel.curatedMixersBaseModels = mixers

        val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

        val userCuratedIngredientsBaseModel =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedIngredientsBaseModel!!) {
            val curatedMixer = CuratedIngredientsBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
            curatedMixer.name = mixer.name
            curatedMixer.fkIngredientBase = mixer.fkIngredientBase
            bases.add(curatedMixer)
        }
        recipeModel.curatedIngredientsBaseModels = bases

        val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

        val userCuratedIngredientsGarnishModels =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                ?.getAllById(recipeId)

        for (mixer in userCuratedIngredientsGarnishModels!!) {
            if (mixer.requiredExtra == 1) {
                val curatedMixer = CuratedIngredientsGarnishModel()
                curatedMixer.name = AppDatabase.getDatabase(this)?.garnishDao()
                    ?.getNameById(mixer.fkIngredientGarnish)
                curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                if (mixer.garnishQuantMetric!!.isNotEmpty()) {
                    curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toDouble().toInt()
                } else {
                    curatedMixer.garnishQuantMetric = 0
                }
                curatedMixer.requiredExtra = mixer.requiredExtra
                garnishes.add(curatedMixer)
            }

        }
        recipeModel.curatedIngredientsGarnishModels = garnishes
    }

    private fun showZipDialog(from: Int) {
        zipDialog = Dialog(this, R.style.MyCustomTheme)
        val zipDialogView = layoutInflater.inflate(R.layout.dialog_zipcode, null, false)
        zipDialog.setContentView(zipDialogView.rootView)
        val etZip = zipDialogView.findViewById<EditTextBackEvent>(R.id.etZipCode)
        val btnContinueWithInstacart =
            zipDialogView.findViewById<TextView>(R.id.btnContinueWithInstacart)
        val tvZipHeading = zipDialogView.findViewById<TextView>(R.id.tvZipHeading)
        val tvZipInfo = zipDialogView.findViewById<TextView>(R.id.tvZipInfo)
        val llZipCode = zipDialogView.findViewById<LinearLayout>(R.id.llZipCode)
        tvZipHeading.text = this.getString(R.string.verify_your_location_for_checkout)
        when (from) {
            0 -> {
                llZipCode.visibility = View.VISIBLE
                tvZipInfo.text = this.getString(R.string.zip_code_info)
                btnContinueWithInstacart.setOnClickListener {
                    zipCodeText = etZip.text.toString().trim()
                    if (zipCodeText!!.isEmpty()) {
                        Commons.showMessage(this, getString(R.string.error_zip_code))
                    } else if (!Commons.checkZipCode(zipCodeText)) {
                        Commons.showMessage(this, getString(R.string.error_valid_zip_code))
                    } else {
                        zipCodeCheckCall(this, zipCodeText!!, ZipCodeCall)
                    }
                }
            }

            1 -> {
                llZipCode.visibility = View.GONE
                tvZipInfo.text = this.getString(R.string.regulatory_restrictions_on_states)
                btnContinueWithInstacart.setOnClickListener {
                    barsysInstacartRequest(
                        this,
                        null,
                        BarsysInstacartModelForRecipe(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            recipeId,
                            isCustom
                        ),
                        BarsysInstacartCall
                    )
                }
            }
        }


        zipDialog.show()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        val imageViewPager = findViewById<ImageView>(R.id.imageViewPager)
        titleTv = findViewById<TextView>(R.id.titleTv)
        val drinkByTextView = findViewById<TextView>(R.id.drinkByTextView)
        val shareImageView = findViewById<ImageView>(R.id.shareImageView)

        backImg = findViewById(R.id.backImg)
        likeImg = findViewById(R.id.likeImg)
        aboutTv = findViewById(R.id.aboutTv)
        recipeTv = findViewById(R.id.recipeTv)
        craftTv = findViewById(R.id.craftTv)
        moreImg = findViewById(R.id.moreImg)
        bluetoothImg = findViewById(R.id.bluetoothImg)
        addMixListImg = findViewById(R.id.addMixListImg)
        recipeViewPager = findViewById(R.id.recipeViewPager)
        val customizeImageView = findViewById<ImageView>(R.id.customizeImageView)
        btnBuyWithInstacart = findViewById(R.id.btnBuyWithInstacart)
        bottomOptionLayout = findViewById(R.id.bottomOptionLayout)
        party_mode_bottomOptionLayout = findViewById(R.id.party_mode_bottomOptionLayout)
        party_mode_craftTv = findViewById(R.id.party_mode_craftTv)

        if (fromPartyModeMixlists) {
            party_mode_bottomOptionLayout.visibility = View.VISIBLE
            likeImg.visibility = View.GONE
            addMixListImg.visibility = View.GONE
            shareImageView.visibility = View.GONE
            party_mode_craftTv.setOnClickListener {
                if (!Commons.isSuccessLogin(this)) {
                    Commons.showLoginAskingDialog(this)
                    return@setOnClickListener
                } else {
                    if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                        return@setOnClickListener
                    }
                }

                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (checkPerishableIngredientsInStationsDialog(this@RecipeActivity)) {
                        return@setOnClickListener
                    }
                }
                createRecipe()
            }
        }

        if (isFromMixologist) {
            addMixListImg.visibility = View.GONE
        }

        if (!Commons.isSuccessLogin(this) || !LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
            likeImg.visibility = View.VISIBLE
        } else {
            val userPN = getPrefString(phoneNumber)
            val userCC = userPN!!.substring(0, userPN.length - 10)
            if (userCC != "+1") {
                btnBuyWithInstacart.visibility = View.GONE
            }
        }

        btnBuyWithInstacart.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }
            showZipDialog(0)
        }

        backImg.setOnClickListener {
            finish()
        }

        if (isCustom) {
            shareImageView.visibility = View.GONE
        }

        customizeImageView.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }

            if (mBindedService != null && mBindedService!!.btConnect && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                checkParentChildLogic()
            } else {
                val intent = Intent()
                intent.putExtra("tab", 2)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("fromRecipeDetails", true)
                intent.putExtra("isCustom", isCustom)
                setResult(RESULT_OK, intent)
                finish()
            }

        }

        shareImageView.setOnClickListener {
            /*  if (isCustom) {
                  if (recipeModel.isCustom == 1) {
                      createDyanmicLink(
                          recipeModel.id, 2, 0, recipeModel.name,
                          recipeModel.description, recipeModel.image, this
                      )
                  } else {
                      createDyanmicLink(
                          recipeModel.id, 1, 0, recipeModel.name,
                          recipeModel.description, recipeModel.image, this
                      )
                  }
              } else {
                  createDyanmicLink(
                      recipeModel.id, 0, 0, recipeModel.name,
                      recipeModel.description, recipeModel.image, this
                  )
              }*/
            if (!isCustom) {
                createDyanmicLinkForAll(
                    recipeModel.id,
                    "recipe",
                    recipeModel.name,
                    recipeModel.description,
                    recipeModel.image,
                    this, recipeModel.slug
                )
            }
            if (getPrefString(Constants.authToken)?.isNotEmpty() == true) {
                val fkUserId: Int = getPrefInt(userId)
                val postShareModel = PostShareModel(fkUserId, recipeModel.id, "2")
                postShare(this, postShareModel, PostShareApiCall)
            }
        }

        likeImg.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            val likeUnlikeModel: LikeUnlikeModel
            if (recipeModel.likedByYou == 1) {
                recipeModel.likedByYou = 0
                likeUnlikeModel = if (isCustom) {
                    LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                } else {
                    LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
                }
            } else {
                recipeModel.likedByYou = 1
                likeUnlikeModel = if (isCustom) {
                    LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                } else {
                    LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
                }
            }

            likeUnlike(this, likeUnlikeModel, Constants.PostUserFavoritesApiCall)
            Config.setLikeDislike(recipeModel.likedByYou, likeImg)

            val returnIntent = Intent()
            returnIntent.putExtra("isLike", recipeModel.likedByYou)
            returnIntent.putExtra("id", recipeModel.id)
            setResult(Activity.RESULT_OK, returnIntent)
        }

        Config.setLikeDislike(recipeModel.likedByYou, likeImg)

        craftTv.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {

                if (checkPerishableIngredientsInStationsDialog(this@RecipeActivity)) {
                    return@setOnClickListener
                }
            }

           // eventTrackingCraft()
            createRecipe()
        }

        val buttons = listOf<TextView>(aboutTv, recipeTv)
        setViewPager(recipeViewPager, buttons)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                recipeViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)
        Glide.with(this).load(recipeModel.image)
            .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(imageViewPager)
        titleTv.text = recipeModel.name
        val tags: String = Config.getTagList(recipeModel.tagName, -1)
        if (!tags.equals("", ignoreCase = true)) {
            drinkByTextView.text = tags
        } else {
            drinkByTextView.visibility = View.GONE
        }
        moreImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }

            val customDialog = MoreOptionCustomDialog(this, moreImg)
            customDialog.show()
        }
        addMixListImg.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }
            val count = AppDatabase.getDatabase(this)!!.userPlaylistDao().count
            if (count > 0) {
                openMyMixListDialog()
                /* val intent = Intent(this, AllMixListActivity::class.java)
                 intent.putExtra("position", 1)
                 startActivityForResult(intent, Constants.MoreOptionRequestCode)*/
            } else {
                val intent = Intent(this, CreateEditMixListActivity::class.java)
                intent.putExtra("isFromEdit", false)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("isFromRecipe", true)
                intent.putExtra("isCustom", isCustom)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }
        }
        bluetoothImg.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            clickOnBluetooth()

        }
    }

    private fun createRecipe() {
        if (mBindedService != null && mBindedService!!.btConnect) {
            isFromRecipeActivity = true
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
                        setLogic(object : LogicCallback {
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
                                    if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                        val gson = Gson()
                                        val parentChildMapJson = gson.toJson(parentChildMap)
                                        val intent = Intent(
                                            applicationContext,
                                            PouringActivity::class.java
                                        )
                                        intent.putExtra("recipeId", recipeModel.id)
                                        intent.putExtra("isFromParentChildCheck", true)
                                        intent.putExtra("from_mixologist", isFromMixologist)
                                        intent.putExtra(
                                            "parentChildMapJson",
                                            parentChildMapJson
                                        )
                                        startActivityForResult(
                                            intent,
                                            Constants.MoreOptionRequestCode
                                        )
                                    } else {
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

                    if (!isCheckParentChild) {
                        if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                            val intent = Intent(this, PouringActivity::class.java)
                            intent.putExtra("recipeId", recipeModel.id)
                            intent.putExtra("from_mixologist", isFromMixologist)
                            startActivityForResult(intent, Constants.MoreOptionRequestCode)
                        } else {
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
                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("from_mixologist", isFromMixologist)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }
        } else {
            //showToast(resources.getString(R.string.str_device_not_connected))
            openDeviceConnectPopup()
        }
    }

    private fun openMyMixListDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_my_mixlist)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val searchIcon = dialog.findViewById<ImageView>(R.id.searchIcon)
        val searchEditText = dialog.findViewById<EditText>(R.id.searchEditText)
        val myMixListRv = dialog.findViewById<RecyclerView>(R.id.myMixListRv)
        val createMixListTv = dialog.findViewById<TextView>(R.id.createMixListTv)
        val noDataFoundTv = dialog.findViewById<TextView>(R.id.noDataFoundTv)

        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        setMyMixListData(myMixListRv, dialog)

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().trim().length >= 3) {
                    airshipRecipeSearch(searchEditText.text.toString())
                }
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                    setSearchMixListData(myMixListRv, noDataFoundTv, p0.toString().trim(), dialog)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                    noDataFoundTv.visibility = View.GONE
                    myMixListRv.visibility = View.VISIBLE

                    setMyMixListData(myMixListRv, dialog)
                }


            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        createMixListTv.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, CreateEditMixListActivity::class.java)
            intent.putExtra("isFromEdit", false)
            intent.putExtra("recipeId", recipeModel.id)
            intent.putExtra("isFromRecipe", true)
            intent.putExtra("isCustom", isCustom)
            startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }

        dialog.show()
    }

    private fun setSearchMixListData(
        myMixListRv: RecyclerView,
        noDataFoundTv: TextView,
        search: String,
        dialog: Dialog
    ) {
        val userPlayListsTables = AppDatabase.getDatabase(this)?.userPlaylistDao()
            ?.getSearchMixList(search) as ArrayList<UserPlayListsTable>

        if (userPlayListsTables.isNullOrEmpty()) {
            noDataFoundTv.visibility = View.VISIBLE
            myMixListRv.visibility = View.GONE
        } else {
            noDataFoundTv.visibility = View.GONE
            myMixListRv.visibility = View.VISIBLE

            val readyAdapter = MyMixListForDialogAdapter(
                userPlayListsTables,
                this,
                recipeModel.id,
                isCustom
            ) { selectedItem ->
                dialog.dismiss()
            }
            val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            myMixListRv.layoutManager = layoutManager
            myMixListRv.adapter = readyAdapter
            myMixListRv.onFlingListener = null

            AnalyticsEvent().setCustomPostCountFromVerticalRecyclerView(
                myMixListRv, this, null, userPlayListsTables,
                myMixListRv.layoutManager as LinearLayoutManager
            )
        }
    }

    private fun airshipRecipeSearch(recipeName: String) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("searched_recipe_by_user") //"device_connection_seen"
            builder.addProperty("recipeName", recipeName)
            val customEvent = builder.build()
            customEvent.track()
        }
    }

    private fun setMyMixListData(myMixListRv: RecyclerView, dialog: Dialog) {
        val userPlayListsTables = AppDatabase.getDatabase(this)?.userPlaylistDao()
            ?.getAllRecipe(getPrefInt(userId)) as ArrayList<UserPlayListsTable>
        if (userPlayListsTables.size > 0) {
            val readyAdapter = MyMixListForDialogAdapter(
                userPlayListsTables,
                this,
                recipeModel.id,
                isCustom
            ) { selectedItem ->
                dialog.dismiss()
            }

            val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            myMixListRv.layoutManager = layoutManager
            myMixListRv.adapter = readyAdapter
            myMixListRv.onFlingListener = null

            AnalyticsEvent().setCustomPostCountFromVerticalRecyclerView(
                myMixListRv, this, null, userPlayListsTables,
                myMixListRv.layoutManager as LinearLayoutManager
            )
        }
    }

    private fun clickOnBluetooth() {
        if (mBindedService != null && mBindedService!!.btConnect) {
            openDeviceConnectedDialog()
        } else {
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (!bluetoothAdapter.isEnabled) {
                openBluetoothOnPermissionDialog()
            } else {
                openDialog()
            }
        }
    }

    private fun openBluetoothOnPermissionDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_bluetooth_permission)

        val enableTv = dialog.findViewById<TextView>(R.id.enableTv)

        enableTv.setOnClickListener {
            dialog.dismiss()
            activity = this
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        activity!!, Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                    )
                    return@setOnClickListener
                }
            }
            startActivityForResult(enableBtIntent, 1)
        }

        dialog.show()
    }

    private val BLUETOOTH_PERMISSIONS_S1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf()
    }

    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect && BarsysApplication.whichDeviceSelect != -1) {
            Log.d("TAG", "setBluetoothIcon: connected")
            bluetoothImg.setImageDrawable(resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            Log.d("TAG", "setBluetoothIcon:  dis-connected")
            bluetoothImg.setImageDrawable(resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    private fun openDeviceConnectedDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connected)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val deviceImg = dialog.findViewById<ImageView>(R.id.deviceImg)
        val deviceTitle = dialog.findViewById<TextView>(R.id.deviceTitle)
        val deviceName = dialog.findViewById<TextView>(R.id.deviceName)
        val disconnectTv = dialog.findViewById<TextView>(R.id.disconnectTv)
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
        disconnectTv.setOnClickListener {
            dialog.dismiss()
            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.disconnectble(this)
                setBluetoothIcon()
                UserNewEventService.deviceDisconnectedAnalyticsEvent(
                    context = this,
                    legacyId = "Nil"
                )
                /*if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360 ||
                    BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER
                ) {
                    BarsysApplication.whichDeviceSelect = -1
                }*/
            }
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
            deviceTitle.text = "Barsys360"
        }

        deviceName.text = Interchange.name

        dialog.show()
    }

    fun dismissSearchDialog() {
        if (searchableDeviceDialog != null && searchableDeviceDialog!!.isShowing) {
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                BarsysApplication.isSearchDialogCancel = true
            }
            searchableDeviceDialog!!.dismiss()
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
            val adapter = AvailableMachineAdapter(list, mBindedService, activity, null)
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
                if (mBindedService != null && mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                } else {
                    if (mBindedService != null) {
                        if (!BarsysApplication.isSearchWorking) {
                            Log.e("bluetoothCheck", "onTick: ")
                            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                            mBindedService!!.scanLeDeviceNew(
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
                if (mBindedService != null && mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                    countDownTimer = null
                } else {
                    startCountdown()
                }
            }
        }.start()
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
            /*var isCoasterOnBoardOpen1 = Config.getPrefBoolean(Constants.isCoasterOnBoardOpen)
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
            /*var is360OnBoardOpen1 = Config.getPrefBoolean(Constants.is360OnBoardOpen)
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

    override fun onResume() {
        super.onResume()
        setBluetoothIcon()
        if (BarsysApplication.whichDeviceSelect == -1 && fromPartyModeMixlists) {
            Config.bluetoothOff(this, HomeActivity::class.java)
        } else if (fromPartyModeMixlists) {
            ConnectionReceiver.bindListener(this)
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            btnBuyWithInstacart.visibility = View.GONE
            craftTv.visibility = View.GONE
        } else {
            craftTv.visibility = View.VISIBLE
            val userPN = getPrefString(phoneNumber)
            if (!userPN.isNullOrEmpty()) {
                val userCC = userPN.substring(0, userPN.length - 10)
                if (userCC == "+1") {
                    btnBuyWithInstacart.visibility = View.VISIBLE
                }
            } else {
                btnBuyWithInstacart.visibility = View.GONE
            }
        }
    }

    fun saveDeviceName360(machineName: String) {
        Config.setPrefString(Constants.deviceName360, machineName)
        // Config.setPrefString(Constants.deviceName360, "Barsys_360abcde")
    }

    private fun checkParentChildLogic() {
        val stationModelList =
            AppDatabase.getDatabase(this)!!.stationDao().all

        var isCheckParentChild = false
        isItemAvailable = false
        val allIds: MutableList<Int> = java.util.ArrayList()
        mixerallIds = java.util.ArrayList()
        mixerallIds.clear()
        parentChildMap.clear()

        if (stationModelList.isNotEmpty()) {
            val filteredIngredients = recipeModel.curatedIngredientsBaseModels.filter {
                it.fkIngredientBase != 0
            }

            if (filteredIngredients.isNotEmpty()) {
                for (liquor in filteredIngredients) {
                    allIds.add(liquor.fkIngredientBase)
                }
                /*for (liquor in filteredIngredients) {
                    isItemAvailable = Constants.isStationInIngredientsList(
                        stationModelList as ArrayList<StationModel>,
                        liquor
                    )
                    if (!isItemAvailable) {
                        break
                    }
                }*/
            }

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
                setLogic(object : LogicCallback {
                    override fun onLogicCompleted() {
                        // UI thread par ProgressDialog ko dismiss karna
                        Handler(Looper.getMainLooper()).post {
                            isCheckParentChild = false

                            if (isItemAvailable) {
                                val gson = Gson()
                                val parentChildMapJson = gson.toJson(parentChildMap)

                                val intent = Intent()
                                intent.putExtra("recipeId", recipeModel.id)
                                intent.putExtra("isFromParentChildCheck", true)
                                intent.putExtra("parentChildMapJson", parentChildMapJson)
                                intent.putExtra("tab", 2)
                                intent.putExtra("recipeId", recipeModel.id)
                                intent.putExtra("fromRecipeDetails", true)
                                intent.putExtra("isCustom", isCustom)
                                setResult(RESULT_OK, intent)
                                finish()
                            } else {
                                showToast(resources.getString(R.string.str_ingredients_not_available_into_station))

                            }

                            if (myProgressDialog != null && myProgressDialog!!.isShowing) {
                                myProgressDialog!!.dismiss()
                            }
                        }
                    }
                }, allIds, stationModelList)

            }

            if (!isCheckParentChild) {
                if (isItemAvailable) {
                    val intent = Intent()
                    intent.putExtra("tab", 2)
                    intent.putExtra("recipeId", recipeModel.id)
                    intent.putExtra("fromRecipeDetails", true)
                    intent.putExtra("isCustom", isCustom)
                    intent.putExtra("isFromParentChildCheck", true)
                    intent.putExtra("parentChildMapJson", "")
                    setResult(RESULT_OK, intent)
                    finish()
                } else {
                    showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                }
            }

        } else {
            showToast(resources.getString(R.string.str_please_add_ingredients_into_station))
        }
    }

    private fun setLogic(
        callback: LogicCallback,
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

                mixerallIds = getParentChildMixListData(mixerallIds, stationModelList)

                if (mixerallIds.isNotEmpty()) {
                    var mixerallIdsTemp: MutableList<Int> = java.util.ArrayList()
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


                    isItemAvailable = isStationInParentIngredientsList2(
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

    private fun addMixers(text: String) {
        val finalIntegers: List<Int> =
            AppDatabase.getDatabase(this)?.mixersDao()?.getMixersIds("%$text")!!
        if (text.equals("Cranberry Juice", ignoreCase = true)) {
            cranberryIntegers.addAll(finalIntegers)
        } else if (text.equals("Grapefruit Juice", ignoreCase = true)) {
            grapeFruitIntegers.addAll(finalIntegers)
        } else if (text.equals("Lemonade", ignoreCase = true)) {
            lemonadeIntegers.addAll(finalIntegers)
        } else if (text.equals("Lime Juice", ignoreCase = true)) {
            limeIntegers.addAll(finalIntegers)
        } else if (text.equals("Orange Juice", ignoreCase = true)) {
            orangeIntegers.addAll(finalIntegers)
        } else if (text.equals("Sugar Syrup", ignoreCase = true)) {
            orangeIntegers.addAll(finalIntegers)
        }
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(AboutRecipeFragment(recipeModel))
        fragmentAdapter.addFragment(RecipeDetailsFragment(recipeModel))
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        recipeViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                // Not needed for this example
            }

            override fun onPageSelected(position: Int) {
                // Update button backgrounds when ViewPager page changes
                updateButtonBackgrounds(position, buttons)
            }

            override fun onPageScrollStateChanged(state: Int) {
                // Not needed for this example
            }
        })
    }

    private fun updateButtonBackgrounds(selectedIndex: Int, buttons: List<TextView>) {
        // Update button backgrounds based on the selected index
        buttons.forEachIndexed { index, button ->
            val isSelected = index == selectedIndex
            val backgroundResource =
                if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.drawable.capsule_shape_gray_fill_round_corner_28
            val textColor =
                if (isSelected) resources.getColor(R.color.black) else resources.getColor(R.color.white)
            button.setBackgroundResource(backgroundResource)
            button.setTextColor(textColor)
        }
    }

    private class ViewPagerAdapter(manager: FragmentManager) :
        FragmentPagerAdapter(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        private val mFragmentList: MutableList<Fragment> = ArrayList()
        override fun getItem(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFragment(fragment: Fragment) {
            mFragmentList.add(fragment)
        }
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                Config.callAddActivity(
                    this@RecipeActivity,
                    Act.disconnect360.value,
                    getPrefString(Constants.deviceName360)
                )
                craftTv.visibility = View.GONE
                Toast.makeText(
                    activity,
                    Html.fromHtml(
                        "<font color='#FF8F7B'><b>" + activity!!.resources.getString(
                            R.string.str_disconnected_from_barsys360
                        ) + "</b></font>"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                Config.callAddActivity(
                    this@RecipeActivity,
                    Act.disconnectCoaster.value,
                    getPrefString(Constants.deviceNameCoaster)
                )
                Toast.makeText(
                    activity,
                    Html.fromHtml("<font color='#FF8F7B'><b>" + activity!!.resources.getString(R.string.str_disconnected_from_coaster) + "</b></font>"),
                    Toast.LENGTH_SHORT
                ).show()
            }
            mBindedService = null
            BarsysApplication.bleManager = null
            BarsysApplication.whichDeviceSelect = -1
            val userPN = getPrefString(phoneNumber)
            val userCC = userPN!!.substring(0, userPN.length - 10)
            if (userCC == "+1") {
                bottomOptionLayout.visibility = View.VISIBLE
                btnBuyWithInstacart.visibility = View.VISIBLE
            }
            if (fromPartyModeMixlists) {
                Config.bluetoothOff(this, HomeActivity::class.java)
            }
            craftTv.visibility = View.VISIBLE
        } else {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                Config.callAddActivity(
                    this@RecipeActivity,
                    Act.connected360.value,
                    getPrefString(Constants.deviceName360)
                )
                btnBuyWithInstacart.visibility = View.GONE
                bottomOptionLayout.visibility = View.GONE
            } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                Config.callAddActivity(
                    this@RecipeActivity,
                    Act.connectedCoaster.value,
                    getPrefString(Constants.deviceNameCoaster)
                )
            } else {
                bottomOptionLayout.visibility = View.VISIBLE
                val userPN = getPrefString(phoneNumber)
                val userCC = userPN!!.substring(0, userPN.length - 10)
                if (userCC == "+1") {
                    btnBuyWithInstacart.visibility = View.VISIBLE
                }
            }
        }
        setBluetoothIcon()
    }

    override fun onProgress(progress: Int, text: String) {

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            val id: Int? = data?.getIntExtra("id", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
                return
            } else if (id != null && id != 0) {
                if (recipeModel.id == id) {
                    val isLike: Int = data.getIntExtra("isLike", 0)
                    recipeModel.likedByYou = isLike
                    Config.setLikeDislike(recipeModel.likedByYou, likeImg)
                }
                return
            }
            setResult(RESULT_OK)
            finish()
        } else if (requestCode == Constants.RESULT_CLOSE_ALL) {
            val abc = data?.getBooleanExtra("ABC", false)
            if (abc != null) {
                if (abc) {
                    val intent = Intent()
                    intent.putExtra("ABC", true)
                    setResult(Constants.RESULT_CLOSE_ALL, intent)
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister the BroadcastReceiver
        isFromRecipeActivity = false
        unregisterReceiver(customRecipeBroadcastReceiver)
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.FreeMixOrderCall, ignoreCase = true)) {
            val jsonObject = jsonElement?.asJsonObject
            val message = Config.getJsonString(jsonObject, "msg")
            Log.d("TAG", "check machine existence: $message")
            FreeMixerDialog(this).showdialog()
        } else if (tag.equals(ZipCodeCall, ignoreCase = true)) {
            val jsonObject = jsonElement?.asJsonObject
            if (jsonObject!!.has("state")) {
                zipDialog.dismiss()
//            val country: String = Config.getJsonString(jsonObject, "country")
                val state: String = Config.getJsonString(jsonObject, "state")
//                val city: String = Config.getJsonString(jsonObject, "city")
                if (Commons.stateValue.contains(state)) {
                    showZipDialog(1)
                } else {
                    barsysInstacartRequest(
                        this,
                        null,
                        BarsysInstacartModelForRecipe(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            recipeId,
                            isCustom
                        ),
                        BarsysInstacartCall
                    )
                }
            } else if (jsonObject.has("error")) {
//                val error: String = Config.getJsonString(jsonObject, "error")
                showToast(this.getString(R.string.error_valid_zip_code))
            }
        } else if (tag.equals(BarsysInstacartCall, ignoreCase = true)) {
            zipDialog.dismiss()
            val jsonObject = jsonElement?.asJsonObject
            val msg = Config.getJsonObject(jsonObject, "msg")
            val products_link_url: String = Config.getJsonString(msg, "products_link_url")
            val intent = Intent(this, TermsConditionsScreen::class.java)
            intent.putExtra("url", products_link_url)
            this.startActivity(intent)
        } else if (tag.equals("loginV1", ignoreCase = true)) {
            if (LoginFlowDialogs.isFromLogin) {
                parseLoginSignup(
                    jsonElement,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            } else {
                Toast.makeText(
                    this,
                    resources.getString(R.string.error_msg_number_registerd),
                    Toast.LENGTH_LONG
                ).show()
            }

        } else if (tag.equals("verifyPhone", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                LoginFlowDialogs.confirmCodeDialog(
                    this,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            }
        } else if (tag.equals("verifyPhoneAcc", ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                LoginFlowDialogs.confirmCodeDialog(
                    this,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            }
        } else if (tag.equals("signupOtp", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                Config.setPrefBoolean(Constants.codeVerified, true)
                LoginFlowDialogs.cancelCountDownTimer()

                if (LoginFlowDialogs.isFromLogin) {
                    if (LoginFlowDialogs.checkAllDataUpdated(this)) {
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.putExtra("fromLoginFlow", true)
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finishAffinity()
                    }
                } else {
                    val userModel = UserModel("", "", "", 0, 0)
                    userModel.phone_number = LoginFlowDialogs.phoneString
                    val jsonString = Gson().toJson(userModel)
                    signUpCallv1(this, userModel, "signupApiCall")
                }
            } else {
                showToast(resources.getString(R.string.str_please_enter_valid_otp))
            }
        } else if (tag.equals("signupApiCall", ignoreCase = true)) {
            parseLoginSignup(jsonElement, false, "")
            showToast(resources.getString(R.string.str_mobile_number_is_registered))
        } else if (tag.equals("updateUser", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefLong(Constants.userDob, userModelUpdate!!.dateOfBirth)
            showToast(resources.getString(R.string.str_dob_is_registered))
            LoginFlowDialogs.enterNameDialog(this)
        } else if (tag.equals("updateUserForName", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefString(Constants.userName, userModelUpdate!!.username)
            showToast(resources.getString(R.string.str_user_name_is_registered))

            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            if (!preferenceOne) {
                getPreferenceQuestions(this, "0", Constants.GetPreferenceQuestion)
            } else {
                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("fromLoginFlow", true)
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finishAffinity()
            }
        } else if (tag.equals(Constants.GetPreferenceQuestion, ignoreCase = true)) {
            val preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                LoginFlowDialogs.enterPreferenceOneDialog(this, preferenceQuestionList)
            } else {
                // showToast("No Data Found")
                Handler().postDelayed(kotlinx.coroutines.Runnable {
                    getPreferenceQuestions(
                        this,
                        "1",
                        Constants.GetLastPreferenceQuestion
                    )
                }, 50)
            }
        } else if (tag.equals(Constants.AddPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceDialog != null && !LoginFlowDialogs.preferenceDialog!!.isShowing) {
                    getPreferenceQuestions(
                        this,
                        "1",
                        Constants.GetLastPreferenceQuestion
                    )
                }
            }, 50)

        } else if (tag.equals(Constants.GetLastPreferenceQuestion, true)) {
            val preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                LoginFlowDialogs.enterPreferenceTwoDialog(this, preferenceQuestionList)
            } else {
                showToast("No Data Found")
            }
        } else if (tag.equals(Constants.AddLastPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Config.setPrefBoolean(Constants.preferenceTwo, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceTwoDialog != null && !LoginFlowDialogs.preferenceTwoDialog!!.isShowing) {
                    showToast(resources.getString(R.string.str_preferences_are_registered))

                    val intent = Intent(this, HomeActivity::class.java)
                    intent.putExtra("fromLoginFlow", true)
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finishAffinity()
                }
            }, 50)
        }
    }

    override fun error(error: String?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (LoginFlowDialogs.isFromLogin) {
                Commons.showMessage(
                    this, error
                )
            } else {
                verifyphonenumberv1(this, LoginFlowDialogs.phoneString, "verifyPhone")
            }
        }

    }

    private fun storeIngredients() {
        val ingredientNamesList = mutableListOf<String>()
        if (recipeModel.curatedMixersBaseModels.isNotEmpty()) {
            // Process the recipes to add the base models and ingredient names
            for (mixer in recipeModel.curatedMixersBaseModels) {
                val curatedBaseModel = CuratedIngredientsBaseModel()
                curatedBaseModel.name = mixer.name
                curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
                curatedBaseModel.id = mixer.id
                recipeModel.curatedIngredientsBaseModels.add(curatedBaseModel)
            }
            println("recipe==> ${recipeModel.curatedIngredientsBaseModels}")
            recipeModel.curatedIngredientsBaseModels.forEach {
                ingredientNamesList.add(it.name.toString())
            }
            // Segregate ingredients into liquor and mixer lists
            val (liquorItemList, mixerItemList) = Constants.segregateLiquorsAndMixers(
                ingredientNamesList
            )

            // Call the airshipMixList with the segregated lists
            airshipRecipe(mixerItemList, liquorItemList)
            eventTrackingRecipe(recipeModel)
        }
    }

    private fun airshipRecipe(
        mixerItemList: List<String>, liquorItemList: List<String>
    ) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("recipe_or_mixlist_viewed_by_user")
            builder.addProperty("type", "recipe")
            builder.addProperty("name", titleTv.text.toString())
            builder.addProperty("mixers", JsonValue.wrapOpt(mixerItemList))
            builder.addProperty("viewed_on", System.currentTimeMillis())
            builder.addProperty("id", recipeId)
            builder.addProperty("base_spirits", JsonValue.wrapOpt(liquorItemList))
            val customEvent = builder.build()
            customEvent.track()
        }
    }
    private fun eventTrackingRecipe(recipeModel: RecipeModel) {
        UserNewEventService.recipeAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")

    }
    private fun eventTrackingMixlist(recipeModel: RecipeModel) {
        val userInventoryMixerModels: MutableList<UserInventoryMixerModel> =
            AppDatabase.getDatabase(
                this
            )?.userInventoryMixerDao()?.allCurated!!

      //  UserNewEventService.mixlistAnalyticsEvent(context = this, recipe = recipeModel, userInventoryMixerModels,legacyId = "Nil")

    }
    private fun eventTrackingCraft(recipeModel: RecipeModel) {
        UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")

    }
}