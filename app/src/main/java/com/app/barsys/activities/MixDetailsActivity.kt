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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.fragments.CocktailsFragment
import com.app.barsys.fragments.IngredientsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsysInstacartModelForMixlist
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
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
import com.app.barsys.utils.CocktailsStarterKitCleanupDialog
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BarsysInstacartCall
import com.app.barsys.utils.Constants.ZipCodeCall
import com.app.barsys.utils.Constants.segregateLiquorsAndMixers
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.bumptech.glide.Glide
import com.google.android.material.slider.Slider
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.urbanairship.analytics.CustomEvent
import com.urbanairship.json.JsonValue
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlin.concurrent.thread

class MixDetailsActivity : BaseActivity(), View.OnClickListener, ProgressListener,
    ConnectionListener, ResponseInterface, MixListDetailsAdapter.CraftCallBack {
    private lateinit var tvCocktails: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvTitle: TextView
    private lateinit var btnSetupmyBar: TextView
    private lateinit var mixDetailsViewPager: ViewPager
    private lateinit var ivBanner: ImageView
    private lateinit var backImg: ImageView
    private lateinit var shareImageView: ImageView
    private lateinit var btnBuyWithInstacart: TextView
    private lateinit var servingsSlider: Slider
    private lateinit var btnSetupStations: TextView
    private lateinit var llServings: LinearLayout
    private lateinit var cocktailsStarterKitCleanupDialog: CocktailsStarterKitCleanupDialog
    private lateinit var tvServingsIndicator: TextView
    private var playListId = 0
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private var isFromMyMixList: Boolean? = null
    private var playListImg: String? = null
    private var description: String? = null
    private var zipCodeText: String? = null
    private lateinit var zipDialog: Dialog
    private var servings: Float = 10F
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null
    private var recipeId: Int = 0
    val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private var liquorMixerItemList: List<String> = listOf()/*private lateinit var servingsSlider: SeekBar
    private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mix_details)
        activity = this
        setLocalBroadCast()
        init()
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("craftChipBroadCastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(craftChipBroadCastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(craftChipBroadCastReceiver, intentFilter)
        }
    }

    interface LogicCallback {
        fun onLogicCompleted()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)
        tvCocktails = findViewById(R.id.tvCocktails)
        tvIngredients = findViewById(R.id.tvIngredients)
        tvTitle = findViewById(R.id.titleTv)
        mixDetailsViewPager = findViewById(R.id.recipeViewPager)
        ivBanner = findViewById(R.id.ivBanner)
        backImg = findViewById(R.id.backImg)
        shareImageView = findViewById(R.id.shareImageView)
        btnBuyWithInstacart = findViewById(R.id.btnBuyWithInstacart)
        servingsSlider = findViewById(R.id.servingsSlider)
        btnSetupStations = findViewById(R.id.btnSetupStations)
        tvServingsIndicator = findViewById(R.id.tvServingsIndicator)
        llServings = findViewById(R.id.llServings)
        btnSetupmyBar = findViewById(R.id.btnSetupmyBar)
        cocktailsStarterKitCleanupDialog = CocktailsStarterKitCleanupDialog(this@MixDetailsActivity)
        recipeModel = RecipeModel()

        getIntentInfo()
        setClickListeners()
        setViewPagerButtons()
        setData()
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                btnSetupmyBar.visibility = View.VISIBLE
            }
        }
        btnSetupmyBar.setOnClickListener {
            println("mixerItemListforsetmybar $liquorMixerItemList")
            val intent = Intent(this, IngredientsActivity::class.java)
            intent.putStringArrayListExtra("ingredients_list", ArrayList(liquorMixerItemList))
            launcher.launch(intent)
        }
    }

    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                finish()
            }
        }

    private fun getIntentInfo() {
        playListId = intent.getIntExtra("playListId", 0)
        println("playListId $playListId")
        isFromMyMixList = intent.getBooleanExtra("isFromMyMixList", false)
    }

    private fun setClickListeners() {
        backImg.setOnClickListener(this)
        shareImageView.setOnClickListener(this)
        btnBuyWithInstacart.setOnClickListener(this)
        servingsSlider.addOnChangeListener { slider, value, fromUser ->
            if (value < 10f) {
                servingsSlider.value = 10f
            } else {
                servings = value
            }
//        val step = 10f
            tvServingsIndicator.text = String.format("%d", servings.toInt())
        }
//        val max = 30f
//        val min = 10f
//        servingsSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
//            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
//                if (progress < 15) {
//                    servingsSlider.progress = 15
//                    servings = min
//                } else {
//                    servings = when (servingsSlider.progress) {
//                        15 -> {
//                            min
//                        }
//
//                        55 -> {
//                            min + step
//                        }
//
//                        100 -> {
//                            max
//                        }
//
//                        else -> {
//                            when (servingsSlider.progress) {
//                                in 15..54 -> {
//                                    min
//                                }
//
//                                in 55..99 -> {
//                                    min + step
//                                }
//
//                                else -> {
//                                    max
//                                }
//                            }
//                        }
//                    }
//                    tvServingsIndicator.text = String.format("%d", servings.toInt())
//                }
//            }
//
//            override fun onStartTrackingTouch(seekBar: SeekBar?) {
//
//            }
//
//            override fun onStopTrackingTouch(seekBar: SeekBar?) {
//
//            }
//        })
    }

    override fun onClick(v: View?) {
        when (v!!.id) {
            R.id.backImg -> finish()
            R.id.shareImageView -> {
                if (!isFromMyMixList!!) {
                    description =
                        AppDatabase.getDatabase(this)?.playlistDao()?.getDescription(playListId)
                } else {
                    //description for user playlist dao is not available in database.
                }
                val name = tvTitle.text.toString()

                var slug = name.lowercase().replace(" ", "-")
                slug = slug.replace(":", "")

                createDyanmicLinkForAll(
                    playListId,
                    "mixlist",
                    name,
                    description = if (isFromMyMixList!! || description.isNullOrEmpty()) "" else description!!,
                    playListImg!!,
                    this,
                    slug
                )
            }

            R.id.btnBuyWithInstacart -> {
                showZipDialog(0)
            }

            R.id.btnSetupStations -> {
                for (recipe in recipeModels) {
                    for (mixer in recipe.curatedMixersBaseModels) {
                        val curatedBaseModel = CuratedIngredientsBaseModel()
                        curatedBaseModel.name = mixer.name
                        curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
                        curatedBaseModel.id = mixer.id
                        curatedBaseModel.fkIngredientBase = mixer.fkIngredientMixer
                        recipe.curatedIngredientsBaseModels.add(curatedBaseModel)
                    }

                    for (ingredient in recipe.curatedIngredientsBaseModels) {
                        var isAlreadyInList = false
                        for (ing in ingredientList) {
                            if (ing.name == ingredient.name) {
                                ing.baseQuantValue += ingredient.baseQuantValue
                                ing.recipeName.addAll(ingredient.recipeName)
                                isAlreadyInList = true
                                break
                            }
                        }
                        if (!isAlreadyInList) {
                            ingredientList.add(ingredient)
                        }
                    }
                }
                val stationList =
                    AppDatabase.getDatabase(this@MixDetailsActivity)?.stationDao()?.all
                if (stationList.isNullOrEmpty()) {
                    val bundle = Bundle()
                    bundle.putParcelableArrayList(Constants.isSerializableExtra, ingredientList)
                    bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)
                    val intent = Intent(this@MixDetailsActivity, StationSummaryActivity::class.java)
                    intent.putExtra(Constants.bundleParams, bundle)
                    ContextCompat.startActivity(this@MixDetailsActivity, intent, null)
                } else {
                    cocktailsStarterKitCleanupDialog.setCustomViews(ingredientList)
                    cocktailsStarterKitCleanupDialog.showDialog()
                }
            }
        }
    }

    private fun setViewPagerButtons() {
        val buttons = listOf(tvCocktails, tvIngredients)
        setViewPager(mixDetailsViewPager, buttons)
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                mixDetailsViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)
    }

    private fun setData() {
        if (!Commons.isSuccessLogin(this) || !LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
            llServings.visibility = View.GONE
        } else {
            val userPN = Config.getPrefString(Constants.phoneNumber)
            val userCC = userPN!!.substring(0, userPN.length - 10)
            if (userCC != "+1") {
                llServings.visibility = View.GONE
            }
        }

        if (isFromMyMixList!!) {
            shareImageView.visibility = View.GONE

            val recipeIds = AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()?.getAllIds(
                playListId, Config.getPrefInt(
                    Constants.userId
                )
            )
            tvTitle.text = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getName(playListId)
            playListImg =
                AppDatabase.getDatabase(this)?.userPlaylistDao()?.getPlayListImage(playListId)!!
            Glide.with(this).load(playListImg)
                .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(ivBanner)
            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    val recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds)
                    recipeModel?.curatedIngredientsGarnishModels =
                        (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                            ?.getAllRequired(recipeModel!!.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                    if (recipeModel != null) {
                        recipeModels.add(recipeModel)
                    } else {
                        if (setCustomRecipeData(rIds) != null) {
                            recipeModels.add(setCustomRecipeData(rIds)!!)
                        }
                    }
                }
                UserNewEventService.mixlistAnalyticsEvent(context = this,recipeModels,
                    barsysMixListId = AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()?.getAll(playListId).toString(),
                    barsysMixListName = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getName(playListId) ?: "",
                    barsysMixListImg =AppDatabase.getDatabase(this)?.userPlaylistDao()?.getPlayListImage(playListId) ?: ""
                )
            }
        } else {



            val recipeIds = AppDatabase.getDatabase(this)?.playListRecipeDao()?.getAll(playListId)
            tvTitle.text = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId)
            playListImg = AppDatabase.getDatabase(this)?.playlistDao()?.getPlayListImage(playListId)
            Glide.with(this).load(playListImg)
                .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(ivBanner)
            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds.fkRecipeDisp)?.let {
                        recipeModels.add(it)
                    }
                }

                UserNewEventService.mixlistAnalyticsEvent(context = this,  recipeModels,
                    barsysMixListId = AppDatabase.getDatabase(this)?.playListRecipeDao()?.getAll(playListId).toString(),
                    barsysMixListName = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId) ?: "",
                    barsysMixListImg =AppDatabase.getDatabase(this)?.playlistDao()?.getPlayListImage(playListId) ?: ""
                )
            }
        }
        storeIngredients()
    }

    private fun setCustomRecipeData(recipeId: Int): RecipeModel? {
        val userRecipeModel = AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)
        if (userRecipeModel == null) {
            return null
        } else {
            val stringBuilder = java.lang.StringBuilder()

            val recipeModel = RecipeModel()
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

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

            val userCuratedIngredientsBaseModel =
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedIngredientsBaseModel!!) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                curatedMixer.name = mixer.name
                bases.add(curatedMixer)
                stringBuilder.append(mixer.name).append(", ")
            }
            recipeModel.curatedIngredientsBaseModels = bases

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

            val userCuratedMixersBaseModels =
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedMixersBaseModels!!) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.name = mixer.name
                mixers.add(curatedMixer)
                stringBuilder.append(mixer.name).append(", ")
            }
            recipeModel.curatedMixersBaseModels = mixers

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
                    curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                    curatedMixer.requiredExtra = mixer.requiredExtra
                    garnishes.add(curatedMixer)
                    stringBuilder.append(curatedMixer.name).append(", ")
                }

            }
            var s = stringBuilder.toString().trim { it <= ' ' }
            if (s.endsWith(",")) {
                s = s.substring(0, s.length - 1)
            }
            s = s.split(",").joinToString(", ") { word ->
                word.trim().lowercase().replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }
            }

            recipeModel.recipesIngredients = s
            recipeModel.curatedIngredientsGarnishModels = garnishes
            return recipeModel
        }
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(CocktailsFragment(playListId, recipeModels))
        fragmentAdapter.addFragment(IngredientsFragment(playListId, recipeModels))
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixDetailsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int, positionOffset: Float, positionOffsetPixels: Int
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

    private val craftChipBroadCastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {

            Log.d("TAG", "onReceive: ${recipeModel.id}, $recipeId")

            // Handle the broadcast received from the service
            if ("craftChipBroadCastReceiver" == intent.action) {
                val resultIntent = Intent()
                resultIntent.putExtra("tab", 2)
                resultIntent.putExtra("recipeId", recipeId)
                resultIntent.putExtra("fromRecipeDetails", true)
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    resultIntent.putExtra("isFromParentChildCheck", true)
                    resultIntent.putExtra("parentChildMapJson", Gson().toJson(parentChildMap))
                }
                resultIntent.putExtra("isCustom", recipeModel.isCustom == 1)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(craftChipBroadCastReceiver)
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (data?.hasExtra("id") == true && resultCode == Activity.RESULT_OK) {
            recipeModels.clear()
            init()
            setResult(RESULT_OK)
        } else if (requestCode == 222 && resultCode == Activity.RESULT_OK) {
            setData()
            setResult(RESULT_OK)
        } else if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val a = data?.getIntExtra("recipeId", 0)
            val b = data?.getStringExtra("parentChildMapJson")
            Log.d("TAG", "onActivityResult: parentChildMapJson: $a, $b")
            setResult(RESULT_OK, data)
            finish()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(ZipCodeCall, ignoreCase = true)) {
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
                        this, BarsysInstacartModelForMixlist(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            playListId,
                            isFromMyMixList!!
                        ), null, BarsysInstacartCall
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
                    jsonElement, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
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
                    this, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
                )
            }
        } else if (tag.equals("verifyPhoneAcc", ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                LoginFlowDialogs.confirmCodeDialog(
                    this, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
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
                        this, "1", Constants.GetLastPreferenceQuestion
                    )
                }, 50)
            }
        } else if (tag.equals(Constants.AddPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceDialog != null && !LoginFlowDialogs.preferenceDialog!!.isShowing) {
                    getPreferenceQuestions(
                        this, "1", Constants.GetLastPreferenceQuestion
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
                        this, BarsysInstacartModelForMixlist(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            playListId,
                            isFromMyMixList!!
                        ), null, BarsysInstacartCall
                    )
                }
            }
        }
        zipDialog.show()
    }

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                    ?.getPerishableById(stationItem.ingredient)
                if (perishable != null) {
                    stationItem.perishable = perishable
                    if (stationItem.perishable!!) {
                        val timeStamp = stationItem.updated
                        val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                        val currentTimeMillis = Config.getCurrentMillisForUTC()
                        if (millisUpdated < currentTimeMillis) {
                            perishableIngredient = true
                        }
                        break
                    }
                }
            }
            if (perishableIngredient) {
                PerishableIngredientsAvailableDialog(this, stationsList)
                perishableIngredient = false
                return true
            }
        }
        return false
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

        if (mBindedService != null && mBindedService!!.btConnect) {
            this.recipeId = recipeId
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                if (checkPerishableIngredientsInStationsDialog()) {
                    //not-to-do
                } else {
                    val stationModelList = AppDatabase.getDatabase(this)!!.stationDao().all
                    var isIngredientsQtyAvailable = false
                    var isMixerQtyAvailable = false
                    var isCheckParentChild = false
                    isItemAvailable = false
                    val allIds: MutableList<Int> = java.util.ArrayList()
                    mixerallIds.clear()
                    mixerallIds = java.util.ArrayList()
                    parentChildMap.clear()

                    val curatedRecipe =
                        AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)
                    if (curatedRecipe != null) {
                        recipeModel.id = curatedRecipe.id
                        recipeModel.name = curatedRecipe.name
                        recipeModel.image = curatedRecipe.image
                        recipeModel.description = curatedRecipe.description
                        recipeModel.fkIngredientGlass = curatedRecipe.fkIngredientGlass
                        recipeModel.mixTechnique = curatedRecipe.mixTechnique
                        recipeModel.likedByYou = curatedRecipe.likedByYou
                        recipeModel.isCustom = 0

                        recipeModel.curatedIngredientsGarnishModels =
                            (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                                ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                        recipeModel = Config.getRecipe(this, recipeModel)
                    } else {
                        val userCuratedRecipe =
                            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
                        val customRecipeModel = RecipeModel()
                        customRecipeModel.id = userCuratedRecipe.id
                        customRecipeModel.name = userCuratedRecipe.name
                        customRecipeModel.image = userCuratedRecipe.image
                        customRecipeModel.description = userCuratedRecipe.description
                        customRecipeModel.fkIngredientGlass = userCuratedRecipe.fkIngrediendGlass
                        customRecipeModel.mixTechnique = userCuratedRecipe.mixTechnique
                        customRecipeModel.likedByYou = userCuratedRecipe.likedByYou
                        customRecipeModel.isCustom = 1

                        val userCuratedBase =
                            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()
                                ?.getAll(userCuratedRecipe.id)!!
                        for (userBase in userCuratedBase) {
                            val curatedIngredientBaseModel = CuratedIngredientsBaseModel()
                            curatedIngredientBaseModel.id = userBase.id
                            curatedIngredientBaseModel.name = userBase.name
                            curatedIngredientBaseModel.fkIngredientBase = userBase.fkIngredientBase
                            curatedIngredientBaseModel.baseQuantValue =
                                userBase.baseQuantValue!!.toDouble()
                            curatedIngredientBaseModel.fkNewIngredientBase =
                                userBase.fkNewIngredientBase
                            customRecipeModel.curatedIngredientsBaseModels.add(
                                curatedIngredientBaseModel
                            )
                        }

                        val userCuratedMixer =
                            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()
                                ?.getAll(userCuratedRecipe.id)!!
                        for (userMixer in userCuratedMixer) {
                            val curatedIngredientMixerModel = CuratedMixersBaseModel()
                            curatedIngredientMixerModel.id = userMixer.id
                            curatedIngredientMixerModel.name = userMixer.name
                            curatedIngredientMixerModel.fkIngredientMixer =
                                userMixer.fkIngredientMixer
                            curatedIngredientMixerModel.mixerQuantValue = userMixer.mixerQuantValue
                            curatedIngredientMixerModel.fkNewIngredientMixer =
                                userMixer.fkNewIngredientMixer
                            customRecipeModel.curatedMixersBaseModels.add(
                                curatedIngredientMixerModel
                            )
                        }

                        val userCuratedGarnish =
                            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                                ?.getAllById(userCuratedRecipe.id)!!
                        for (userGarnish in userCuratedGarnish) {
                            val curatedIngredientGarnishModel = CuratedIngredientsGarnishModel()
                            curatedIngredientGarnishModel.id = userGarnish.id
                            curatedIngredientGarnishModel.fkIngredientGarnish =
                                userGarnish.fkIngredientGarnish
                            curatedIngredientGarnishModel.garnishQuantMetric =
                                userGarnish.garnishQuantMetric?.toInt()!!
                            curatedIngredientGarnishModel.garnishQuantValue =
                                userGarnish.garnishQuantValue?.toDouble()!!
                            curatedIngredientGarnishModel.fkNewIngredientGarnish =
                                userGarnish.fkNewIngredientGarnish
                            customRecipeModel.curatedIngredientsGarnishModels.add(
                                curatedIngredientGarnishModel
                            )
                        }
                        recipeModel = customRecipeModel
                    }

                    if (stationModelList.isNotEmpty()) {
                        val filteredIngredients = recipeModel.curatedIngredientsBaseModels.filter {
                            it.fkIngredientBase != 0
                        }

                        if (filteredIngredients.isNotEmpty()) {
                            for (liquor in filteredIngredients) {
                                allIds.add(liquor.fkIngredientBase)
                            }/* for (liquor in filteredIngredients) {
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
                                    stationModelList as ArrayList<StationModel>, mixer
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
                                        Log.d(
                                            "TAG",
                                            "onCraftClick: $isItemAvailable, $isMixerQtyAvailable, $isIngredientsQtyAvailable"
                                        )
                                        if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                            val gson = Gson()
                                            val parentChildMapJson = gson.toJson(parentChildMap)
                                            Log.d("TAG", "onLogicCompleted: hello - 1")
                                            val intent = Intent(
                                                applicationContext, PouringActivity::class.java
                                            )
                                            intent.putExtra("recipeId", recipeModel.id)
                                            intent.putExtra("isFromParentChildCheck", true)
                                            intent.putExtra(
                                                "parentChildMapJson", parentChildMapJson
                                            )
                                            startActivityForResult(
                                                intent, Constants.MoreOptionRequestCode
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
                }
            } else {
                UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")
                val intent = Intent(this, PouringActivity::class.java)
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
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/collections")
            intent.putExtra("terms", "Products")
            startActivity(intent)
        }
        val radius = 20f

        val decorView = window.decorView
        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this)).setBlurRadius(radius)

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

        blurView.setupWith(rootView, RenderScriptBlur(this)).setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()/*val isCoasterOnBoardOpen1 = Config.getPrefBoolean(Constants.isCoasterOnBoardOpen)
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
            whichDeviceSelect = Constants.IS_BARSYS_COSTER
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()/*val is360OnBoardOpen1 = Config.getPrefBoolean(Constants.is360OnBoardOpen)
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

            whichDeviceSelect = Constants.IS_BARSYS_360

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

        blurView.setupWith(rootView, RenderScriptBlur(this)).setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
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
                AvailableMachineAdapter(list, mBindedService, activity, null)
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
                                true, bluetoothAdapter, activity, 100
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
        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            println(
                "this i s;afldsf;lasd flas;dlf::::::: ${
                    Config.getValidStarterKit(
                        this,
                        playListId
                    )
                }"
            )
            println("mixerItemListforsetmybar $liquorMixerItemList")
            /*if (Config.getValidStarterKit(this, playListId)) {
                  btnSetupStations.visibility = View.VISIBLE
              } else {
                  btnSetupStations.visibility = View.GONE
              }*/
            val uniqueList = liquorMixerItemList.distinct()
            if (uniqueList.size <= 6) {
                btnSetupStations.visibility = View.VISIBLE
            } else {
                btnSetupStations.visibility = View.GONE
            }
            llServings.visibility = View.GONE
        } else {
            btnSetupStations.visibility = View.GONE
            val userPN = Config.getPrefString(Constants.phoneNumber)
            if (!userPN.isNullOrEmpty()) {
                val userCC = userPN.substring(0, userPN.length - 10)
                if (userCC == "+1") {
                    llServings.visibility = View.VISIBLE
                }
            } else {
                llServings.visibility = View.GONE
            }
        }
    }

    private fun setLogic(
        callback: LogicCallback, allIds: MutableList<Int>, stationModelList: List<StationModel>
    ) {
        Handler(Looper.getMainLooper()).postDelayed({
            val parentChain: List<IngredientsTable> = Constants.getParentChain(this, allIds)/* val childChain: List<IngredientsTable> =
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
                            }/*ingredient =
                                AppDatabase.getDatabase(this)?.ingredientsDao()
                                    ?.getIngredientById(ingredient.parent_ingredient_id)*/
                        }
                    }
                    //   }
                }
            }/*if (childChain.isNotEmpty()) {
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
                        mixerallIdsTemp, stationModelList as ArrayList<StationModel>
                    )
                }

            }
            callback.onLogicCompleted()
        }, 10)

    }

    private fun getParentChildMixListData(
        mixerallIds: MutableList<Int>, stationModelList: List<StationModel>
    ): MutableList<Int> {
        val parentChainMixer: List<MixersTable> = Constants.getParentMixerChain(this, mixerallIds)/* val childChainMixer: List<MixersTable> =
             Constants.getChildChainMixer(this, mixerallIds)*/
        var mixerallIdsToAdd: MutableList<Int> = java.util.ArrayList()

        if (parentChainMixer.isNotEmpty()) {/* for (id in mixerallIds) {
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
                        }/*ingredient = AppDatabase.getDatabase(this)?.mixersDao()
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
         }*//* if (childChainMixer.isNotEmpty()) {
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

    override fun onConnectionChanged(state: Boolean) {
        Log.d("TAG", "onConnectionChanged: $state")
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                btnSetupmyBar.visibility = View.VISIBLE
            }
        }
    }

    override fun onProgress(progress: Int, text: String) {}

    private fun storeIngredients() {
        val ingredientNamesList = mutableListOf<String>()
        if (recipeModels.isNotEmpty()) {
            // Process each recipe and assign necessary data
            recipeModels.filter { it.isCustom == 0 }.forEach { item ->
                val recipeTempModel = Config.getRecipe(this, item)
                item.apply {
                    curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
                    curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
                    curatedIngredientsGarnishModels =
                        AppDatabase.getDatabase(this@MixDetailsActivity)
                            ?.curatedIngredientsGarnishDao()
                            ?.getAllGarnish(id) as? ArrayList<CuratedIngredientsGarnishModel>
                            ?: arrayListOf()
                }
            }

            // Process the recipes to add the base models and ingredient names
            recipeModels.forEach { recipe ->
                recipe.curatedMixersBaseModels.forEach { mixer ->
                    recipe.curatedIngredientsBaseModels.add(CuratedIngredientsBaseModel().apply {
                        name = mixer.name
                        baseQuantValue = mixer.mixerQuantValue
                        id = mixer.id
                        brand = mixer.brand
                        brandIcon = mixer.brandIcon
                        recipeName.add(recipe.name)
                        fkIngredientBase = mixer.fkIngredientMixer
                    })
                }

                // Collect all ingredient names
                ingredientNamesList.addAll(recipe.curatedIngredientsBaseModels.map { it.name.toString() })
            }

            liquorMixerItemList = ingredientNamesList
            // Segregate ingredients into liquor and mixer lists
            val (liquorItemList, mixerItemList) = segregateLiquorsAndMixers(ingredientNamesList)
            // Call the airshipMixList with the segregated lists
            airshipMixList(mixerItemList, liquorItemList)
        }
    }

    private fun airshipMixList(
        mixerItemList: List<String>, liquorItemList: List<String>
    ) {
        thread(start = true) {
            //custom event track
            val builder = CustomEvent.newBuilder("recipe_or_mixlist_viewed_by_user")
            builder.addProperty("type", "mixlist")
            builder.addProperty("name", tvTitle.text.toString())
            builder.addProperty("mixers", JsonValue.wrapOpt(mixerItemList))
            builder.addProperty("viewed_on", System.currentTimeMillis())
            builder.addProperty("id", playListId)
            builder.addProperty("base_spirits", JsonValue.wrapOpt(liquorItemList))
            val customEvent = builder.build()
            customEvent.track()
        }
    }
}