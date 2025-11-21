package com.app.barsys.activities

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.Html
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.CrowdFavoriteAdapter
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.adapter.RecipeAdapter
import com.app.barsys.application.BarsysApplication.Companion.bleManager
import com.app.barsys.application.BarsysApplication.Companion.deepLinkStr
import com.app.barsys.application.BarsysApplication.Companion.isFromDeepLinks
import com.app.barsys.application.BarsysApplication.Companion.isSearchDialogCancel
import com.app.barsys.application.BarsysApplication.Companion.isSearchWorking
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.BuParentIngredientsModel
import com.app.barsys.database.GarnishTable
import com.app.barsys.database.GarnishTable.getAllGarnish
import com.app.barsys.database.GlassModel
import com.app.barsys.database.IceModel
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.SearchMappingModel
import com.app.barsys.database.SearchMappingModel.getSearchMapping
import com.app.barsys.database.UserFavoritesModel
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.database.UserPlayListRecipes
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.databinding.DialogChangeDeviceNameBinding
import com.app.barsys.databinding.DialogDeviceNameConfirmBinding
import com.app.barsys.databinding.DialogNamechangesSuccessfulBinding
import com.app.barsys.databinding.DialogWrongDeviceBinding
import com.app.barsys.dialogs.ErrorDialog
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.eventmapping.PropertiesEvent
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.fragments.ControlCenterFragment
import com.app.barsys.fragments.CraftParentCoasterFragment
import com.app.barsys.fragments.CraftParentCoasterFragment.Companion.isCraftScreenVisible
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.fragments.ExploreFragment
import com.app.barsys.fragments.SearchFragment
import com.app.barsys.fragments.StationFragment
import com.app.barsys.interfaces.BarsysInterfaces
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.ExploreVideoCoaster
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.IngredientsBrand
import com.app.barsys.models.IngredientsBrand.Companion.getIngredientsBrand
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.OldDeviceNameModel
import com.app.barsys.models.PlayListCategoryModel
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.models.VersionModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.rest.ApiClient
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Act
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.CheckBarsys360Connection
import com.app.barsys.utils.Constants.CheckCoasterConnection
import com.app.barsys.utils.Constants.DeleteUserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.GarnishApiCall
import com.app.barsys.utils.Constants.GetBlogs
import com.app.barsys.utils.Constants.GetExploreCoasterVideos
import com.app.barsys.utils.Constants.GetExploreVideos
import com.app.barsys.utils.Constants.GetUserFavoritesApiCall
import com.app.barsys.utils.Constants.GetUserPlaylist
import com.app.barsys.utils.Constants.GetUserPlaylistMapping
import com.app.barsys.utils.Constants.GlassApiCall
import com.app.barsys.utils.Constants.IceApiCall
import com.app.barsys.utils.Constants.IngredientMixerApiCall
import com.app.barsys.utils.Constants.IngredientsApiCall
import com.app.barsys.utils.Constants.IngredientsBrandCall
import com.app.barsys.utils.Constants.MoreOptionRequestCode
import com.app.barsys.utils.Constants.PlayListApiCall
import com.app.barsys.utils.Constants.RecipeApiCall
import com.app.barsys.utils.Constants.SearchMappingApiCall
import com.app.barsys.utils.Constants.UserInventoryBaseGetApiCallL
import com.app.barsys.utils.Constants.UserInventoryMixerGetApiCallL
import com.app.barsys.utils.Constants.UserMixlogists
import com.app.barsys.utils.Constants.authToken
import com.app.barsys.utils.Constants.bars
import com.app.barsys.utils.Constants.barsVersion
import com.app.barsys.utils.Constants.blogs
import com.app.barsys.utils.Constants.blogsVersion
import com.app.barsys.utils.Constants.convertIfAlphabetical
import com.app.barsys.utils.Constants.curatedRecipe
import com.app.barsys.utils.Constants.curatedRecipeVersion
import com.app.barsys.utils.Constants.deviceName360
import com.app.barsys.utils.Constants.deviceNameCoaster
import com.app.barsys.utils.Constants.garnish
import com.app.barsys.utils.Constants.garnishVersion
import com.app.barsys.utils.Constants.getBarsData
import com.app.barsys.utils.Constants.glass
import com.app.barsys.utils.Constants.glassVersion
import com.app.barsys.utils.Constants.ice
import com.app.barsys.utils.Constants.iceVersion
import com.app.barsys.utils.Constants.ingredientBase
import com.app.barsys.utils.Constants.ingredientBaseVersion
import com.app.barsys.utils.Constants.ingredientBrand
import com.app.barsys.utils.Constants.ingredientBrandVersion
import com.app.barsys.utils.Constants.ingredientMixerVersion
import com.app.barsys.utils.Constants.ingredientsMixer
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.Constants.isDeviceConnectRedirection
import com.app.barsys.utils.Constants.isIngredients
import com.app.barsys.utils.Constants.isScreenRedirection
import com.app.barsys.utils.Constants.mixlistVersion
import com.app.barsys.utils.Constants.mixologist
import com.app.barsys.utils.Constants.mixologistVersion
import com.app.barsys.utils.Constants.parentIngredient
import com.app.barsys.utils.Constants.parentIngredientVersion
import com.app.barsys.utils.Constants.phoneNumber
import com.app.barsys.utils.Constants.playlist
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.Constants.videos
import com.app.barsys.utils.Constants.videosVersion
import com.app.barsys.utils.FreeMixerDialog
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.NonSwipeableViewPager
import com.app.barsys.utils.PartyModeCleanDialog
import com.app.barsys.utils.PartyModeConnectionAlert
import com.app.barsys.utils.PartyModeDialog
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.app.barsys.utils.SessionHelper
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.devhoony.lottieproegressdialog.LottieProgressDialog
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.makeramen.roundedimageview.RoundedImageView
import com.urbanairship.UAirship
import com.urbanairship.analytics.CustomEvent
import com.urbanairship.json.JsonValue
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit


class HomeActivity : BaseActivity(), ResponseInterface, DrawerLayout.DrawerListener,
    ProgressListener, ConnectionListener, CrowdFavoriteAdapter.CraftCallBack,
    RecipeAdapter.CraftCallBack, ReadyToPourAdapter.CraftCallBack,
    PartyModeDialog.OpenPartyModeCleanDialog, BaseActivity.InternetDisconnected {
    private var deviceConnected: String = ""
    lateinit var viewPager: NonSwipeableViewPager
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var iconIv: ImageView
    private lateinit var imageView5: ImageView
    private lateinit var closeImg: ImageView
    private lateinit var rightArrowDevice: ImageView
    private lateinit var bluetoothIv: ImageView
    private lateinit var deviceIcon: ImageView
    private lateinit var tabTextView1: TextView
    private lateinit var tabTextView2: TextView
    private lateinit var tabTextView3: TextView
    private lateinit var tabTextView4: TextView
    private lateinit var tabTextView5: TextView
    private lateinit var deviceInfoTv: TextView
    private lateinit var titleTv: TextView
    private lateinit var subTitleTv: TextView
    private lateinit var progressTextTv: TextView
    private lateinit var stationFlushTv: TextView
    private lateinit var stationCleanTv: TextView
    private lateinit var systemResetTv: TextView
    private lateinit var deviceTv: TextView
    private lateinit var deviceLayout: RelativeLayout
    private lateinit var mainLayout: RelativeLayout
    private lateinit var settingsLayout: RelativeLayout
    private lateinit var myDrinkLayout: LinearLayout
    private lateinit var mixlistLayout: LinearLayout
    private lateinit var favoriteLayout: LinearLayout
    private lateinit var myBarLayout: LinearLayout
    private lateinit var party_mode_layout: LinearLayout
    private lateinit var ai_chatbot_layout: LinearLayout
    private var fileProgressDialog: LottieProgressDialog? = null
    private var myProgressDialog: MyProgressDialog? = null
    private var isFromOpen: Boolean = false
    private var versionCount = 0
    private var apiCount = 0
    private lateinit var bottomView: LinearLayout
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var userNameTv: TextView
    private lateinit var profileImg: RoundedImageView
    private lateinit var progressLayout: RelativeLayout
    private lateinit var progressBar: ProgressBar
    var searchableDeviceDialog: Dialog? = null
    var overQtyStationUpdated: Boolean = false
    private var countDownTimer: CountDownTimer? = null
    private lateinit var viewPagerFragmentAdapter: ViewPagerAdapter
    private var currentIndex = 0
    private val icons = listOf(
        R.drawable.my_bar_img,
        R.drawable.home_img,
        R.drawable.create_img,
        R.drawable.barsys_icon_explore,
        R.drawable.search_icon
    )
    private val titleList = listOf("My Bar", "Craft", "Create", "Explore", "Search Recipes")
    private val subTitleList = listOf(
        "Your personal bar! List all your ingredients here, from liquors to mixers, and let the app suggest what you can craft.",
        "Get inspired! Based on what’s in your bar, discover thousands of cocktails you can create right now.",
        "Unleash your creativity! Design your own unique cocktails or edit existing ones. Save them for later or craft them instantly.",
        "Discover something new! Explore fresh cocktails, themed mixlists, and exclusive content from brands and mixologists.",
        "Find what you need! Search for any cocktail, ingredient, mixlist, and more with our intuitive search function."
    )
    private var scheduledExecutor: ScheduledExecutorService? = null
    private var fromLoginFlow: Boolean = false

    /*private lateinit var channel: MethodChannel
    private lateinit var flutterEngine: FlutterEngine*/
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()
    private lateinit var recipeModel: RecipeModel
    private lateinit var partyModeDialog: PartyModeDialog
    private lateinit var partyModeConnectionAlert: PartyModeConnectionAlert
    private lateinit var partyModeCleanDialog: PartyModeCleanDialog
    private var oldCount: Int = 0

    companion object {
        var isFromPartyMode: Boolean = false
        var isFromHomeActivity: Boolean = false
        var isApiFailed: Boolean = false
    }

    private lateinit var errorDialog: ErrorDialog

    private val craftParentFragment = CraftParentCoasterFragment()
    private val createFragment = CreateFragment()
    private val exploreFragment = ExploreFragment()
    private val searchFragment = SearchFragment()
    private val controlCenterFragment = ControlCenterFragment()
    val answerOptionList: ArrayList<String> = ArrayList()
    var recipeModels: ArrayList<RecipeModel> = ArrayList()

    private val homeScreenCustomizeBroadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val isTabSelected: Int? = intent?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                setTab(isTabSelected)
                if (isTabSelected == 2) {
                    checkFromRecipeDetails(intent)
                }
            }
        }
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("homeScreenCustomizeBroadCastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(homeScreenCustomizeBroadCastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(homeScreenCustomizeBroadCastReceiver, intentFilter)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_home)
        val mainRoot = findViewById<View>(R.id.mainLayout)
        ViewCompat.setOnApplyWindowInsetsListener(mainRoot) { v, insets ->
            val sys = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            WindowInsetsCompat.CONSUMED
        }
        activity = this
        init()
        homeCalling()
    }

    private fun resetVariables() {
        oldCount = 0
        isApiFailed = false
        isFromOpen = false
        versionCount = 0
        apiCount = 0
        overQtyStationUpdated = false
        countDownTimer = null
        currentIndex = 0
    }

    private fun homeCalling() {
        Log.d("TAG", "onCreate: accessToken: ${getPrefString(authToken)}")
        resetVariables()
        setLocalBroadCast()
        onboardingHome()
        if (!isNetworkConnected(this)) {
            if (!isDestroyed) {
                setViewPager()
                // comment for lock screen
                /*if (Commons.isHostModeEnable()) {
                    setTab(1)
                } else {
                    setTab(3)
                }*/
                setTab(3)
                //   getFirebaseResult()
                setDeepLinks()
            }
        } else {
            if (AppDatabase.getDatabase(this)?.recipeDao()?.getAllLimit(10)?.size != 0) {
                fromLoginFlow = intent.getBooleanExtra("fromLoginFlow", false)
                if (fromLoginFlow) {
                    callWithLoginApis()
                } else {
                    setViewPager()
                    setTab(3)
                    //    getFirebaseResult()
                    setDeepLinks()
                    setNamedUserAttributes()
                }
            } else {
                if (Commons.isSuccessLogin(this) && LoginFlowDialogs.checkAllDataUpdatedForNavigation(
                        this
                    )
                ) {
                    callWithLoginApis()
                } else {
                    viewPager.visibility = View.GONE
                    mainLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.explore_dummy_bg))
                    setViewPager()
                    setTab(3)
                    Commons.showLoginAskingDialog(
                        this, object : Commons.Companion.LoginAskingDialogClickListener {
                            override fun onNextClicked() {

                            }

                            override fun onSkipClicked() {
                                callingCommonApis()
                            }
                        })
                }
            }
            if (getPrefString(authToken) != "") {
                callSessionApi()
            }
        }
        val channelId = UAirship.shared().channel.id
        Log.e("channelId", "onCreate: " + channelId)
        Log.d("TAG", "checkMachineExistence: ${getPrefString(authToken)}")/*val message = "222,209,1,101.10,2,102.80,0.00,0.00,0.00,0.00,0.00,0.00,5,5.00,0.00,0.00,d"
        try {
            val parsedData = Constants.parseMessage(message)
            parsedData.forEach { (stationName, quantity) ->
                Log.e("checkStationData", "Station Name: "+stationName )
                Log.e("checkStationData", "Quantities: "+quantity )
            }

        } catch (e: IllegalArgumentException) {
            println(e.message)
        }*/

        /*Deep Linking Code*/
        val intent = intent
        if (intent != null && intent.data != null) {
            val data = intent.data
            val deepLink = data.toString()
            checkForDeepLink(deepLink)
        }
        appsFlyer()
    }

    fun callingCommonApis() {
        isFromOpen = true
        versionCount = 12
        mainLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.load_screen_bg))
        if (!isDestroyed) {
            //fileProgressDialog = Config.customProgressBar(this)
            progressLayout.visibility = View.VISIBLE
            bottomView.visibility = View.GONE
            // viewPager.visibility = View.GONE
        }
        startTimer()

        getCommonRecipeApicall(this@HomeActivity, RecipeApiCall)
        getCommonExploreVideos(this@HomeActivity, GetExploreVideos)
        getCommonBlogs(this@HomeActivity, GetBlogs)
        getCommonIngredientsApicall(this@HomeActivity, IngredientsApiCall)
        getCommonIngredientMixerApicall(
            this@HomeActivity, IngredientMixerApiCall
        )
        commonIceApicall(this@HomeActivity, IceApiCall)
        commonGlassApicall(this@HomeActivity, GlassApiCall)
        commonGarnishApicall(this@HomeActivity, GarnishApiCall)
        commonBrandApicall(this@HomeActivity, IngredientsBrandCall)
        getCommonAllplaylist(this@HomeActivity, PlayListApiCall)
        getBars(this@HomeActivity, getBarsData)
        getCommonMixologists(this@HomeActivity, UserMixlogists)
    }

    private fun callWithLoginApis() {
        isFromOpen = true
        versionCount = 21
        if (!isDestroyed) {
            //fileProgressDialog = Config.customProgressBar(this)
            progressLayout.visibility = View.VISIBLE
            bottomView.visibility = View.GONE
            viewPager.visibility = View.GONE
        }
        startTimer()
        getBuParentIngredients(this, Constants.GetBuParentIngredients)
        getExploreVideos(this, GetExploreVideos)
        getBlogs(this, GetBlogs)
        getRecipeApicall(this, RecipeApiCall)
        getAllplaylist(this, PlayListApiCall)
        getBars(this, getBarsData)
        getMixologists(this, UserMixlogists)
        brandApicall(this, IngredientsBrandCall)
        getIngredientsApicall(this, IngredientsApiCall)
        getIngredientMixerApicall(this, IngredientMixerApiCall)
        searchMapping(this, SearchMappingApiCall)
        garnishApicall(this, GarnishApiCall)
        glassApicall(this, GlassApiCall)
        iceApicall(this, IceApiCall)
        getUserInventoryBase(this, UserInventoryBaseGetApiCallL)
        getUserInventoryMixer(this, UserInventoryMixerGetApiCallL)
        getUserPlaylist(this, GetUserPlaylist)
        getUserPlaylistMapping(this, GetUserPlaylistMapping)
        getUserFavourite(this, GetUserFavoritesApiCall)
        getUserCustomRecipeApicall(
            this, Constants.UserRecipeGetApiCall2
        )
        getVersion(this, Constants.FirstVersionApiCall)
        setTab(3)
        // getFirebaseResult()
    }

    override fun onDisconnection() {
        if (!isNetworkConnected(this)) {
            println("Barsys :::: I am here on disconnection::")
            showConnectDialog(this, 1)
        } else {/*finishAffinity()
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("fromLoginFlow", true)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)*/
            homeCalling()
        }
    }

    private fun setDeepLinks() {
        val contentType = intent.getStringExtra("contentType")
        val contentId = intent.getStringExtra("contentId")
        Log.e("deeplinkValue", "contentIdHome: " + contentId)
        Log.e("deeplinkValue", "contentTypeHome: " + contentType)
        if (!contentType.isNullOrEmpty()) {
            if (!contentId.isNullOrEmpty()) {
                when (contentType) {
                    "recipe" -> navigateToRecipe(contentId.toInt())
                    "mixlist" -> navigateToMixlist(contentId.toInt())
                    "blogs" -> navigateToBlogs(contentId.toInt())
                    "preference" -> navigateToPreference()
                    "bluetooth" -> navigateToBluetooth()
                    else -> {
                        // Handle unknown content type
                    }
                }
            } else {
                when (contentType) {
                    "preference" -> navigateToPreference()
                    "bluetooth" -> navigateToBluetooth()
                    else -> {
                        // Handle unknown content type
                    }
                }
            }
        }
    }

    private fun navigateToMixlist(id: Int) {
        val intent = Intent(this, MixListDetailsActivity::class.java)
        intent.putExtra("playListId", id)
        intent.putExtra("isFromMyMixList", false)
        startActivityForResult(intent, MoreOptionRequestCode)
    }

    private fun navigateToBlogs(id: Int) {
        val intent = Intent(this, BlogDetailsActivity::class.java)
        intent.putExtra("blogPostId", id)
        startActivityForResult(intent, MoreOptionRequestCode)
    }

    private fun navigateToPreference() {
        val intent = Intent(this, PreferenceActivity::class.java)
        startActivityForResult(intent, MoreOptionRequestCode)
    }

    private fun navigateToBluetooth() {
        openDialog()
    }

    private fun navigateToRecipe(id: Int) {
        val intent = Intent(this, RecipeActivity::class.java)
        intent.putExtra("recipeId", id)
        intent.putExtra("isCustom", false)
        startActivityForResult(intent, MoreOptionRequestCode)
    }

    private fun getIdFromUri(uri: Uri): Int? {
        // Extract the path segment after "recipe/"
        val pathSegments = uri.pathSegments
        val idSegment = pathSegments.lastOrNull { it.startsWith("id=") }
        // Extract the ID value if available
        return idSegment?.substringAfter("id=")?.toInt()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)
        initDrawer()
        viewPager = findViewById(R.id.viewPager)
        val homeView: View = findViewById(R.id.homeView)
        val createView: View = findViewById(R.id.createView)
        val exploreView: View = findViewById(R.id.exploreView)
        val myBarView: View = findViewById(R.id.myBarView)
        val moreView: View = findViewById(R.id.moreView)
        bottomView = findViewById(R.id.bottomView)
        progressLayout = findViewById(R.id.progressLayout)
        progressBar = findViewById(R.id.progressBar)
        iconIv = findViewById(R.id.iconIv)
        titleTv = findViewById(R.id.titleTv)
        subTitleTv = findViewById(R.id.subTitleTv)
        progressTextTv = findViewById(R.id.progressTextTv)
        mainLayout = findViewById(R.id.mainLayout)
        recipeModel = RecipeModel()
        errorDialog = ErrorDialog(this)
        partyModeDialog = PartyModeDialog(this, this)
        partyModeConnectionAlert = PartyModeConnectionAlert(this)
        partyModeCleanDialog =
            PartyModeCleanDialog(this, object : PartyModeCleanDialog.OpenPartyModelDialog {
                override fun openPartyModeDialogCallback() {
                    partyModeCleanDialog.hideDialog()
                    partyModeDialog.showDialog()
                }
            })
        mainLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.load_screen_bg))

        homeView.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }
            setTab(1)
        }
        createView.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            setTab(2)
        }
        exploreView.setOnClickListener {
            setTab(3)
        }
        myBarView.setOnClickListener {
            if (AppDatabase.getDatabase(this)?.recipeDao()?.getAllLimit(10)?.size == 0) {
                if (!Commons.isSuccessLogin(this)) {
                    Commons.showLoginAskingDialog(
                        this, object : Commons.Companion.LoginAskingDialogClickListener {
                            override fun onNextClicked() {

                            }

                            override fun onSkipClicked() {
                                callingCommonApis()
                            }
                        })
                    return@setOnClickListener
                } else {
                    if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                        return@setOnClickListener
                    }
                }
            }

            setTab(4)
        }
        moreView.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            if (whichDeviceSelect == -1) {
                clickOnBluetooth()
            } else {
                viewPager.setCurrentItem(4, false)
                setTab(5)
            }
        }

        imageView1 = homeView.findViewById(R.id.imageView)
        tabTextView1 = homeView.findViewById(R.id.tabTextView)

        imageView2 = createView.findViewById(R.id.imageView)
        tabTextView2 = createView.findViewById(R.id.tabTextView)

        imageView3 = exploreView.findViewById(R.id.imageView)
        tabTextView3 = exploreView.findViewById(R.id.tabTextView)

        imageView4 = myBarView.findViewById(R.id.imageView)
        tabTextView4 = myBarView.findViewById(R.id.tabTextView)

        imageView5 = moreView.findViewById(R.id.imageView)
        tabTextView5 = moreView.findViewById(R.id.tabTextView)

        tabTextView1.text = "Craft"
        tabTextView2.text = "Create"
        tabTextView3.text = "Explore"
