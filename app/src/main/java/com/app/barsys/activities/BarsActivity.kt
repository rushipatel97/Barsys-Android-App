package com.app.barsys.activities

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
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
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.CocktailBarsAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.eventmapping.PropertiesEvent
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.fragments.AboutBarsFragment
import com.app.barsys.fragments.CocktailBarsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsDetailsModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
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
import com.app.barsys.utils.CenterCropPlayerView
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EventMappingHelper
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.makeramen.roundedimageview.RoundedImageView
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class BarsActivity : BaseActivity(), ProgressListener,
    ConnectionListener, ResponseInterface, CocktailBarsAdapter.CraftCallBack {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var shareImg: ImageView
    private lateinit var aboutTv: TextView
    private lateinit var btnSetupmyBar: TextView
    private lateinit var cocktailsTv: TextView
    private lateinit var barsViewPager: ViewPager
    private lateinit var imageViewPager: RoundedImageView
    private lateinit var titleTv: TextView
    private lateinit var playerView: CenterCropPlayerView
    private var mixologist: BarsModel? = null
    private var player: SimpleExoPlayer? = null
    private lateinit var cocktailFragment: CocktailBarsFragment
    private lateinit var aboutBarsFragment: AboutBarsFragment
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()

    /*private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null
    private var liquorMixerItemList: List<String> = listOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bars)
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

    private val craftChipBroadCastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // Handle the broadcast received from the service
            if ("craftChipBroadCastReceiver" == intent.action) {
                val resultIntent = Intent()
                resultIntent.putExtra("tab", 2)
                resultIntent.putExtra("recipeId", recipeModel.id)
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

    private fun init() {
        registerScreenName(javaClass.simpleName)

        shareImg = findViewById(R.id.shareImg)
        backImg = findViewById(R.id.backImg)
        aboutTv = findViewById(R.id.aboutTv)
        moreIv = findViewById(R.id.moreIv)
        cocktailsTv = findViewById(R.id.cocktailsTv)
        barsViewPager = findViewById(R.id.barsViewPager)
        imageViewPager = findViewById(R.id.imageViewPager)
        titleTv = findViewById(R.id.titleTv)
        playerView = findViewById(R.id.playerView)
        btnSetupmyBar = findViewById(R.id.btnSetupmyBar)
        recipeModel = RecipeModel()

        backImg.setOnClickListener { finish() }

        val buttons = listOf(aboutTv, cocktailsTv)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                barsViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)

        mixologist = intent.getParcelableExtra("bars")

        Log.d("TAG", "init: ${mixologist?.slug}")

        if (mixologist == null) {
            finish()
            return
        }
        shareImg.setOnClickListener {
            createDyanmicLinkForAll(
                mixologist!!.id,
                "bars",
                mixologist!!.name!!,
                mixologist!!.description!!,
                mixologist!!.imageUrl!!,
                this, mixologist!!.slug!!
            )
        }

        Glide.with(this).load(mixologist?.imageUrl)
            .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(imageViewPager)
        titleTv.text = mixologist?.name

        setViewPager(barsViewPager, buttons)
        getBarBySlug(this, mixologist?.slug!!, "getBarBySlug")

        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                btnSetupmyBar.visibility = View.VISIBLE
            }
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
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

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)

        cocktailFragment = CocktailBarsFragment()
        aboutBarsFragment = AboutBarsFragment(mixologist)

        fragmentAdapter.addFragment(aboutBarsFragment)
        fragmentAdapter.addFragment(cocktailFragment)
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        barsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getBarBySlug", ignoreCase = true)) {
            val barsDetailsModel = BarsDetailsModel.getBarsBySlug(jsonElement!!)
            if (cocktailFragment.isAdded && !barsDetailsModel!!.recipeModel.isNullOrEmpty()) {
                val tempRecipeList = ArrayList<RecipeModel>()
                for (recipe in barsDetailsModel.recipeModel) {
                    val recipeTemp =
                        AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipe.id)
                    if (recipeTemp != null) {
                        tempRecipeList.add(recipeTemp)
                    }
                }
                cocktailFragment.setAdapter(tempRecipeList)
                storeIngredients(tempRecipeList)
            }
            if (aboutBarsFragment.isAdded && !barsDetailsModel!!.location.isNullOrEmpty()) {
                aboutBarsFragment.updateName(barsDetailsModel.location!!)
            }
            setVideoView(barsDetailsModel)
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

    private fun setVideoView(barsDetailsModel: BarsDetailsModel?) {
        player = SimpleExoPlayer.Builder(this).build()
        val zoomIn = ObjectAnimator.ofPropertyValuesHolder(
            imageViewPager,
            PropertyValuesHolder.ofFloat("scaleX", 1.1f),
            PropertyValuesHolder.ofFloat("scaleY", 1.1f)
        ).apply {
            duration = 1200 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        // Zoom out animation
        val zoomOut = ObjectAnimator.ofPropertyValuesHolder(
            imageViewPager,
            PropertyValuesHolder.ofFloat("scaleX", 0.9f),
            PropertyValuesHolder.ofFloat("scaleY", 0.9f)
        ).apply {
            duration = 1000 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        playerView.player = player
        playerView.useController = false

        val mediaItem = MediaItem.fromUri(barsDetailsModel!!.videoUrl!!)
        player!!.setMediaItem(mediaItem)

        player!!.prepare()
        player!!.play()

        Glide.with(this).load(barsDetailsModel.thumbImage).centerCrop()
            .into(imageViewPager)
        val zoomInOutAnimatorSet = AnimatorSet()
        zoomInOutAnimatorSet.playSequentially(
            zoomIn,
            zoomOut
        )
        imageViewPager.visibility = View.VISIBLE
        zoomInOutAnimatorSet.start()

        player!!.seekTo(0)
        player!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        imageViewPager.visibility = View.GONE
                        zoomInOutAnimatorSet.cancel()
                    }

                    Player.STATE_BUFFERING -> {

                    }

                    Player.STATE_ENDED -> {
                        player!!.seekTo(0)
                    }
                }
            }
        })
        player!!.volume = 0f

    }

    override fun onDestroy() {
        super.onDestroy()
        if (player != null) {
            player!!.stop()
        }
        unregisterReceiver(craftChipBroadCastReceiver)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)

                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean =
                        data.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val recipeId: Int = data.getIntExtra("recipeId", 0)
                        val isCustom: Boolean =
                            data.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean =
                            data.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
            }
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

        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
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
                                        Config.callAddActivity(
                                            this@BarsActivity,
                                            Act.craft360.value,
                                            Config.getPrefString(Constants.deviceName360)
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
                            Config.callAddActivity(
                                this@BarsActivity,
                                Act.craft360.value,
                                Config.getPrefString(Constants.deviceName360)
                            )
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
                Config.callAddActivity(
                    this@BarsActivity,
                    Act.craftCoaster.value,
                    Config.getPrefString(Constants.deviceNameCoaster)
                )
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
            whichDeviceSelect = Constants.IS_BARSYS_COSTER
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

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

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

    override fun onConnectionChanged(state: Boolean) {

    }

    override fun onProgress(progress: Int, text: String) {

    }

    private fun storeIngredients(recipeModels: ArrayList<RecipeModel>) {
        val ingredientNamesList = mutableListOf<String>()
        if (recipeModels.isNotEmpty()) {
            // Process each recipe and assign necessary data
            recipeModels.filter { it.isCustom == 0 }.forEach { item ->
                val recipeTempModel = Config.getRecipe(this, item)
                item.apply {
                    curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
                    curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
                    curatedIngredientsGarnishModels =
                        AppDatabase.getDatabase(this@BarsActivity)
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

        }
    }
    private fun eventTrackingRecipe(recipeModel: RecipeModel) {
        UserNewEventService.recipeAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")
    }

}