//        tabTextView4.text = "MyBar"
        tabTextView4.text = "Search"/*tabTextView5.text = "Control Center"*/
        tabTextView5.text = "Devices"
    }

    private fun completion() {
        if (whichDeviceSelect == Constants.IS_BARSYS_COSTER || whichDeviceSelect == Constants.IS_BARSYS_360) {
            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            isSearchDialogCancel = false
        }
    }

    private fun initDrawer() {
        val helpImg = findViewById<ImageView>(R.id.helpImg)
        val helpRightArrow = findViewById<ImageView>(R.id.help_right_arrow)
        val infoImg = findViewById<ImageView>(R.id.infoImg)
        val settingsImg = findViewById<ImageView>(R.id.settingsImg)
        val privacyRightArrow = findViewById<ImageView>(R.id.privacy_right_arrow)
        val settingsRightArrow = findViewById<ImageView>(R.id.settings_right_arrow)
        val helpTv = findViewById<TextView>(R.id.helpTv)
        val privacyTv = findViewById<TextView>(R.id.privacyTv)
        val settingsTv = findViewById<TextView>(R.id.settingsTv)
        systemResetTv = findViewById<TextView>(R.id.systemResetTv)
        val helpDetailsLayout = findViewById<RelativeLayout>(R.id.helpDetailsLayout)
        val helpLayout = findViewById<RelativeLayout>(R.id.help_layout)
        val settingsDetailsLayout = findViewById<RelativeLayout>(R.id.settingsDetailsLayout)
        val privacyLegalLayout = findViewById<RelativeLayout>(R.id.privacy_legal_layout)
        val privacyDetailsLayout = findViewById<RelativeLayout>(R.id.privacyDetailsLayout)
        val aboutBarsysLayout = findViewById<RelativeLayout>(R.id.about_barsys_layout)
        val aboutBarsysDetailsLayout = findViewById<RelativeLayout>(R.id.aboutBarsysDetailsLayout)
        val barsysImg = findViewById<ImageView>(R.id.barsysImg)
        val rightArrowAbout = findViewById<ImageView>(R.id.right_arrow_about)
        val aboutBarsysTv = findViewById<TextView>(R.id.aboutBarsysTv)
        val preferenceTv = findViewById<TextView>(R.id.preferenceTv)
        val yourProfileTv = findViewById<TextView>(R.id.yourProfileTv)
        val userNameLayout = findViewById<RelativeLayout>(R.id.userNameLayout)
        val storeLayout = findViewById<LinearLayout>(R.id.store_layout)
        val logoutTv = findViewById<TextView>(R.id.logoutTv)
        val versionTv = findViewById<TextView>(R.id.version_tv)
        userNameTv = findViewById(R.id.userNameTv)
        profileImg = findViewById(R.id.profileImg)
        closeImg = findViewById(R.id.close_img)
        deviceIcon = findViewById(R.id.deviceIcon)
        bluetoothIv = findViewById(R.id.bluetoothIv)
        rightArrowDevice = findViewById(R.id.right_arrow_device)
        deviceLayout = findViewById(R.id.device_layout)
        myDrinkLayout = findViewById(R.id.my_drink_layout)
        settingsLayout = findViewById(R.id.settings_layout)
        mixlistLayout = findViewById(R.id.mixlist_layout)
        favoriteLayout = findViewById(R.id.favorite_layout)
        drawerLayout = findViewById(R.id.drawer_layout)
        stationCleanTv = findViewById(R.id.stationCleanTv)
        stationFlushTv = findViewById(R.id.stationFlushTv)
        deviceInfoTv = findViewById(R.id.deviceInfoTv)
        deviceTv = findViewById(R.id.deviceTv)
        myBarLayout = findViewById(R.id.myBarLayout)
        party_mode_layout = findViewById(R.id.party_mode_layout)
        ai_chatbot_layout = findViewById(R.id.ai_chatbot_layout)
        val privacy_policy_Tv = findViewById<TextView>(R.id.privacy_policy_Tv)
        val contactUsTv = findViewById<TextView>(R.id.contactUsTv)
        val FAQTv =
            findViewById<TextView>(R.id.FAQTv)/*val barsysGuidTv = findViewById<TextView>(R.id.barsysGuidTv)*/
        val terms_service_tv = findViewById<TextView>(R.id.terms_service_tv)
        val about_us_Tv = findViewById<TextView>(R.id.about_us_Tv)

        drawerLayout.addDrawerListener(this)

        closeImg.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
        }
        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "Unknown Version"
        }

        versionTv.text = "Version " + versionName

        if (!Commons.isSuccessLogin(this) || !LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
            logoutTv.visibility = View.GONE
        } else {
            logoutTv.visibility = View.VISIBLE
        }

        deviceInfoTv.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.disconnectble(this)
                drawerLayout.closeDrawer(GravityCompat.END)
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (!this.isDestroyed) {
                        whichDeviceSelect = -1
                        updateViewPagerForMyBar()
                    }
                }
            } else {
                showToast(resources.getString(R.string.str_please_connect_to_coaster))
            }
        }

        storeLayout.setOnClickListener {
            showToast("In Development")
        }
        stationCleanTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", true)
            startActivity(intent)
        }
        stationFlushTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", false)
            startActivity(intent)
        }
        myBarLayout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)

            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }
            val intent = Intent(this, MyBarActivity::class.java)
            startActivityForResult(intent, 111)
        }
        party_mode_layout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)

            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }
            if (mBindedService != null && mBindedService?.btConnect!!) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    partyModeDialog.showDialog()
                } else {
                    partyModeConnectionAlert.showDialog()
                }
            } else {
                partyModeConnectionAlert.showDialog()
            }
        }
        ai_chatbot_layout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, AIChatbotActivity::class.java)
            startActivity(intent)
        }

        privacy_policy_Tv.setOnClickListener {
            val intent = Intent(
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/privacy-policy")
            intent.putExtra("terms", "Privacy Policy")
            startActivity(intent)
        }

        terms_service_tv.setOnClickListener {
            val intent = Intent(
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/terms-of-service")
            intent.putExtra("terms", "Terms of Service")
            startActivity(intent)
        }

        about_us_Tv.setOnClickListener {
            val intent = Intent(
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/our-story")
            intent.putExtra("terms", "About Us")
            startActivity(intent)
        }

        FAQTv.setOnClickListener { v: View? ->
            val intent = Intent(
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/faqs")
            intent.putExtra("terms", "FAQs")
            startActivity(intent)
        }

        /*barsysGuidTv.setOnClickListener { v: View? ->
            drawerLayout.closeDrawer(GravityCompat.END)
            *//*val intent = Intent(this, BarsysGuideActivity::class.java)
            startActivity(intent)*//*
            *//*  val intent = Intent(this@HomeActivity, FlutterActivity::class.java)
              startActivity(intent)*//*
            val intent = FlutterActivity
                .withNewEngine()
                .initialRoute("device_onboarding_all")
                .build(this)
            startActivity(intent)
        }*/

        contactUsTv.setOnClickListener(View.OnClickListener { v: View? ->
            val intent = Intent(
                this, TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/contact-us")
            intent.putExtra("terms", "Contact Us")
            startActivity(intent)/* val emailIntent = Intent(
                 Intent.ACTION_SENDTO,
                 Uri.parse("mailto:" + "support@thebarsys.com")
             )
             emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Support")
             startActivity(Intent.createChooser(emailIntent, "Ask Support"))*/
        })
        if (!Commons.isSuccessLogin(this)) {
            userNameTv.text = "UserName"
            Glide.with(this).load(getDrawable(R.drawable.user_profile_drawer_img)).into(profileImg)
        } else {
            userNameTv.text = getPrefString(Constants.userName)
            val imageString = getPrefString(Constants.userDisplayImage)
            Glide.with(this).load(imageString)
                .placeholder(getDrawable(R.drawable.user_profile_drawer_img)).into(profileImg)
        }


        systemResetTv.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {
                val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
                builder.setMessage("Are you sure you want to reset system?").setCancelable(false)
                    .setPositiveButton("Yes") { dialog: DialogInterface, _: Int ->
                        dialog.cancel()

                        mBindedService!!.sendMessage("202")
                    }
                    .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
                val alert = builder.create()
                alert.show()
            } else {
                showToast(resources.getString(R.string.str_please_connect_to_coaster))
            }
        }

        logoutTv.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }
            drawerLayout.closeDrawer(GravityCompat.END)
            openLogOutDialog()
        }

        preferenceTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, PreferenceActivity::class.java)
            startActivityForResult(intent, MoreOptionRequestCode)
        }

        yourProfileTv.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, YourInfoActivity::class.java)
            startActivity(intent)
        }

        userNameLayout.setOnClickListener {
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, YourInfoActivity::class.java)
            startActivity(intent)
        }

        deviceLayout.setOnClickListener {
            if (deviceInfoTv.visibility == View.GONE && mBindedService != null && mBindedService!!.btConnect) {
                bluetoothIv.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                deviceIcon.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                rightArrowDevice.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                rightArrowDevice.rotation = 90f
                deviceTv.setTextColor(resources.getColor(R.color.like_color))
                deviceInfoTv.visibility = View.VISIBLE
                deviceIcon.visibility = View.VISIBLE
                systemResetTv.visibility = View.VISIBLE
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    stationFlushTv.visibility = View.VISIBLE
                    stationCleanTv.visibility = View.VISIBLE
                    deviceIcon.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_connected))
                }
            } else {
                if (!Commons.isSuccessLogin(this)) {
                    Commons.showLoginAskingDialog(this)
                    return@setOnClickListener
                } else {
                    if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                        return@setOnClickListener
                    }
                }

                deviceInfoTv.visibility = View.GONE
                //deviceIcon.visibility = View.GONE
                systemResetTv.visibility = View.GONE
                stationFlushTv.visibility = View.GONE
                stationCleanTv.visibility = View.GONE/* bluetoothIv.imageTintList =
                     ColorStateList.valueOf(resources.getColor(R.color.white))*/
                // deviceIcon.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
                /*rightArrowDevice.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))*/
                rightArrowDevice.rotation = 0f
                // deviceTv.setTextColor(resources.getColor(R.color.white))

                if (mBindedService != null && mBindedService!!.btConnect) {
                    mBindedService!!.disconnectble(this)
                } else {
                    drawerLayout.closeDrawer(GravityCompat.END)
                    openDialog()
                }

            }
        }

        helpLayout.setOnClickListener {
            if (helpDetailsLayout.visibility == View.GONE) {
                helpImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                helpRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                helpRightArrow.rotation = 180f
                helpTv.setTextColor(resources.getColor(R.color.like_color))
                helpDetailsLayout.visibility = View.VISIBLE
            } else {
                helpDetailsLayout.visibility = View.GONE
                helpImg!!.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
                helpRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                helpRightArrow.rotation = 0f
                helpTv.setTextColor(resources.getColor(R.color.white))
            }
        }

        settingsLayout.setOnClickListener {
            if (settingsDetailsLayout.visibility == View.GONE) {
                settingsImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                settingsRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                settingsRightArrow.rotation = 180f
                settingsTv.setTextColor(resources.getColor(R.color.like_color))
                settingsDetailsLayout.visibility = View.VISIBLE
            } else {
                settingsDetailsLayout.visibility = View.GONE
                settingsImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                settingsRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                settingsRightArrow.rotation = 0f
                settingsTv.setTextColor(resources.getColor(R.color.white))
            }
        }

        privacyLegalLayout.setOnClickListener {
            if (privacyDetailsLayout.visibility == View.GONE) {
                infoImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                privacyRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                privacyRightArrow.rotation = 180f
                privacyTv.setTextColor(resources.getColor(R.color.like_color))
                privacyDetailsLayout.visibility = View.VISIBLE
            } else {
                privacyDetailsLayout.visibility = View.GONE
                infoImg!!.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
                privacyRightArrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                privacyRightArrow.rotation = 0f
                privacyTv.setTextColor(resources.getColor(R.color.white))
            }
        }

        aboutBarsysLayout.setOnClickListener {
            if (aboutBarsysDetailsLayout.visibility == View.GONE) {
                barsysImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                rightArrowAbout!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                rightArrowAbout.rotation = 180f
                aboutBarsysTv.setTextColor(resources.getColor(R.color.like_color))
                aboutBarsysDetailsLayout.visibility = View.VISIBLE
            } else {
                aboutBarsysDetailsLayout.visibility = View.GONE
                barsysImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                rightArrowAbout!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                rightArrowAbout.rotation = 0f
                aboutBarsysTv.setTextColor(resources.getColor(R.color.white))
            }
        }

        myDrinkLayout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            val intent = Intent(this, MyDrinksActivity::class.java)
            startActivityForResult(intent, MoreOptionRequestCode)
        }

        mixlistLayout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)/*if (!Commons.isSuccessLogin(this)) {
                 Commons.showLoginAskingDialog(this)
                 return@setOnClickListener
             } else {
                 if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                     return@setOnClickListener
                 }
             }*/

            val intent = Intent(this, AllMixListActivity::class.java)
            startActivityForResult(intent, MoreOptionRequestCode)
        }

        favoriteLayout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            if (!Commons.isSuccessLogin(this)) {
                Commons.showLoginAskingDialog(this)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                    return@setOnClickListener
                }
            }

            val intent = Intent(this, MyFavoritesActivity::class.java)
            startActivityForResult(intent, MoreOptionRequestCode)
        }
    }

    fun openDialog() {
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
            whichDeviceSelect = -1
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()/*val isCoasterOnBoardOpen1 = getPrefBoolean(Constants.isCoasterOnBoardOpen)
             if (!isCoasterOnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_COSTER
                setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
                openFlutterCode("device_onboarding_only_coaster", this)
                return@setOnClickListener
            }*/
            activity = this
            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)
            whichDeviceSelect = Constants.IS_BARSYS_COSTER
            setOnResume()
            bluetoothClick()
            isSearchDialogCancel = false
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()/*val is360OnBoardOpen1 = getPrefBoolean(Constants.is360OnBoardOpen)
            if (!is360OnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_360
                setPrefBoolean(Constants.is360OnBoardOpen, true)
                openFlutterCode("device_onboarding_only_360", this)
                return@setOnClickListener
            }*/

            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            whichDeviceSelect = Constants.IS_BARSYS_360

            setOnResume()
            bluetoothClick()
            isSearchDialogCancel = false
            //openDialog2(HashMap())
        }
        dialog.show()
    }

    fun openBtScanDialogFor360(isFromPartyMode: Boolean) {
        HomeActivity.isFromPartyMode = isFromPartyMode
        activity = this
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)
        whichDeviceSelect = Constants.IS_BARSYS_360
        setOnResume()
        bluetoothClick()
        isSearchDialogCancel = false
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
    }*/

    private fun startTimer() {
        scheduledExecutor = Executors.newSingleThreadScheduledExecutor()
        scheduledExecutor?.scheduleAtFixedRate({
            // Run this on the background thread and update UI on the main thread
            runOnUiThread {
                // Update the UI
                iconIv.setImageResource(icons[currentIndex])
                titleTv.text = titleList[currentIndex]
                subTitleTv.text = subTitleList[currentIndex]

                // Move to the next index and loop back to the start if necessary
                currentIndex = (currentIndex + 1) % icons.size
            }
        }, 0, 5, TimeUnit.SECONDS)
    }

    private fun stopTimer() {
        if (scheduledExecutor != null) {
            scheduledExecutor?.shutdownNow()
        }
    }

    private fun autoConnect() {
        val deviceName = Config.getPrefStringDefValueNull(Constants.connectedDevice)
        deviceName?.let {
            activity = this
            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)
            setOnResume()
        }
    }

    override fun onResume() {
        super.onResume()
        Config.setPrefString(Constants.hostModePassCode, "")
        isFromPartyMode = false
        if (mBindedService != null && mBindedService!!.btConnect) {
            ConnectionReceiver.bindListener(this)
            updateBluetoothIcon()
            activity = this
            mBindedService!!.activity = this
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                imageView5.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.icon_device_360, null
                    )
                )
            } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                imageView5.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.icon_coaster, null
                    )
                )
            }
        } else {
            whichDeviceSelect = -1
            updateBluetoothIcon()
            imageView5.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.bluetooth_disable, null
                )
            )/*if (whichDeviceSelect != -1) {
                whichDeviceSelect = -1
                updateViewPagerForMyBar()
            }*/
        }
        val session = SessionHelper(this)
        if (session.isExpired()) {
            val userPN = getPrefString(phoneNumber)
            if (!userPN.isNullOrEmpty() && userPN.equals("0")) {
                loginApiCallv1(this, userPN, "loginV1")
            }
        }
        println("isScreenRedirection $isScreenRedirection")
        if (isScreenRedirection == "1") {
            isDeviceConnectRedirection = "0"
            isScreenRedirection = "0"
            navigateToCraftParent()
        }
        autoConnect()
    }

    fun clickOnBluetooth() {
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

    fun disconnectCoasterForPartyMode() {
        if (mBindedService != null && mBindedService!!.btConnect) {
            mBindedService!!.disconnectble(this)
        }
    }

    fun openDeviceConnectedDialog() {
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
        blurView.setupWith(rootView, RenderScriptBlur(this)).setBlurRadius(radius)
        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }
        disconnectTv.setOnClickListener {
            dialog.dismiss()
            if (mBindedService != null && mBindedService!!.btConnect) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (!this.isDestroyed) {
                        (activity as HomeActivity).updateViewPagerForControlCenter()
                        (activity as HomeActivity).updateViewPagerForMyBar()
                    }
                }
                mBindedService!!.disconnectble(this)
                UserNewEventService.deviceDisconnectedAnalyticsEvent(
                    context = this
                )
            }
        }

        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
            deviceTitle.text = "Barsys360"
        }
        deviceName.text = Interchange.name

        dialog.show()
    }

    fun verifyOldDeviceNameAPI(
        machineName: String,
        callback: (Boolean, String?) -> Unit      // (isSuccess, deviceName)
    ) {
        val accessToken = getPrefString(authToken) ?: return
        val apiService = ApiClient.client?.create(BarsysInterfaces::class.java) ?: return

        apiService.deviceNameVerifyServiceCall(
            "checkDeviceExistence",
            machineName,
            accessToken
        ).enqueue(object : Callback<OldDeviceNameModel> {
            override fun onResponse(
                call: Call<OldDeviceNameModel>,
                response: Response<OldDeviceNameModel>
            ) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        callback(true, body.old_device_name)   // SUCCESS
                    } else {
                        callback(false, null)                // FAIL
                    }
                } else {
                    callback(false, null)
                }
            }

            override fun onFailure(call: Call<OldDeviceNameModel>, t: Throwable) {
                callback(false, null)
            }
        })
    }

    fun changeDeviceNameDialog(connectDeviceName: String, oldDeviceName: String) {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        val binding = DialogWrongDeviceBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)


      /*  val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

          val decorView = window.decorView
          val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
          blurView.setupWith(rootView, RenderScriptBlur(this)).setBlurRadius(radius)
          blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
          blurView.clipToOutline = true
          blurView.setBlurRadius(20f)*/
        val name = connectDeviceName.trim().uppercase()
        binding.hitName.text = when {
            name.contains("BARSYS_360B") -> "BARSYS_360BN"
            name.contains("BARSYS360B") -> "BARSYS_360BN"
            name.contains("BASYS_360B") -> "BARSYS_360BN"
            name.contains("BASYS360B") -> "BARSYS_360BN"
            name.contains("BARSYS_360W") -> "BARSYS_360WN"
            name.contains("BARSYS360W") -> "BARSYS_360WN"
            name.contains("BASYS_360W") -> "BARSYS_360WN"
            name.contains("BASYS360W") -> "BARSYS_360WN"
            name.contains("BARSYS_CST2B") -> "BARSYS_CST2BN"
            name.contains("BARSYSCST2B") -> "BARSYS_CST2BN"
            name.contains("BASYS_CST2B") -> "BARSYS_CST2BN"
            name.contains("BASYSCST2B") -> "BARSYS_CST2BN"
            name.contains("BARSYS_CST2S") -> "BARSYS_CST2SN"
            name.contains("BARSYSCST2S") -> "BARSYS_CST2SN"
            name.contains("BASYSCST2S") -> "BARSYS_CST2SN"
            name.contains("BASYS_CST2S") -> "BARSYS_CST2SN"
            else -> "BARSYS_"
        }
        binding.lblCurrentDeviceName.text = connectDeviceName
        binding.closeImageView.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.disconnectble(this)
            }
            dialog.dismiss()
        }
        binding.deviceNameEt.filters = arrayOf(
            InputFilter.AllCaps(),       // Force uppercase
            InputFilter.LengthFilter(15) // Max 15 characters
        )

        var customDeviceName = ""
        binding.deviceNameEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Enable button only if text changed from defaultName
                binding.btnSave.isEnabled = s.toString() != customDeviceName
                binding.deviceNameEt.filters = arrayOf(InputFilter.AllCaps())
                if (s.toString().length >= 4){
                    binding.btnSave.isEnabled = true
                    binding.btnSave.alpha = 1.0f
                    binding.lblValidation.visibility = View.GONE
                } else{
                    binding.btnSave.isEnabled = false
                    binding.btnSave.alpha = 0.5f
                    binding.lblValidation.visibility = View.VISIBLE
                    binding.lblValidation.text = "Minimum 4 characters required"
                }
            }

            override fun afterTextChanged(s: Editable?) {
                binding.btnSave.text = "Verify"
            }
        })
        binding.btnSave.setOnClickListener {
            val defaultName = binding.hitName.text.toString().trim()
            val userSetName = binding.deviceNameEt.text.toString().trim()
            if (!userSetName.isEmpty()){
                customDeviceName = "$defaultName$userSetName"
                if (binding.btnSave.text.equals("Verify")) {
                    verifyDevice(customDeviceName, binding.lblValidation, binding.btnSave)
                } else {
                    confirmDeviceNameDialog(customDeviceName, connectDeviceName,dialog)
                }
            }
        }
        dialog.show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                } else {
                    showDialogForPermission()
                }
            }
        }
    }

    private fun showDialogForPermission() {
        val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
        builder.setMessage(resources.getString(R.string.str_the_notification_permission_needs_to_be_enabled_to_access_the_features_of_the_notification_please_enable_it))
            .setCancelable(false).setPositiveButton("Ok") { dialog: DialogInterface, _: Int ->
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }.setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
        val alert = builder.create()
        alert.show()
    }

    private fun openLogOutDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_log_out)

        val logOutTv = dialog.findViewById<TextView>(R.id.logOutTv)
        val noTv = dialog.findViewById<TextView>(R.id.noTv)

        logOutTv.setOnClickListener {
            dialog.dismiss()
            whichDeviceSelect = -1
            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.disconnectble(this)
            }

            Handler().postDelayed(Runnable {
                logout()
            }, 100)

        }

        noTv.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun dismissSearchDialog() {
        if (searchableDeviceDialog != null && searchableDeviceDialog!!.isShowing) {
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                isSearchDialogCancel = true
            }
            searchableDeviceDialog!!.dismiss()
        }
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
                isSearchDialogCancel = true
            }
        }
        backImageView.setOnClickListener {
            isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                countDownTimer = null
            }
            if (!(mBindedService != null && mBindedService!!.btConnect)) {
                whichDeviceSelect = -1
            }

            searchableDeviceDialog!!.dismiss()
            if (isFromPartyMode) {
                partyModeConnectionAlert.showDialog()
            } else {
                openDialog()
            }

        }

        closeImageView.setOnClickListener {
            isFromPartyMode = false
            isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
            }
            if (!(mBindedService != null && mBindedService!!.btConnect)) {
                whichDeviceSelect = -1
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
                        if (!isSearchWorking) {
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

    override fun onDestroy() {
        super.onDestroy()
        isFromHomeActivity = false
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }
    }

    private fun setViewPager() {
        viewPagerFragmentAdapter = ViewPagerAdapter(
            supportFragmentManager
        )
        viewPagerFragmentAdapter.addFragment(craftParentFragment)
        viewPagerFragmentAdapter.addFragment(createFragment)
        viewPagerFragmentAdapter.addFragment(exploreFragment)
        viewPagerFragmentAdapter.addFragment(searchFragment)
        viewPagerFragmentAdapter.addFragment(controlCenterFragment)
        viewPager.adapter = viewPagerFragmentAdapter
        viewPager.offscreenPageLimit = 5

        viewPager.isSaveFromParentEnabled = false

        viewPager.setCurrentItem(0, false)
    }

    fun setTab(whichTab: Int) {
        if (whichTab != 1 && Commons.isHostModeEnable()) {
            Config.openExitHostModeConfirmationDialog(this)
            return
        }
        imageView1.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.home_img, null
            )
        )
        imageView2.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.create_img, null
            )
        )
        imageView3.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.barsys_icon_explore, null
            )
        )
        imageView4.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.search_img2, null
            )
        )

        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            if (mBindedService != null && mBindedService!!.btConnect) {
                imageView5.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.icon_device_360, null
                    )
                )
            }
        }

        if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            if (mBindedService != null && mBindedService!!.btConnect) {
                imageView5.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.icon_coaster, null
                    )
                )
            }
        }

        if (whichDeviceSelect == -1) {
            imageView5.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.bluetooth_disable, null
                )
            )
        }

        tabTextView1.setTextColor(resources.getColor(R.color.white))
        tabTextView2.setTextColor(resources.getColor(R.color.white))
        tabTextView3.setTextColor(resources.getColor(R.color.white))
        tabTextView4.setTextColor(resources.getColor(R.color.white))
        tabTextView5.setTextColor(resources.getColor(R.color.white))

        imageView1.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView5.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))

        when (whichTab) {
            1 -> {
                isDeviceConnectRedirection = "1"
                isCraftScreenRedirection = ""
                val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

                if (currentFragment is CraftParentCoasterFragment) {
                    isCraftScreenVisible = true
                }

                viewPager.setCurrentItem(0, false)
                imageView1.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.home_img, null
                    )
                )
                imageView1.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
                tabTextView1.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            }

            2 -> {
                isCraftScreenRedirection = ""
                isDeviceConnectRedirection = "1"
                viewPager.setCurrentItem(1, false)
                imageView2.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.create_img_red, null
                    )
                )
                tabTextView2.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            }

            3 -> {
                isCraftScreenRedirection = ""
                isDeviceConnectRedirection = "1"
                viewPager.setCurrentItem(2, false)
                imageView3.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.barsys_icon_explore, null
                    )
                )
                imageView3.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
                tabTextView3.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            }

            4 -> {
                isCraftScreenRedirection = ""
                isDeviceConnectRedirection = "1"
                viewPager.setCurrentItem(3, false)/*val fragment = viewPagerFragmentAdapter.getCurrentFragment(2) as ExploreFragment
                fragment.setBluetoothIcon()*/
                imageView4.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources, R.drawable.search_img2, null
                    )
                )
                imageView4.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
                tabTextView4.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            }

            5 -> {
//                viewPager.setCurrentItem(4, false)
                isCraftScreenRedirection = ""
                isDeviceConnectRedirection = "1"
                imageView5.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
                tabTextView5.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            }
        }
    }

    fun updateViewPagerForStation() {
        runOnUiThread {
            try {
                val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

                if (currentFragment is CraftParentCoasterFragment) {
                    currentFragment.updateFragments()
                }
                //setTab(3)

//                tabTextView4.text = "Station"
            } catch (e: Exception) {
                Log.e("catchError", ": " + e.message)
            }
        }
    }

    fun saveDeviceName360(machineName: String) {
        Config.setPrefString(deviceName360, machineName)
        // Config.setPrefString(Constants.deviceName360, "Barsys_360abcde")
    }

    fun saveDeviceNameCoaster(machineName: String) {
        Config.setPrefString(deviceNameCoaster, machineName)
    }

    fun updateViewPagerForMyBar() {
        runOnUiThread {
            try {
                val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

                if (currentFragment is CraftParentCoasterFragment) {
                    currentFragment.updateFragments()
                }
                val currentFragment2 = viewPagerFragmentAdapter.getCurrentFragment(1)

                if (currentFragment2 is CreateFragment) {
                    currentFragment2.resetCreateScreen()
                }
                //setTab(3)

//                tabTextView4.text = "Search"
            } catch (e: Exception) {
                Log.e("catchError", ": " + e.message)
            }

        }

    }

    fun updateViewPagerForControlCenter() {
        runOnUiThread {
            try {
                if (viewPager.currentItem == 4) {
                    setTab(3)
                }

                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (mBindedService != null && mBindedService!!.btConnect) {
                        imageView5.setImageDrawable(
                            ResourcesCompat.getDrawable(
                                resources, R.drawable.icon_device_360, null
                            )
                        )
                    }
                }

                if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                    if (mBindedService != null && mBindedService!!.btConnect) {
                        imageView5.setImageDrawable(
                            ResourcesCompat.getDrawable(
                                resources, R.drawable.icon_coaster, null
                            )
                        )
                    }
                }

                if (whichDeviceSelect == -1) {
                    imageView5.setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources, R.drawable.bluetooth_disable, null
                        )
                    )
                }

                /*tabTextView5.text = "Control Center"*/
                tabTextView5.text = "Devices"
            } catch (e: Exception) {
                Log.e("catchError", ": " + e.message)
            }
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

        fun setFragment(position: Int, fragment: Fragment) {
            mFragmentList[position] = fragment
            notifyDataSetChanged()
        }


        override fun getPageTitle(position: Int): CharSequence? {
            return null
        }

        fun getCurrentFragment(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getItemPosition(`object`: Any): Int {
            return POSITION_NONE
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun success(jsonElement: JsonElement?, tag: String?) {
        println("HomeActivity=> $tag $jsonElement")
        if (tag.equals(Constants.GetBuParentIngredients, ignoreCase = true)) {
//            val jsonObject = jsonElement?.asJsonObject
            val buParentsIngredientList: ArrayList<BuParentIngredientsModel> =
                BuParentIngredientsModel.getAllBuParentIngredients(jsonElement!!)
            AppDatabase.getDatabase(this)!!.buParentIngredientDao().deleteAll()
            AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                .insertAll(buParentsIngredientList)
            AppDatabase.getDatabase(this)?.buParentIngredientDao()?.all
            incrementApiCall()
        }
        else if (tag.equals(Constants.FreeMixOrderCall, ignoreCase = true)) {
            val jsonObject = jsonElement?.asJsonObject
            Config.getJsonString(jsonObject, "msg")
            FreeMixerDialog(this).showdialog()
        }
        else if (tag.equals(GetExploreVideos, ignoreCase = true)) {
            println("GetExplore $jsonElement")
            val exploreVideoModels: ArrayList<ExploreVideoModel> =
                ExploreVideoModel.getAllExploreVideos(jsonElement!!)
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.insertAll(exploreVideoModels)
            incrementApiCall()
        }
        else if (tag.equals(GetBlogs, ignoreCase = true)) {
            val blogsModels: ArrayList<BlogsModel> = BlogsModel.getBlogs(jsonElement!!)
            AppDatabase.getDatabase(this)!!.blogsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.blogsDao()!!.insertAll(blogsModels)

            incrementApiCall()
        }
        else if (tag.equals(RecipeApiCall, ignoreCase = true)) {
            val recipeModels: ArrayList<RecipeModel> = RecipeModel().getAllRecipe(jsonElement!!)
            if (!recipeModels.isNullOrEmpty()) {
                Constants.normalizeRecipeModels(recipeModels)
            }
            AppDatabase.getDatabase(this)!!.recipeDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.recipeDao()!!.insertAll(recipeModels)

            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!.deleteAll()
            val ingre: ArrayList<CuratedIngredientsBaseModel> = ArrayList()
            for (i in recipeModels.indices) {
                ingre.addAll(recipeModels[i].curatedIngredientsBaseModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!.insertAll(ingre)

            AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()!!.deleteAll()
            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList<CuratedMixersBaseModel>()
            for (i in recipeModels.indices) {
                mixers.addAll(recipeModels[i].curatedMixersBaseModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()!!.insertAll(mixers)

            AppDatabase.getDatabase(this)!!.curatedIngredientsGarnishDao()!!.deleteAll()
            val garni: ArrayList<CuratedIngredientsGarnishModel> =
                ArrayList<CuratedIngredientsGarnishModel>()
            for (i in recipeModels.indices) {
                garni.addAll(recipeModels[i].curatedIngredientsGarnishModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsGarnishDao()!!.insertAll(garni)

            val recipeModelss: List<RecipeModel> = Config.getRecipes(
                this, AppDatabase.getDatabase(this)!!.recipeDao()!!.all
            )
            AppDatabase.getDatabase(this)!!.recipeDao()!!.update(recipeModelss)

            incrementApiCall()
        }
        else if (tag.equals(PlayListApiCall, ignoreCase = true)) {
            val playLists: ArrayList<PlayListsTable> = PlayListsTable.getPlayLists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.playlistDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.playlistDao()!!.insertAll(playLists)

            AppDatabase.getDatabase(this)!!.playListRecipeDao()!!.deleteAll()

            for (i in playLists.indices) {
                val ingredients: ArrayList<PlayListCategoryModel> =
                    ArrayList<PlayListCategoryModel>()
                for (k in 0 until playLists[i].recipes.size) {
                    val playListCategoryModel = PlayListCategoryModel()
                    playListCategoryModel.fkPlayList = playLists[i].playListId
                    playListCategoryModel.fkRecipeDisp = playLists[i].recipes[k]
                    ingredients.add(playListCategoryModel)
                }
                AppDatabase.getDatabase(this)!!.playListRecipeDao()!!.insertAll(ingredients)
            }

            incrementApiCall()
        }
        else if (tag.equals(UserMixlogists, ignoreCase = true)) {
            val mixologistModels: ArrayList<MixologistModel> =
                MixologistModel.getMixologists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.insertAll(mixologistModels)

            incrementApiCall()
        }
        else if (tag.equals(getBarsData, ignoreCase = true)) {
            val barsList: ArrayList<BarsModel> = BarsModel.getBarsList(jsonElement!!)
            AppDatabase.getDatabase(this)!!.barsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.barsDao()!!.insertAll(barsList)

            incrementApiCall()
        }
        else if (tag.equals(IngredientsBrandCall, ignoreCase = true)) {
            val ingredients: ArrayList<IngredientsBrand> = getIngredientsBrand(jsonElement!!)
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.insertAll(ingredients)

            incrementApiCall()
        }
        else if (tag.equals(IngredientMixerApiCall, ignoreCase = true)) {
            val mixers: java.util.ArrayList<MixersTable> = MixersTable.getMixers(jsonElement)
            AppDatabase.getDatabase(this)?.mixersDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.mixersDao()?.insertAll(mixers)
            incrementApiCall()
        }
        else if (tag.equals(IngredientsApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<IngredientsTable> =
                IngredientsTable.getIngredients(jsonElement)
            AppDatabase.getDatabase(this)?.ingredientsDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.ingredientsDao()?.insertAll(ingredients)
            incrementApiCall()
        }
        else if (tag.equals(IngredientsBrandCall, ignoreCase = true)) {
            val ingredients = getIngredientsBrand(jsonElement!!)
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.insertAll(ingredients)
            incrementApiCall()
        }
        else if (tag.equals(SearchMappingApiCall, ignoreCase = true)) {
            val searchMapping: java.util.ArrayList<SearchMappingModel> =
                getSearchMapping(jsonElement)
            AppDatabase.getDatabase(this)!!.searchMappingDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.searchMappingDao()!!.insertAll(searchMapping)
            incrementApiCall()
        }
        else if (tag.equals(GarnishApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<GarnishTable> = getAllGarnish(jsonElement)
            AppDatabase.getDatabase(this)!!.garnishDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.garnishDao()!!.insertAll(ingredients)
            incrementApiCall()
        }
        else if (tag.equals(GlassApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<GlassModel> = GlassModel.getAllGlass(jsonElement)
            AppDatabase.getDatabase(this)?.glassDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.glassDao()?.insertAll(ingredients)
            incrementApiCall()
        }
        else if (tag.equals(IceApiCall, ignoreCase = true)) {
            val iceModels: java.util.ArrayList<IceModel> = IceModel.getAllIce(jsonElement)
            AppDatabase.getDatabase(this)?.iceDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.iceDao()?.insertAll(iceModels)
            incrementApiCall()
        }
        else if (tag.equals(UserInventoryBaseGetApiCallL, ignoreCase = true)) {
            val userFavoritesModels: java.util.ArrayList<UserInventoryBaseModel> =
                UserInventoryBaseModel.getAllBaseInventory(jsonElement)
            AppDatabase.getDatabase(this)!!.userInventoryBaseDao().deleteAll()
            AppDatabase.getDatabase(this)!!.userInventoryBaseDao().insertAll(userFavoritesModels)
            incrementApiCall()
        }
        else if (tag.equals(UserInventoryMixerGetApiCallL, ignoreCase = true)) {
            val userFavoritesModels: java.util.ArrayList<UserInventoryMixerModel> =
                UserInventoryMixerModel.getAllMixerInventory(jsonElement)
            AppDatabase.getDatabase(this)!!.userInventoryMixerDao().deleteAll()
            AppDatabase.getDatabase(this)!!.userInventoryMixerDao().insertAll(userFavoritesModels)
            incrementApiCall()
        }
        else if (tag.equals(GetUserPlaylistMapping, ignoreCase = true)) {
            val userPlayListRecipess: java.util.ArrayList<UserPlayListRecipes> =
                UserPlayListRecipes.getAllRecipes(jsonElement)
            AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao().deleteAll()
            AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao().insertAll(userPlayListRecipess)
            incrementApiCall()
        }
        else if (tag.equals(GetUserFavoritesApiCall, ignoreCase = true)) {
            val userFavoritesModels: java.util.ArrayList<UserFavoritesModel> =
                UserFavoritesModel.getUserFavorite(jsonElement)
            AppDatabase.getDatabase(this)!!.favRecipeDao().deleteAll()
            AppDatabase.getDatabase(this)!!.favRecipeDao().insertAll(userFavoritesModels)
            incrementApiCall()
        }
        else if (tag.equals(GetUserPlaylist, ignoreCase = true)) {
            val userPlayListsTables: List<UserPlayListsTable> =
                UserPlayListsTable.getPlayListArray(jsonElement)
            AppDatabase.getDatabase(this)!!.userPlaylistDao().deleteAll()
            AppDatabase.getDatabase(this)!!.userPlaylistDao().insertAll(userPlayListsTables)
            incrementApiCall()
        }
        else if (tag.equals(DeleteUserInventoryMixerGetApiCall, ignoreCase = true)) {
            showToast(resources.getString(R.string.str_mixer_ingredient_removed))
        }
        else if (tag.equals(Constants.DeleteUserInventoryBaseGetApiCall, ignoreCase = true)) {
            showToast(resources.getString(R.string.str_liquor_ingredient_removed))
        }
        else if (tag.equals(Constants.UserRecipeGetApiCall2, ignoreCase = true)) {
            var recipeModels: java.util.ArrayList<UserRecipeModel> =
                UserRecipeModel().getAllUserRecipe(jsonElement!!)
            AppDatabase.getDatabase(this)?.userRecipeDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.userRecipeDao()?.insertAll(recipeModels)
            val ingre: java.util.ArrayList<UserCuratedIngredientsBaseModel> =
                java.util.ArrayList<UserCuratedIngredientsBaseModel>()
            for (i in recipeModels.indices) {
                for (k in 0 until recipeModels[i].userCuratedIngredientsBaseModels.size) {
                    recipeModels[i].userCuratedIngredientsBaseModels.get(k).name =
                        AppDatabase.getDatabase(this)?.ingredientsDao()?.getName(
                            recipeModels[i].userCuratedIngredientsBaseModels.get(k).fkIngredientBase
                        )
                }
                ingre.addAll(recipeModels[i].userCuratedIngredientsBaseModels)
            }
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.insertAll(ingre)
            val mixers: java.util.ArrayList<UserCuratedMixersBaseModel> =
                java.util.ArrayList<UserCuratedMixersBaseModel>()
            for (i in recipeModels.indices) {
                for (k in 0 until recipeModels[i].userCuratedMixersBaseModels.size) {
                    recipeModels[i].userCuratedMixersBaseModels.get(k).name =
                        AppDatabase.getDatabase(this)?.mixersDao()?.getName(
                            recipeModels[i].userCuratedMixersBaseModels.get(k).fkIngredientMixer
                        )
                }
                mixers.addAll(recipeModels[i].userCuratedMixersBaseModels)
            }
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.insertAll(mixers)
            val garni: java.util.ArrayList<UserCuratedIngredientsGarnishModel> =
                java.util.ArrayList<UserCuratedIngredientsGarnishModel>()
            for (i in recipeModels.indices) {
                garni.addAll(recipeModels[i].userCuratedIngredientsGarnishModels)
            }
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.insertAll(garni)
            val userId: Int = getPrefInt(userId)
            val recipeModelss: List<UserRecipeModel> = Config.getUserRecipes(
                this, AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!
            )
            AppDatabase.getDatabase(this)?.userRecipeDao()?.update(recipeModelss)
            incrementApiCall()
        }
        /*else if (tag.equals(Constants.PostStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!.insert(stationModel!!)
            showToast(resources.getString(R.string.str_station_add_successfully))
            upDateCreateScreenForStation()
        } else if (tag.equals(Constants.PutStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!.update(
                stationModel!!.station_name!!, stationModel.ingredient,
                stationModel.quentity, stationModel.type!!
            )
            if (!overQtyStationUpdated) {
                showToast(resources.getString(R.string.str_station_update_successfully))
            }
            upDateCreateScreenForStation()
            Handler().postDelayed(Runnable {
                overQtyStationUpdated = false
            }, 2000)

        } else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            val stationModel = StationModel().getAllStations(jsonElement!!)
            Log.e("TAG", "success: Get data on Home Station screen 4")

            if (stationModel!!.isNotEmpty()) {
                if (validatestatedata(stationModel!!, this)) {
                    val convertedList = stationModel.map { station ->
                        convertIfAlphabetical(station)
                    } as ArrayList<StationModel>

                    if (convertedList.isNotEmpty()) {
                        AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                        AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(convertedList!!)
                    }
                }

            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            }
            upDateCreateScreenForStation()
            upDateStationScreen()
        } else if (tag.equals(Constants.DeleteStations, ignoreCase = true)) {
            showToast(resources.getString(R.string.str_station_delete_successfully))
            upDateCreateScreenForStation()
        }*/
        else if (tag.equals(Constants.PostStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!
                .insert(stationModel!!)/*showToast(resources.getString(R.string.str_station_add_successfully))*/
            callGetStationsApi()
            upDateCreateScreenForStation()
        }
        else if (tag.equals(Constants.PutStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!.update(
                stationModel!!.station_name!!,
                stationModel.ingredient,
                stationModel.quentity,
                stationModel.type!!
            )
            if (!overQtyStationUpdated) {/*showToast(resources.getString(R.string.str_station_update_successfully))*/
            }
            callGetStationsApi()

            upDateCreateScreenForStation()
            Handler().postDelayed(Runnable {
                overQtyStationUpdated = false
            }, 2000)
        }
        else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            val stationModel = StationModel().getAllStations(jsonElement!!)
            if (stationModel.isNotEmpty()) {
                if (validatestatedata(stationModel, this)) {
                    val convertedList = stationModel.map { station ->
                        convertIfAlphabetical(station)
                    } as ArrayList<StationModel>

                    if (convertedList.isNotEmpty()) {
                        AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                        AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(convertedList)
                    }
                }
            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            }
            upDateStationScreen()
            upDateCreateScreenForStation()
            if (isFromPartyMode && whichDeviceSelect == Constants.IS_BARSYS_360) {
                partyModeConnectionAlert.hideDialog()
                partyModeDialog.showDialog()
            }
        }
        else if (tag.equals(
                Constants.DeleteStations,
                ignoreCase = true
            )) {/*showToast(resources.getString(R.string.str_station_delete_successfully))*/
            callGetStationsApi()
            upDateCreateScreenForStation()
        }
        else if (tag.equals(Constants.FirstVersionApiCall, ignoreCase = true)) {
            val versionList = VersionModel().getVersionList(jsonElement!!)

            if (!versionList.isNullOrEmpty()) {
                firstVersionInsert(versionList)
            }

            incrementApiCall()

        }
        else if (tag.equals("loginV1", ignoreCase = true)) {


            if (LoginFlowDialogs.isFromLogin) {
                val userModelUpdate = UserModelUpdate().getUser(jsonElement!!)
                if (userModelUpdate != null) {
                    Log.d("UserModel", userModelUpdate.username.toString())
                    Log.e("UserModel", "UserModel==${Gson().toJson(userModelUpdate)}")
                    if (!userModelUpdate.isPreferenceQuestionAnswer.isNullOrEmpty()) {
                        userModelUpdate.isPreferenceQuestionAnswer!!.forEach { preferenceQuestionAnswer ->
                            if (preferenceQuestionAnswer.question!!.contains("3 categories")) {
                                preferenceQuestionAnswer.answerlist?.let { answerList ->
                                    if (answerList.isNotEmpty()) {
                                        answerList.forEach { preferenceAnswer ->
                                            val title = preferenceAnswer.title
                                            if (!title.isNullOrEmpty()) {
                                                answerOptionList.add(title)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    println("selectedAnswerOptionList $answerOptionList")
                    if (answerOptionList.isNotEmpty()) {
                        preferencesCustomEvent(answerOptionList)
                    }
                }
                parseLoginSignup(
                    jsonElement, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
                )
            } else {
                LoginFlowDialogs.signUpDialog(this)
                Toast.makeText(
                    this,
                    resources.getString(R.string.error_msg_number_registerd),
                    Toast.LENGTH_LONG
                ).show()
            }


        }
        else if (tag.equals("verifyPhone", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                LoginFlowDialogs.confirmCodeDialog(
                    this, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
                )
                val properties = PropertiesEvent(
                    phoneNumber = LoginFlowDialogs.phoneString
                )
                if (LoginFlowDialogs.isFromLogin) {
                    UserNewEventService.resendOTPAnalyticsEvent(context = this, properties!!.toString())
                }else{
                    UserNewEventService.signupResendOTPAnalyticsEvent(context = this, properties!!.toString())
                }
            }
        }
        else if (tag.equals("verifyPhoneAcc", ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                LoginFlowDialogs.confirmCodeDialog(
                    this, LoginFlowDialogs.isFromLogin, LoginFlowDialogs.phoneString
                )
            }
        }
        else if (tag.equals("signupOtp", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                Config.setPrefBoolean(Constants.codeVerified, true)
                LoginFlowDialogs.cancelCountDownTimer()

                if (LoginFlowDialogs.isFromLogin) { UserNewEventService.loginSuccessfulAnalyticsEventWithPhone(context = this,
                    LoginFlowDialogs.phoneString
                )
                }
                if (LoginFlowDialogs.isFromLogin) {
                    if (LoginFlowDialogs.checkAllDataUpdated(this)) {
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.putExtra("fromLoginFlow", true)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finishAffinity()
                    }
                } else {
                    val userModel = UserModel("", "", "", 0, 0)
                    userModel.phone_number = LoginFlowDialogs.phoneString
                    Gson().toJson(userModel)
                    signUpCallv1(this, userModel, "signupApiCall")
                }
            } else {
                if (LoginFlowDialogs.isFromLogin) {
                    UserNewEventService.loginFailAnalyticsEvent(context = this)
                }else{
                    UserNewEventService.signupFailAnalyticsEvent(context = this)
                }
                showToast(resources.getString(R.string.str_please_enter_valid_otp))
            }
        }
        else if (tag.equals("signupApiCall", ignoreCase = true)) {
            parseLoginSignup(jsonElement, false, "")
            showToast(resources.getString(R.string.str_mobile_number_is_registered))
        }
        else if (tag.equals("updateUser", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefLong(Constants.userDob, userModelUpdate!!.dateOfBirth)
            showToast(resources.getString(R.string.str_dob_is_registered))
            LoginFlowDialogs.enterNameDialog(this)
        }
        else if (tag.equals("updateUserForName", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefString(Constants.userName, userModelUpdate!!.username)
            showToast(resources.getString(R.string.str_user_name_is_registered))

            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            if (!preferenceOne) {
                getPreferenceQuestions(this, "0", Constants.GetPreferenceQuestion)
            } else {
                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("fromLoginFlow", true)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finishAffinity()
            }
        }
        else if (tag.equals(Constants.GetPreferenceQuestion, ignoreCase = true)) {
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
        }
        else if (tag.equals(Constants.AddPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceDialog != null && !LoginFlowDialogs.preferenceDialog!!.isShowing) {
                    getPreferenceQuestions(
                        this, "1", Constants.GetLastPreferenceQuestion
                    )
                }
            }, 50)

        }
        else if (tag.equals(Constants.GetLastPreferenceQuestion, true)) {
            val preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                LoginFlowDialogs.enterPreferenceTwoDialog(this, preferenceQuestionList)
            } else {
                showToast("No Data Found")
            }
        }
        else if (tag.equals(Constants.AddLastPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Config.setPrefBoolean(Constants.preferenceTwo, true)
            UserNewEventService.signupSuccessfulAnalyticsEvent(context = this)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceTwoDialog != null && !LoginFlowDialogs.preferenceTwoDialog!!.isShowing) {
                    showToast(resources.getString(R.string.str_preferences_are_registered))

                    val intent = Intent(this, HomeActivity::class.java)
                    intent.putExtra("fromLoginFlow", true)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finishAffinity()
                }
            }, 50)
        }
        else if (tag.equals(CheckCoasterConnection, true)) {
            println("CheckCoasterConnection $jsonElement")
            deviceConnected = jsonElement.toString()
            getExploreCoasterVideos(this, GetExploreCoasterVideos)

        }
        else if (tag.equals(GetExploreCoasterVideos, true)) {
            println("GetExploreCoasterVideos $jsonElement")
            val exploreVideoModels: ArrayList<ExploreVideoCoaster> =
                ExploreVideoCoaster.getAllExploreVideos(jsonElement!!)
            exploreFragment.exploreVideoCoaster = exploreVideoModels
            isIngredients = ""
            setLogic(deviceConnected)

        }
        else if (tag.equals(CheckBarsys360Connection, true)) {
            println("CheckBarsys360Connection $jsonElement")
            deviceConnected = jsonElement.toString()
            isIngredients = ""
            setBarsys360Logic(deviceConnected)
        }
    }

    private fun callGetStationsApi() {
        Handler(Looper.getMainLooper()).postDelayed({
            (activity as BaseActivity).getStationsWithDeviceName(
                this, Constants.GetStations
            )
        }, 1000)
    }

    override fun error(error: String?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (LoginFlowDialogs.isFromLogin) {/*LoginFlowDialogs.loginDialog(this)*/
                Commons.showMessage(this, error)
            } else {
                verifyphonenumberv1(this, LoginFlowDialogs.phoneString, "verifyPhone")
            }
        }

    }


    private fun firstVersionInsert(versionModels: ArrayList<VersionModel>) {
        for (versionModel in versionModels) {
            when {
                versionModel.settingKey.equals(ingredientBase, ignoreCase = true) -> {
                    Config.setPrefString(ingredientBaseVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(ingredientBrand, ignoreCase = true) -> {
                    Config.setPrefString(ingredientBrandVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(garnish, ignoreCase = true) -> {
                    Config.setPrefString(garnishVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(glass, ignoreCase = true) -> {
                    Config.setPrefString(glassVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(curatedRecipe, ignoreCase = true) -> {
                    Config.setPrefString(curatedRecipeVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(ingredientsMixer, ignoreCase = true) -> {
                    Config.setPrefString(ingredientMixerVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(playlist, ignoreCase = true) -> {
                    Config.setPrefString(mixlistVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(bars, ignoreCase = true) -> {
                    Config.setPrefString(barsVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(mixologist, ignoreCase = true) -> {
                    Config.setPrefString(mixologistVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(blogs, ignoreCase = true) -> {
                    Config.setPrefString(blogsVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(ice, ignoreCase = true) -> {
                    Config.setPrefString(iceVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(parentIngredient, ignoreCase = true) -> {
                    Config.setPrefString(parentIngredientVersion, versionModel.settingVersion)
                }

                versionModel.settingKey.equals(videos, ignoreCase = true) -> {
                    Config.setPrefString(videosVersion, versionModel.settingVersion)
                }
            }
        }
    }

    private fun incrementApiCall() {
        apiCount += 1
        if (!isApiFailed) {
            oldCount = (apiCount.toDouble() / versionCount.toDouble() * 100).toInt()
        }
        println("Barsys::::::: checking api failed::::: $isApiFailed, $apiCount, ${progressBar.progress}")
        val progress =
            if (!isApiFailed) (apiCount.toDouble() / versionCount.toDouble() * 100).toInt() else oldCount
        Handler(Looper.getMainLooper()).post {
            progressBar.progress = progress
        }
        setTextBasedOnProgress(progress)

        if (isFromOpen && apiCount == versionCount) {
            isFromOpen = false
            if (!isDestroyed) {
                setViewPager()
                setTab(3)
                setDeepLinks()
                setNamedUserAttributes()

                if (isFromDeepLinks) {
                    isFromDeepLinks = false
                    checkForDeepLink(deepLinkStr)
                }
            }
            if (progressLayout.visibility == View.VISIBLE) {/* dismissCustomProgress(fileProgressDialog, this@HomeActivity)
                 Handler(Looper.getMainLooper()).postDelayed({
                     fileProgressDialog = null
                 }, 100)*/
                if (!isApiFailed) {
                    progressLayout.visibility = View.GONE
                    bottomView.visibility = View.VISIBLE
                    viewPager.visibility = View.VISIBLE
                    stopTimer()
                }

                /*val intent = Intent(this, BarsysGuideActivity::class.java)
                startActivity(intent)*//*val isOnBoardingOpen = getPrefBoolean("isOnBoardingOpen")
                if (!isOnBoardingOpen) {
                    setPrefBoolean("isOnBoardingOpen", true)
                    val intent = FlutterActivity
                        .withNewEngine()
                        .initialRoute("barsys_app_tutorial")
                        .build(this)
                    startActivity(intent)
                }*/

                /*  val intent = Intent(this@HomeActivity, FlutterActivity::class.java)
                  startActivity(intent)*/
            } else {
                if (!isDestroyed && !isFinishing && myProgressDialog != null && myProgressDialog!!.isShowing) {
                    myProgressDialog!!.dismiss()
                }
            }
        }
    }

    private fun setTextBasedOnProgress(progress: Int) {
        progressTextTv.text = when (progress) {
            in 0..9 -> "Gathering cocktail information…"
            in 10..19 -> "Mixing up the magic…"
            in 20..29 -> "Preparing your perfect pour…"
            in 30..39 -> "Shaking things up…"
            in 40..49 -> "Adding the final touches…"
            in 50..59 -> "Sourcing the finest ingredients…"
            in 60..69 -> "Almost ready to serve…"
            in 70..84 -> "Finalizing your experience…"
            else -> "Just a few more drops…"
        }
    }

    override fun onDrawerSlide(drawerView: View, slideOffset: Float) {

    }

    override fun onDrawerOpened(drawerView: View) {
        if (!Commons.isSuccessLogin(this)) {
            userNameTv.text = "UserName"
            Glide.with(this).load(getDrawable(R.drawable.user_profile_drawer_img)).into(profileImg)
        } else {
            userNameTv.text = getPrefString(Constants.userName)
            val imageString = getPrefString(Constants.userDisplayImage)
            Glide.with(this).load(imageString)
                .placeholder(getDrawable(R.drawable.user_profile_drawer_img)).into(profileImg)
        }
        setDeviceUi()
        // ExploreFragment().pauseVideo()
    }

    private fun setDeviceUi() {
        if (/*deviceInfoTv.visibility == View.GONE &&*/ mBindedService != null && mBindedService!!.btConnect) {
            bluetoothIv.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))
            deviceIcon.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))
            rightArrowDevice.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))
            //  rightArrowDevice.rotation = 90f
            deviceTv.setTextColor(resources.getColor(R.color.like_color))
            deviceIcon.visibility = View.VISIBLE/*deviceInfoTv.visibility = View.VISIBLE
             deviceIcon.visibility = View.VISIBLE
             systemResetTv.visibility = View.VISIBLE*/
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                deviceIcon.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_connected))
                myBarLayout.visibility = View.VISIBLE
            } else {
                myBarLayout.visibility = View.GONE
            }
        } else {
            deviceInfoTv.visibility = View.GONE
            deviceIcon.visibility = View.GONE
            systemResetTv.visibility = View.GONE
            stationFlushTv.visibility = View.GONE
            stationCleanTv.visibility = View.GONE
            myBarLayout.visibility = View.GONE
            deviceIcon.setImageDrawable(resources.getDrawable(R.drawable.device_connected_img))
            bluetoothIv.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
            deviceIcon.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
            rightArrowDevice.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            rightArrowDevice.rotation = 0f
            deviceTv.setTextColor(resources.getColor(R.color.white))
        }
    }

    override fun onDrawerClosed(drawerView: View) {
        //ExploreFragment().playAgainVideo()
    }

    override fun onDrawerStateChanged(newState: Int) {
        if (progressLayout.visibility == View.VISIBLE) {
            drawerLayout.closeDrawers()
        }
    }

    fun callDrawerMethod() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END)
        } else {
            drawerLayout.openDrawer(GravityCompat.END)
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun onConnectionChanged(state: Boolean) {
        if (state) {
            (activity as BaseActivity).getStationsWithDeviceName(
                this, Constants.GetStations
            )
            updateBluetoothIcon()
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                Config.callAddActivity(
                    this@HomeActivity, Act.connected360.value, getPrefString(deviceName360)
                )
                checkBarsys360DeviceConnected(getPrefString(deviceName360).toString())
                exploreFragment.onlyStarterKitAndProductsVisible()
            } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                checkDeviceConnected(bleManager?.bluetoothDevice?.name.toString())
                Config.callAddActivity(
                    this@HomeActivity, Act.connectedCoaster.value, getPrefString(deviceNameCoaster)
                )
            }
        } else {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                Config.callAddActivity(
                    this@HomeActivity, Act.disconnect360.value, getPrefString(deviceName360)
                )
                Toast.makeText(
                    activity, Html.fromHtml(
                        "<font color='#FF8F7B'><b>" + activity!!.resources.getString(
                            R.string.str_disconnected_from_barsys360
                        ) + "</b></font>"
                    ), Toast.LENGTH_SHORT
                ).show()
            } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                Config.callAddActivity(
                    this@HomeActivity, Act.disconnectCoaster.value, getPrefString(deviceNameCoaster)
                )
                Toast.makeText(
                    activity, Html.fromHtml(
                        "<font color='#FF8F7B'><b>" + activity!!.resources.getString(
                            R.string.str_disconnected_from_coaster
                        ) + "</b></font>"
                    ), Toast.LENGTH_SHORT
                ).show()
            }
            if (!isDestroyed) {
                updateViewPagerForMyBar()
                if (viewPager.currentItem == 4) {
                    setTab(3)
                } else {
                    updateViewPagerForControlCenter()
                }
            }
            bleManager = null
            mBindedService = null
            whichDeviceSelect = -1
            isFromPartyMode = false
            updateBluetoothIcon()
            partyModeDialog.hideDialog()
            partyModeConnectionAlert.hideDialog()

            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                deviceInfoTv.visibility = View.GONE
                deviceIcon.visibility = View.GONE
                systemResetTv.visibility = View.GONE
                stationFlushTv.visibility = View.GONE
                stationCleanTv.visibility = View.GONE
                myBarLayout.visibility = View.GONE
                deviceIcon.setImageDrawable(resources.getDrawable(R.drawable.device_connected_img))
                bluetoothIv.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                deviceIcon.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
                rightArrowDevice.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                rightArrowDevice.rotation = 0f
                deviceTv.setTextColor(resources.getColor(R.color.white))
            }
            exploreFragment.showAll()
        }
        exploreFragment.onResume()
        exploreFragment.setCocktailsStarterKit()
        Log.e("checkDeviceConnection", "state: " + state)
        Log.e("checkDeviceConnection", "whichDeviceSelect: " + whichDeviceSelect)
    }

    private fun openPartyModeMixlists() {
        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            if (isFromPartyMode) {
                val bundle = Bundle()
                bundle.putBoolean(Constants.fromPartyMode, true)
                Config.startNewActivity(this, PartyModeChooseMixlist::class.java, bundle)
            }
        }
    }

    /*  private fun getFirebaseResult() {
          FirebaseDynamicLinks.getInstance().getDynamicLink(intent)
              .addOnSuccessListener(this) { pendingDynamicLinkData ->
                  var deepLink: Uri?
                  if (pendingDynamicLinkData != null) {
                      deepLink = pendingDynamicLinkData.link

                      if (deepLink == null) {
                          return@addOnSuccessListener
                      }

                      if (deepLink.toString().contains("recipeId=")) {
                          val uri = Uri.parse(deepLink.toString())
                          val recipeId = uri.getQueryParameter("recipeId")
                          val recipeType = uri.getQueryParameter("recipeType")
                          val mixologistId = uri.getQueryParameter("mixologistId")


                          if (recipeId?.toInt() != 0) {
                              val intent = Intent(this, RecipeActivity::class.java)
                              intent.putExtra("recipeId", recipeId?.toInt())
                              if (recipeType?.toInt() != 0) {
                                  intent.putExtra("isCustom", true)
                              }
                              startActivityForResult(intent, MoreOptionRequestCode)
                          }
                      } else if (deepLink.toString().contains("mixlist=")) {
                          val mixlist = deepLink.toString().split("mixlist=", limit = 2)[1]

                          val intent = Intent(this, MixListDetailsActivity::class.java)
                          intent.putExtra("playListId", mixlist.toInt())
                          intent.putExtra("isFromMyMixList", false)
                          startActivityForResult(intent, MoreOptionRequestCode)
                      } else if (deepLink.toString().contains("blogId=")) {
                          val blogId = deepLink.toString().split("blogId=", limit = 2)[1]

                          val intent = Intent(this, BlogDetailsActivity::class.java)
                          intent.putExtra("blogPostId", blogId.toInt())
                          startActivityForResult(intent, MoreOptionRequestCode)
                      } else if (deepLink.toString().contains("recipe?recipeId=")) {
                          val arr = deepLink.toString().split("recipeId=", limit = 2)
                          val s = arr[1]

                          val aarr = s.split("&recipeType=", limit = 2)
                          val recipeId = aarr[0]
                          val recip = aarr[1]

                          val rr = recip.split("&mixologistId=", limit = 2)
                          val recipeType = rr[0]
                          val mid = rr[1]

                          if (recipeType.equals("0", ignoreCase = true)) {
                              val recipeModel = RecipeModel()
                              recipeModel.id = recipeId.toInt()

                              val intent = Intent(this, RecipeActivity::class.java)
                              intent.putExtra("recipeId", recipeModel.id)
                              startActivityForResult(intent, MoreOptionRequestCode)
                          } else {
                              val recipeModel = UserRecipeModel()
                              recipeModel.id = recipeId.toInt()

                              if (!mid.equals("0", ignoreCase = true)) {
                                  recipeModel.byMixologist = 1
                                  recipeModel.fkUserId = mid.toInt()

                                  val intent =
                                      Intent(this, RecipeActivity::class.java)
                                  intent.putExtra("recipeId", recipeModel.id)
                                  intent.putExtra("isCustom", true)
                                  intent.putExtra("isMixoLogist", true)
                                  intent.putExtra("isFromHome", true)
                                  startActivityForResult(intent, MoreOptionRequestCode)
                              } else {
                                  val intent =
                                      Intent(this, RecipeActivity::class.java)
                                  intent.putExtra("recipeModel", recipeModel.id)
                                  intent.putExtra("isCustom", true)
                                  startActivityForResult(intent, MoreOptionRequestCode)
                              }
                          }
                      } else if (deepLink.toString().contains("type=")) {
                          val uri = Uri.parse(deepLink.toString())
                          val id = uri.getQueryParameter("id")
                          val type = uri.getQueryParameter("type")

                          if (type.equals("recipe")) {
                              if (id?.toInt() != 0) {
                                  val intent = Intent(this, RecipeActivity::class.java)
                                  intent.putExtra("recipeId", id?.toInt())
                                  startActivityForResult(intent, MoreOptionRequestCode)
                              }
                          } else if (type.equals("mixologist")) {
                              if (id?.toInt() != 0) {
                                  val mixologistModels: MixologistModel =
                                      AppDatabase.getDatabase(this)!!
                                          .mixologistsDao()!!.getFromId(id!!.toInt())

                                  val intent = Intent(this, MixologistActivity::class.java)
                                  intent.putExtra("mixologist", mixologistModels)
                                  startActivityForResult(
                                      intent,
                                      MoreOptionRequestCode
                                  )
                              }
                          } else if (type.equals("bars")) {
                              if (id?.toInt() != 0) {
                                  val barsModels: BarsModel =
                                      AppDatabase.getDatabase(this)!!
                                          .barsDao()!!.getFromId(id!!.toInt())

                                  val intent = Intent(this, BarsActivity::class.java)
                                  intent.putExtra("bars", barsModels)
                                  startActivityForResult(
                                      intent,
                                      MoreOptionRequestCode
                                  )
                              }
                          } else if (type?.equals("mixlist")!!) {
                              if (id?.toInt() != 0) {
                                  val userPlaylists = AppDatabase.getDatabase(this)?.userPlaylistDao()
                                      ?.getAll(id!!.toInt())
                                  var isFromMixlist = false
                                  *//*for (playList in userPlaylists!!) {
                                    if (playList.id == id?.toInt()) {
                                        isFromMixlist = true
                                        break
                                    }
                                }*//*
                                val intent = Intent(this, MixDetailsActivity::class.java)
                                intent.putExtra("playListId", id!!.toInt())
                                intent.putExtra("isFromMyMixList", isFromMixlist)
                                startActivityForResult(
                                    intent,
                                    MoreOptionRequestCode
                                )
                            }
                        }
                    }
                }
            }.addOnFailureListener(this) { e ->
                // Handle failure
            }
    }*/

    override fun onBackPressed() {
        if (viewPager.currentItem != 2) {
            setTab(3)
        } else {
            val dialog = Dialog(this, R.style.CustomDialogStyle)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(true)
            dialog.setContentView(R.layout.dialog_exit)
            val tvYes = dialog.findViewById<TextView>(R.id.tvYes)
            val tvNo = dialog.findViewById<TextView>(R.id.tvNo)
            tvYes.setOnClickListener {
                super.onBackPressed()
            }
            tvNo.setOnClickListener {
                dialog.dismiss()
            }
            dialog.show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.d("TAG", "onActivityResult: bars list activity -- $resultCode, $requestCode")
        if (requestCode == MoreOptionRequestCode && resultCode == RESULT_OK) {
            Handler().postDelayed(Runnable {
                val isTabSelected: Int? = data?.getIntExtra("tab", 0)
                Log.d("TAG", "onActivityResult: tab selected $isTabSelected")
                if (isTabSelected != null && isTabSelected != 0) {
                    setTab(isTabSelected)
                    if (isTabSelected == 2) {
                        checkFromRecipeDetails(data)
                    }
                    return@Runnable
                }

                val selectedItem = viewPager.currentItem

                val fragment: SearchFragment =
                    viewPager.adapter!!.instantiateItem(viewPager, 3) as SearchFragment
                fragment.updateSearchList()

                val fragment2: ExploreFragment =
                    viewPager.adapter!!.instantiateItem(viewPager, 2) as ExploreFragment
                fragment2.updateCrowdFavorites()

                val recipeId: Int? = data?.getIntExtra("id", 0)

                if (recipeId != 0) {
                    val isLikeByYou: Int? = data?.getIntExtra("isLike", 0)

                    val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

                    if (currentFragment is CraftParentCoasterFragment) {
                        try {
                            currentFragment.updateCraftScreen(recipeId!!, isLikeByYou!!)

                        } catch (e: Exception) {
                            Log.e("TAG", "onActivityResult: " + e.message)
                        } catch (e: Exception) {
                            Log.e("TAG", "onActivityResult: " + e.message)
                        }
                    }/*val fragment3: CraftFragment = viewPager
                        .adapter!!
                        .instantiateItem(viewPager, 0) as CraftFragment
                    fragment3.updateList(recipeId!!,isLikeByYou!!)*/
                }

                Log.e("selectedItem", ": " + selectedItem)
            }, 100)

        } else if (requestCode == 111 && resultCode == RESULT_OK) {
//            val stationFragment = if (craftParentFragment.isAdded) craftParentFragment.childFragmentManager.findFragmentById(R.id.fragment_container) as StationFragment else null
            val stationFragment = if (craftParentFragment.isAdded) {
                craftParentFragment.fragmentAdapter.getItem(1) as? StationFragment
            } else {
                null
            }
            // val stationFragment = if (craftParentFragment.isAdded) craftParentFragment.fragmentAdapter.getItem(1) as StationFragment else null
            if (stationFragment == null) {
                val isTabSelected: Int? = data?.getIntExtra("tab", 0)
                if (isTabSelected != null && isTabSelected != 0) {
                    setTab(isTabSelected)
                    if (isTabSelected == 2) {
                        checkFromRecipeDetails(data)
                    }
                } else {
                    val isNeedToRefreshMyBar: Boolean? =
                        data?.getBooleanExtra("isNeedToRefreshMyBar", false)
                    if (isNeedToRefreshMyBar == true) {
                        val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

                        if (currentFragment is CraftParentCoasterFragment) {
                            currentFragment.updateMyBarScreen()
                        }
                    }
                }
            } else {
                var tabPosition: Int = 0
                var isFromChangeItem: Boolean = false
                if (data?.hasExtra("tab")!!) {
                    tabPosition = data.getIntExtra("tab", 0)
                }
                if (data.hasExtra("isFromChangeItem")) {
                    isFromChangeItem = data.getBooleanExtra("isFromChangeItem", false)
                }
                if (tabPosition != 0) {
                    if (activity is HomeActivity) {
                        (activity as HomeActivity).setTab(tabPosition)
                    }
                } else if (isFromChangeItem) {
                    val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)
                    val intent = Intent(this, AddStationIngredientsActivity::class.java)
                    intent.putExtra("isSelectedPosition", isSelectedPositionTemp)
                    startActivityForResult(intent, 111)

                    stationFragment.stationIngredientsList.clear()
                    stationFragment.stationIngredientsList =
                        AppDatabase.getDatabase(this)?.stationDao()!!.all as ArrayList<StationModel>

                    Handler(Looper.getMainLooper()).postDelayed(Runnable {
                        stationFragment.isFromUpdateOrInsert = true
                    }, 100)
                } else {
                    val removeStation = data.getBooleanExtra("removeStation", false)
                    if (removeStation == false) {
                        val item: LiquorAndMixerItemModel =
                            data.getSerializableExtra("item") as LiquorAndMixerItemModel
                        val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)

                        val stationModel = StationModel()
                        stationModel.station_name = isSelectedPositionTemp.toString()

                        val deviceName360 = getPrefString(deviceName360)
                        if (!deviceName360.isNullOrEmpty()) {
                            stationModel.device_name = deviceName360
                        }

                        val stationModel1 = AppDatabase.getDatabase(this)!!.stationDao()
                            .getAll(stationModel.station_name!!)

                        //stationModel.fkUserId = getPrefInt(userId)
                        stationModel.ingredient = item.id
                        stationModel.quentity = item.qty
                        val getCategoryId = AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                            .getCategoryId(item.id)
                        if (getCategoryId == 2) {
                            stationModel.type = "1"
                        } else {
                            stationModel.type = "0"
                        }

                        val isLiquorExist = Constants.isStationInList(
                            stationFragment.stationIngredientsList, stationModel
                        )
                        if (isLiquorExist) {
                            Commons.showMessage(
                                this, resources.getString(R.string.str_item_already_in_list)
                            )
                            return
                        }

                        stationFragment.stationIngredientsList.remove(stationModel)
                        Log.e("TAG", "onActivityResult: here i am")

                        /*setStationData(isSelectedPositionTemp!!, stationModel)*/

                        if (stationModel1 != null) {
                            stationModel.id = stationModel1.id
                            (activity as BaseActivity).updateStations(
                                this, stationModel, Constants.PutStations
                            )
                        } else {
                            (activity as BaseActivity).addStations(
                                this, stationModel, Constants.PostStations
                            )
                        }
                    } else {
                        val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)
                        Log.d(
                            "TAG",
                            "onActivityResult: isSelectedPositionTemp $isSelectedPositionTemp"
                        )
                        stationFragment.cleanStation(isSelectedPositionTemp)
                    }
                }
            }
        } else if (requestCode == 1 && resultCode == RESULT_OK) {
            openDialog()
        }
        Log.e("requestCode", ": " + requestCode)
    }

    fun checkCraftScreenLockButton() {

        // comment for lock screen
        /*val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

        if (currentFragment is CraftFragment) {
            currentFragment.checkLockIcon()
        }*/
    }


    private fun checkFromRecipeDetails(data: Intent) {
        val fromRecipeDetails: Boolean = data.getBooleanExtra("fromRecipeDetails", false)
        val isFromSavedRecipe: Boolean = data.getBooleanExtra("isFromSavedRecipe", false)
        if (fromRecipeDetails) {
            val isFromParentChildCheck: Boolean =
                data.getBooleanExtra("isFromParentChildCheck", false)
            val fragment: CreateFragment =
                viewPager.adapter!!.instantiateItem(viewPager, 1) as CreateFragment
            if (isFromParentChildCheck) {
                val parentChildMapJson = data.getStringExtra("parentChildMapJson")
                val recipeId: Int = data.getIntExtra("recipeId", 0)
                val isCustom: Boolean = data.getBooleanExtra("isCustom", false)
                fragment.customizeRecipe360Data(parentChildMapJson, recipeId, isCustom)
            } else {
                val recipeId: Int = data.getIntExtra("recipeId", 0)
                val isCustom: Boolean = data.getBooleanExtra("isCustom", false)
                fragment.addRecipeData(recipeId, isCustom)
            }
        } else if (isFromSavedRecipe == true) {
            val fragment: CreateFragment =
                viewPager.adapter!!.instantiateItem(viewPager, 1) as CreateFragment
            fragment.clearAllData()
        }
    }

    fun upDateCreateScreenForStation() {/*val fragment: CreateFragment = viewPager
            .adapter!!
            .instantiateItem(viewPager, 1) as CreateFragment*/
        createFragment.setStationData()
    }

    fun upDateCreateScreenForStationFromStation() {/*val fragment: CreateFragment = viewPager
            .adapter!!
            .instantiateItem(viewPager, 1) as CreateFragment*/
        createFragment.setStationData(recipeModel = null)
    }

    fun upDateStationScreen() {
        try {/*fragment2 = viewPager
                .adapter!!
                .instantiateItem(viewPager, 0) as CraftParentFragment
            fragment2.updateStationScreenData()*/
            craftParentFragment.updateStationScreenData()
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }
    }


    fun upDateControlCenterScreen() {
        try {
            setTab(3)
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }
    }

    fun updateBluetoothIcon() {
        try {/*val fragment: ExploreFragment = viewPager
                .adapter!!
                .instantiateItem(viewPager, 2) as ExploreFragment*/
            exploreFragment.setBluetoothIcon()
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }

        try {/*val fragment: CraftParentFragment = viewPager
                .adapter!!
                .instantiateItem(viewPager, 0) as CraftParentFragment*/
            craftParentFragment.setBluetoothIcon()
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }

        try {/*val fragment: CreateFragment = viewPager
                .adapter!!
                .instantiateItem(viewPager, 1) as CreateFragment*/
            createFragment.setBluetoothIcon()
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }

        try {/*val fragment: ControlCenterFragment = viewPager
                .adapter!!
                .instantiateItem(viewPager, 4) as ControlCenterFragment*/
            controlCenterFragment.bluetoothIconService()
        } catch (e: Exception) {
            Log.e("getError", ": " + e.message)
        }

        //val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(4)

        /*if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            (currentFragment as StationFragment).setBluetoothIcon()
        } else if (tabTextView4.text.toString().contains("My Bar", true) ||
            tabTextView4.text.toString().contains("MyBar", true)
        ) {
            (currentFragment as MyBarFragment).setBluetoothIcon()
        }*/

        /*if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            (currentFragment as ControlCenterFragment).bluetoothIconService()
        } else if (tabTextView5.text.toString().contains("Control Center", true) ||
            tabTextView5.text.toString().contains("Control Center", true)
        ) {
            (currentFragment as ControlCenterFragment).bluetoothIconService()
        }*/

        /*if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            (currentFragment as ControlCenterFragment).bluetoothIconService()
        } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            (currentFragment as ControlCenterFragment).bluetoothIconService()
        } else if (whichDeviceSelect == -1) {
            (currentFragment as ControlCenterFragment).bluetoothIconService()
        }*/
    }

    override fun onProgress(progress: Int, text: String) {}

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                    ?.getPerishableById(stationItem.ingredient)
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
            isFromHomeActivity = true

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
                        recipeModel = curatedRecipe
                        recipeModel.curatedIngredientsGarnishModels =
                            (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                                ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                        recipeModel = Config.getRecipe(this, recipeModel)
                        recipeModel.isCustom = 0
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
                                                intent, MoreOptionRequestCode
                                            )
                                        } else {
                                            Log.d("TAG", "onLogicCompleted: hello - 1 - err")
                                            if (!isItemAvailable) {
                                                showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                                            } else {
                                                showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                            }
                                        }

                                        if (!isDestroyed && !isFinishing && myProgressDialog != null && myProgressDialog!!.isShowing) {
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
                                startActivityForResult(intent, MoreOptionRequestCode)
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
                //  intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("recipeId", recipeId)
                startActivityForResult(intent, MoreOptionRequestCode)
            }
        } else {
            //showToast(resources.getString(R.string.str_device_not_connected))
            openDeviceConnectPopup()
        }
    }

    private fun setNamedUserAttributes() {
        val airshipNamedUserId = UAirship.shared().contact.namedUserId
        if (airshipNamedUserId.isNullOrEmpty()) {
            val userId: Int = getPrefInt(userId)
            if (userId != 0) {
                var userName = getPrefString(Constants.userName)
                var phoneNumber = getPrefString(phoneNumber)
                var userEmail = getPrefString(Constants.userEmail)
                UAirship.shared().contact.identify(userId.toString())
                UAirship.shared().contact.editAttributes().setAttribute("username", userName!!)
                    .setAttribute("mobile_phone", phoneNumber!!).setAttribute("email", userEmail!!)
                    .apply()
            }
            Log.e("checkNamedUser", "userId: " + userId)
        }
        Log.e("checkNamedUser", "airshipNamedUserId: " + airshipNamedUserId)
    }

    private fun setCustomRecipeData(recipeId: Int) {
        val userRecipeModel = AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!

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
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.getAllById(recipeId)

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
            }

        }
        recipeModel.curatedIngredientsGarnishModels = garnishes
    }

    fun openDeviceConnectPopup() {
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

    private fun setLogic(
        callback: MixDetailsActivity.LogicCallback,
        allIds: MutableList<Int>,
        stationModelList: List<StationModel>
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
        val parentChainMixer: List<MixersTable> = Constants.getParentMixerChain(this, mixerallIds)
        var mixerallIdsToAdd: MutableList<Int> = java.util.ArrayList()

        if (parentChainMixer.isNotEmpty()) {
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
                    }
                }
            }

            mixerallIds.addAll(mixerallIdsToAdd)

        }

        return mixerallIds
    }


    private fun validatestatedata(
        stationModellist: ArrayList<StationModel>?,
        activity: Activity,
    ): Boolean {
        for (i in 0..stationModellist!!.size - 1) {
            var stationModel = StationModel()
            if (stationModellist.get(i).quentity > 750) {
                overQtyStationUpdated = true
                stationModel.quentity = 750.0
                stationModel.id = stationModellist.get(i).id
                stationModel.fkUserId = stationModellist.get(i).fkUserId
                stationModel.ingredient = stationModellist.get(i).ingredient
                stationModel.device_name = stationModellist.get(i).device_name
                stationModel.station_name = stationModellist.get(i).station_name
                stationModel.type = stationModellist.get(i).type
                (activity as BaseActivity).updateStations(
                    activity, stationModel, Constants.PutStations
                )
            }
        }
        return true
    }

    override fun openPartyModeCleanDialog() {
        partyModeDialog.hideDialog()
        partyModeCleanDialog.showDialog()
    }

    fun trackEvent() {
        //custom event track
        val builder = CustomEvent.newBuilder("barsys360conneted")
        val customEvent = builder.build()
        customEvent.track() // Using track() directly on the event
        UAirship.shared().analytics.addEvent(customEvent)
        UAirship.shared().setDeepLinkListener { deepLinkUri ->
            // Handle the deep link here
            try {
                if (deepLinkUri != null) {
                    // Example: Log the deep link or navigate to a particular page
                    println("Deep Link received: $deepLinkUri")
                    // Handle the navigation or any other action based on the deep link URI.
                    val uri = deepLinkUri // Using deepLinkUri instead of intent?.data
                    val intent = Intent(this@HomeActivity, MyBarActivity::class.java)
                    intent.putExtra(Constants.isFromControlCenter, true)

                    // If you're using a Fragment, make sure you're calling startActivity() on the Activity
                    // You could also use requireActivity().startActivity(intent) instead of (activity as HomeActivity).
                    startActivityForResult(intent, 111)
                    println("App opened with deep link: $uri")
                }
            } catch (e: Exception) {
                println("Deep Link received: ${e.message}")

            }
            true // Return true to indicate the deep link has been handled.
        }
    }

    private fun onboardingHome() {
        val builder = CustomEvent.newBuilder("onboarding_screen_for_nonhardware")
        val customEvent = builder.build()
        customEvent.track()
    }

    fun onboarding360() {
        val builder = CustomEvent.newBuilder("onboarding_screen_for_360")
        val customEvent = builder.build()
        customEvent.track()
    }

    fun onboardingCoaster() {
        val builder = CustomEvent.newBuilder("onboarding_screen_for_coaster")
        val customEvent = builder.build()
        customEvent.track()
    }

    fun preferencesCustomEvent(answerOptionList: ArrayList<String>) {
        val builder = CustomEvent.newBuilder("preferences")
        builder.addProperty("name", JsonValue.wrapOpt(answerOptionList))
        val customEvent = builder.build()
        customEvent.track()
    }

    private fun appsFlyer() {
        if (getPrefInt(userId).toString() == "0") {
            val androidId = getDeviceUuid(this)  // Set custom user ID
            AppsFlyerLib.getInstance().setCustomerUserId(androidId.toString())
            AppsFlyerLib.getInstance().setCustomerIdAndLogSession(androidId.toString(), this)
        } else {
            // Set custom user ID
            AppsFlyerLib.getInstance()
                .setCustomerUserId(getPrefInt(userId).toString())
            AppsFlyerLib.getInstance()
                .setCustomerIdAndLogSession(getPrefInt(userId).toString(), this)
        }

    }

    fun getDeviceUuid(context: Context): String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"

    fun navigateToCraftParent() {
        tabTextView2.setTextColor(resources.getColor(R.color.white))
        tabTextView3.setTextColor(resources.getColor(R.color.white))
        tabTextView4.setTextColor(resources.getColor(R.color.white))
        tabTextView5.setTextColor(resources.getColor(R.color.white))

        imageView2.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView5.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))

        imageView1.imageTintList =
            ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
        tabTextView1.setTextColor(resources.getColor(R.color.text_color_dark_orange))

        isCraftScreenRedirection = ""
        val currentFragment = viewPagerFragmentAdapter.getCurrentFragment(0)

        if (currentFragment is CraftParentCoasterFragment) {
            isCraftScreenVisible = true
        }

        viewPager.setCurrentItem(0, false)
        imageView1.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.home_img, null
            )
        )

    }

    fun navigateToExplore() {
        isCraftScreenRedirection = ""
        setTab(3)
    }

    private fun checkDeviceConnected(deviceName: String) {
        println("checkCoasterConnection $deviceName")
        getCheckCoasterConnection(this, deviceName, CheckCoasterConnection)
    }

    private fun checkBarsys360DeviceConnected(deviceName: String) {
        println("checkBarsys360Connection $deviceName")
        getCheckBarsys360Connection(this, deviceName, CheckBarsys360Connection)
    }

    private fun setBarsys360Logic(deviceConnected: String) {
        val db = AppDatabase.getDatabase(this) ?: return
        val mixListDetailsList = mutableListOf<RecipeModel>()
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()
        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val userPlayListsTables =
            db.userPlaylistDao()?.getAllRecipe(getPrefInt(userId)) as ArrayList<UserPlayListsTable>
        println("userPlayListsTables $userPlayListsTables")
        // Step 1: Fetch inventory
        val baseIds = mutableListOf<Int>()
        val mixerIds = mutableListOf<Int>()
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                baseIds += db.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }
                mixerIds += db.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }
            } else {
                val stationModelList = db.stationDao().all
                for (item in stationModelList) {
                    if (item.type == "1") {
                        mixerIds.add(UserInventoryMixerModel(item.ingredient).fkIngredientMixer)
                    } else {
                        baseIds.add(UserInventoryBaseModel(item.ingredient).fkIngredientBase)
                    }
                }
            }
        }


        // Step 2: Add child ingredients
        baseIds += Constants.getChildChain(this, baseIds).map { it.id }
        mixerIds += Constants.getChildChainMixer(this, mixerIds).map { it.id }

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds += db.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptySet()

        // Step 4: Filter valid recipes
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = db.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = db.curatedIngredientsMixerDao()?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels = db.recipeDao()?.getAllById(validRecipeIds) ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        // Step 5: Match playlists (MixLists)
        val mixListArray = db.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = db.playListRecipeDao()?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    db.recipeDao()?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels += playlist
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels += playlist
                }
            }
        }


        val barsBrandModel = db.barsDao()?.all ?: emptyList()
        val matchedBarsModel = mutableListOf<BarsModel>()

        println("getBarsBrands-> ${barsBrandModel.size}")

        barsBrandModel.forEach { bar ->
            val matchedRecipes = bar.recipes.filter { recipeModelIds.contains(it.id) }
            if (matchedRecipes.isNotEmpty()) {
                matchedBarsModel += bar
                println("Matched Mixologist: ${bar.name} -> ${matchedRecipes.map { it.name }}")
            }
        }

        starterKitMixlists.values.forEach { mixListDetailsList += it }
        normalMixlists.values.forEach { mixListDetailsList += it }

        val totalMixlistCount =
            starterKitMixlists.size + normalMixlists.size + userPlayListsTables.size

        Handler(Looper.getMainLooper()).postDelayed({
            val isDeviceConnected = deviceConnected.toBooleanStrictOrNull() ?: false
            val stayOnExplore = !isDeviceConnected && (totalMixlistCount == 0)

            if (stayOnExplore) {
                Log.d("Redirect", "Stay on Explore screen")
                exploreFragment.onResume()
            } else {
                Log.d("Redirect", "Navigate to next screen")
                isDeviceConnectRedirection = "1"
                navigateToCraftParent()
            }

        }, 10)
    }

    private fun setLogic(deviceConnected: String) {
        val db = AppDatabase.getDatabase(this)!!

        val userInventoryBaseModels = db.userInventoryBaseDao().allCurated ?: mutableListOf()
        val userInventoryMixerModels = db.userInventoryMixerDao().allCurated ?: mutableListOf()
        val userPlayListsTables =
            db.userPlaylistDao()?.getAllRecipe(getPrefInt(userId)) as ArrayList<UserPlayListsTable>
        println("userPlayListsTables $userPlayListsTables")
        Handler(Looper.getMainLooper()).postDelayed({
            val baseIds = ArrayList(userInventoryBaseModels)
            val mixerIds = ArrayList(userInventoryMixerModels)

            val baseIngredientIds = mutableListOf<Int>()
            val mixerIngredientIds = mutableListOf<Int>()

            baseIds.forEach { base ->
                db.ingredientsDao()?.getName(base.fkIngredientBase) ?: ""
                baseIngredientIds.add(base.fkIngredientBase)
            }

            val baseChildChain = Constants.getChildChain(this, baseIngredientIds)
            baseIngredientIds.addAll(baseChildChain.map { it.id })

            mixerIds.forEach { mixer ->
                mixerIngredientIds.add(mixer.fkIngredientMixer)
            }

            val mixerChildChain = Constants.getChildChainMixer(this, mixerIngredientIds)
            mixerIngredientIds.addAll(mixerChildChain.map { it.id })

            val uniqueBaseIds = baseIngredientIds.toHashSet().toList()
            val uniqueMixerIds = mixerIngredientIds.toHashSet().toList()

            val recipeIds1 = mutableListOf<Int>()
            val chunkSize = 100

            uniqueBaseIds.chunked(chunkSize).forEach { chunk ->
                val ids = db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
                recipeIds1.addAll(ids)
            }

            val recipeIds2 =
                db.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptyList()
            recipeIds1.addAll(recipeIds2)

            val finalRecipeIds = recipeIds1.toHashSet().toList()
            val validRecipeIds = mutableListOf<Int>()

            finalRecipeIds.forEach { recipeId ->
                val baseReq = db.curatedIngredientsBaseDao()?.getAllids(recipeId) ?: emptyList()
                val mixerReq = db.curatedIngredientsMixerDao()?.getAllids(recipeId) ?: emptyList()

                val isValid =
                    baseReq.all { it in uniqueBaseIds } && mixerReq.all { it in uniqueMixerIds }

                if (isValid) {
                    validRecipeIds.add(recipeId)
                }
            }

            recipeModels = (db.recipeDao()?.getAllById(validRecipeIds)
                ?: emptyList()) as ArrayList<RecipeModel>

            recipeModels.forEach { item ->
                val tempModel = Config.getRecipe(this, item)
                item.curatedMixersBaseModels = tempModel.curatedMixersBaseModels
                item.curatedIngredientsBaseModels = tempModel.curatedIngredientsBaseModels
                item.curatedIngredientsGarnishModels =
                    (db.curatedIngredientsGarnishDao()?.getAllRequired(item.id)
                        ?: emptyList()) as ArrayList<CuratedIngredientsGarnishModel>
            }

            println("Check Drink  ${userInventoryMixerModels.size}  ${userInventoryBaseModels.size} ${recipeModels.size}")

            val isDeviceConnected = deviceConnected.toBooleanStrictOrNull() ?: false
            val stayOnExplore =
                !isDeviceConnected && (userPlayListsTables.size > 0 || (userInventoryMixerModels.size == 0 && userInventoryBaseModels.size == 0 && recipeModels.size == 0) || ((userInventoryMixerModels.size > 0 || userInventoryBaseModels.size > 0) && recipeModels.size == 0))

            if (stayOnExplore) {
                Log.d("Redirect", "Stay on Explore screen")
                exploreFragment.onResume()
            } else {
                Log.d("Redirect", "Navigate to next screen")
                isDeviceConnectRedirection = "1"
                navigateToCraftParent()
            }

        }, 10)
    }

    fun refreshCraft() {
        craftParentFragment.onResume()
    }

    /*fun appsFlyerEventTriggered(
        eventName: AppsFlyerEventName,
        properties: Map<String, String>? = null
    ) {
        val event = eventName.rawValue
        if (properties != null && properties.isNotEmpty()) {
            AppsFlyerLib.getInstance().logEvent(event, properties)
        } else {
            // You can choose to pass an empty map if AppsFlyer accepts it
            AppsFlyerLib.getInstance().logEvent(event, null)
        }
    }*/
    private fun verifyDevice(customDeviceName: String, lblValidation: TextView, btnSave: TextView) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        apiService.deviceVerifyServiceCall("device/name/verify", customDeviceName, accessToken)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>, response: Response<JsonElement>
                ) {
                    val responseString = response.body()?.toString()
                    val jsonElement = JsonParser.parseString(responseString)
                    Log.e("jsonElement", "onResponse: $jsonElement")
                    if (jsonElement.asBoolean == false) {
                        lblValidation.visibility = View.VISIBLE
                        lblValidation.text = "Verified. Tap ‘Save’ to save changes."
                        lblValidation.setTextColor(resources.getColor(R.color.green))
                        btnSave.text = "Save"
                    }else{
                        lblValidation.visibility = View.VISIBLE
                        lblValidation.text = "($customDeviceName) is already taken."
                        lblValidation.setTextColor(resources.getColor(R.color.dark_red))
                        btnSave.text = "Verify"
                    }
                }
                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Log.e("verifyDevice", "${t.message}")
                }
            })
    }
    private fun reVerifyDevice(customDeviceName: String, connectDeviceName : String,lblValidation: TextView,dialog: Dialog) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        apiService.deviceVerifyServiceCall("device/name/verify",customDeviceName, accessToken)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>, response: Response<JsonElement>
                ) {
                    val responseString = response.body()?.toString()
                    val jsonElement = JsonParser.parseString(responseString)
                    Log.e("jsonElement", "onResponse: $jsonElement")
                    if (jsonElement.asBoolean == false) {
                        if (mBindedService != null && mBindedService!!.btConnect) {
                            mBindedService!!.isCancellDrink = true
                            mBindedService!!.sendMessage("241${customDeviceName}")
                        }
                        saveDevice(customDeviceName, connectDeviceName, dialog)
                    }else{
                        lblValidation.visibility = View.VISIBLE
                        lblValidation.text = "($customDeviceName) is already taken."
                        lblValidation.setTextColor(resources.getColor(R.color.dark_red))
                    }
                }
                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Log.e("verifyDevice", "${t.message}")
                }
            })
    }
    private fun saveDevice(customDeviceName: String, oldDeviceName: String, dialog: Dialog) {
        val accessToken: String = getPrefString(authToken)!!
        val userID = getPrefInt(userId)!!
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        apiService.deviceSaveServiceCall(
            "device/name/save",
            userID.toString(), oldDeviceName, customDeviceName, accessToken)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>, response: Response<JsonElement>
                ) {
                    runCatching {
                        val responseString = response.body()?.toString()
                        val jsonElement = JsonParser.parseString(responseString)
                        val jsonArray = JsonParser.parseString(responseString).asJsonArray
                        var newDeviceName = ""
                        for (item in jsonArray) {
                            val obj = item.asJsonObject
                            newDeviceName = obj.get("new_device_name").asString
                            Log.d("NewDeviceName", newDeviceName)
                        }

                        dialog.dismiss()
                        successfullDeviceNameDialog()
                        Log.e("jsonElement", "onResponse: $jsonElement")
                    }
                }
                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Log.e("saveDevice", "${t.message}")
                }
            })
    }
    fun confirmDeviceNameDialog(newDeviceName: String,connectDeviceName : String, dialog1: Dialog) {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        val binding = DialogDeviceNameConfirmBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)

        binding.lblFinalName.text = newDeviceName
        binding.closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        binding.btnEdit.setOnClickListener {
            dialog.dismiss()
        }
        binding.btnSave.setOnClickListener {
            dialog1.dismiss()
            reVerifyDevice(newDeviceName,connectDeviceName, binding.lblValidation, dialog)
        }
        dialog.show()
    }

    fun successfullDeviceNameDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        val binding = DialogNamechangesSuccessfulBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)

        binding.btnSave.setOnClickListener {
            dialog1.dismiss()
            reVerifyDevice(newDeviceName,connectDeviceName, binding.lblValidation, dialog)
        }
        dialog.show()
    }
    fun successfullDeviceNameDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        val binding = DialogNamechangesSuccessfulBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)


        binding.btnSave.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {
                mBindedService!!.isCancellDrink = true
                mBindedService!!.sendMessage("241${binding.lblFinalName.text}")
                mBindedService!!.disconnectble(this)
            }

            dialog1.dismiss()
            dialog.dismiss()
        }
        dialog.show()
    }

    fun updateoldDeviceName(oldDeviceName: String): String{
        return  when {
            oldDeviceName.contains("BARSYS_360B") -> "BARSYS_360BN"
            oldDeviceName.contains("BARSYS360B") -> "BARSYS_360BN"
            oldDeviceName.contains("BASYS_360B") -> "BARSYS_360BN"
            oldDeviceName.contains("BASYS360B") -> "BARSYS_360BN"
            oldDeviceName.contains("BARSYS_360W") -> "BARSYS_360WN"
            oldDeviceName.contains("BARSYS360W") -> "BARSYS_360WN"
            oldDeviceName.contains("BASYS_360W") -> "BARSYS_360WN"
            oldDeviceName.contains("BASYS360W") -> "BARSYS_360WN"
            oldDeviceName.contains("BARSYS_CST2B") -> "BARSYS_CST2BN"
            oldDeviceName.contains("BARSYSCST2B") -> "BARSYS_CST2BN"
            oldDeviceName.contains("BASYS_CST2B") -> "BARSYS_CST2BN"
            oldDeviceName.contains("BASYSCST2B") -> "BARSYS_CST2BN"
            oldDeviceName.contains("BARSYS_CST2S") -> "BARSYS_CST2SN"
            oldDeviceName.contains("BARSYSCST2S") -> "BARSYS_CST2SN"
            oldDeviceName.contains("BASYSCST2S") -> "BARSYS_CST2SN"
            oldDeviceName.contains("BASYS_CST2S") -> "BARSYS_CST2SN"
            oldDeviceName.contains("BARSYS_CH2B") -> "BARSYS_CH2BN"
            oldDeviceName.contains("BARSYS_CH2S") -> "BARSYS_CH2SN"
            oldDeviceName.contains("BARSYS_CSTB1000TESTSHAILENDRA".toString().uppercase(Locale.getDefault())) -> "BARSYS_360BN"
            else -> "BARSYS_CH2BN"
        }
    }
}