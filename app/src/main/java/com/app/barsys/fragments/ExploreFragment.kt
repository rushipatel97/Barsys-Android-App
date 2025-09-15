package com.app.barsys.fragments

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.activities.BarsAndMixologistsListActivity
import com.app.barsys.activities.BarsListActivity
import com.app.barsys.activities.BlogListActivity
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MedyoOptionListActivity
import com.app.barsys.activities.MyBarActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.StationActivity
import com.app.barsys.adapter.BarsAdapter
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.adapter.CrowdFavoriteAdapter
import com.app.barsys.adapter.ExploreRecipeAdapter
import com.app.barsys.adapter.MedyoOptionAdapter
import com.app.barsys.adapter.MixologistAdapter
import com.app.barsys.adapter.ProductsAdapter
import com.app.barsys.adapter.VideoCarouselAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.ExploreVideoCoaster
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.AudioFocusManager
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.NOTIFICATION_PERMISSION_REQUEST_CODE
import com.app.barsys.utils.CustomPageTransformer
import com.app.barsys.utils.LoginFlowDialogs
import com.appsflyer.AppsFlyerLib
import com.urbanairship.UAirship
import com.urbanairship.analytics.CustomEvent

class ExploreFragment : Fragment() {
    private lateinit var videoViewPager: ViewPager2
    private lateinit var titleTextView: TextView
    private lateinit var txtSetmybar: TextView
    private lateinit var lblAddIngredients: TextView
    private lateinit var setupMyBarBtn: LinearLayout
    private lateinit var dotsIndicatorLayout: LinearLayout
    private lateinit var optionlayoutOne: RelativeLayout
    private lateinit var optionLayoutTwo: RelativeLayout
    private lateinit var optionLayoutThree: RelativeLayout
    private lateinit var optionLayoutFour: RelativeLayout
    private lateinit var optionLayoutFive: RelativeLayout
    private lateinit var optionLayoutSix: RelativeLayout
    private lateinit var optionLayoutSeven: RelativeLayout
    private lateinit var optionLayoutEight: RelativeLayout
    private lateinit var optionLayoutNine: RelativeLayout
    private lateinit var optionLayoutExplorCocktails: RelativeLayout
    private lateinit var recyclerViewOne: RecyclerView
    private lateinit var recyclerViewTwo: RecyclerView
    private lateinit var recyclerViewThree: RecyclerView
    private lateinit var recyclerViewFour: RecyclerView
    private lateinit var recyclerViewFive: RecyclerView
    private lateinit var recyclerViewSix: RecyclerView
    private lateinit var recyclerViewSeven: RecyclerView
    private lateinit var recyclerViewEight: RecyclerView
    private lateinit var recyclerViewNine: RecyclerView
    private lateinit var recyclerViewExplorCocktails: RecyclerView
    private lateinit var layout1: View
    private lateinit var layout2: View
    private lateinit var layout3: View
    private lateinit var layout4: View
    private lateinit var layout5: View
    private lateinit var layout6: View
    private lateinit var layout7: View
    private lateinit var layoutExplorCocktails: View
    private lateinit var layout8: View
    private lateinit var layout9: View
    private lateinit var layoutTitleTextOne: TextView
    private lateinit var layoutTitleTextTwo: TextView
    private lateinit var layoutTitleTextThree: TextView
    private lateinit var layoutTitleTextEight: TextView
    private lateinit var layoutTitleTextNine: TextView
    private lateinit var layoutTitleTextExplorCocktails: TextView
    private lateinit var seeAllLayout: RelativeLayout
    private lateinit var headerLayout: RelativeLayout
    private lateinit var seeAllLayoutMixologist: RelativeLayout
    private lateinit var seeAllLayoutBars: RelativeLayout
    private lateinit var seeAllLayoutCrowd: RelativeLayout
    private lateinit var seeAllLayoutBlogPost: RelativeLayout
    private lateinit var seeAllLayoutMedyo: RelativeLayout
    private lateinit var seeAllLayoutMedyoExplorCocktails: RelativeLayout
    private lateinit var seeAllLayoutCocktailsStarterKit: RelativeLayout
    private lateinit var layoutTitleTextFour: TextView
    private lateinit var layoutTitleTextFive: TextView
    private lateinit var layoutTitleTextSix: TextView
    private lateinit var layoutTitleTextSeven: TextView
    private lateinit var mainScrollView: ScrollView
    private var exploreVideoModels = ArrayList<ExploreVideoModel>()
    var exploreVideoCoaster = ArrayList<ExploreVideoCoaster>()
    private lateinit var soundImg: ImageView
    private var isSoundOn = false
    private lateinit var likeImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var indicatorRelativeLayout: RelativeLayout
    private var isLike = false
    private var lastPosition = 0
    private var isPlayingVideo1 = true
    private var videoCarouselAdapter: VideoCarouselAdapter? = null
    private var buttonPressCount = 0
    private val requiredPressCount = 5
    private val timeWindowMillis = 3000L
    private var lastButtonPressTime: Long = 0
    private var cocktailsStarterKit = ArrayList<PlayListsTable>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_explore, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setCocktailsStarterKit()
        setBars()
//        setBarsBrandsMixologists()
        val userId: Int = getPrefInt(Constants.userId)
        if (userId != 0) {
            layout1.visibility = View.GONE
            seeAllLayoutBlogPost.visibility = View.GONE
            // setBlogPostLayout()
        } else {
            layout1.visibility = View.GONE
            seeAllLayoutBlogPost.visibility = View.GONE

        }

//        setCrowdFavorites()
        setMixlists()
        setBarsysMixologist()
        setBrandRecipe()
        playAndPauseVideoByScroll()
    }

    private fun init(view: View) {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        videoViewPager = view.findViewById(R.id.imageViewPager)
        titleTextView = view.findViewById(R.id.titleTextView)
        txtSetmybar = view.findViewById(R.id.txtSetmybar)
        setupMyBarBtn = view.findViewById(R.id.setupmybar_btn)
        lblAddIngredients = view.findViewById(R.id.lbl_addIngredients)
        dotsIndicatorLayout = view.findViewById(R.id.dots_indicator_layout)
        mainScrollView = view.findViewById(R.id.mainScrollView)
        soundImg = view.findViewById(R.id.sound_img)
        headerLayout = view.findViewById(R.id.headerLayout)
        val barsysImg: ImageView = view.findViewById(R.id.barsysImg)
        layout1 = view.findViewById(R.id.layout1) // BlogPost
        layout2 = view.findViewById(R.id.layout2) // Crowd Favorites
        layout3 = view.findViewById(R.id.layout3) // MixLists
        layout4 = view.findViewById(R.id.layout4) // Mixologist
        layout5 = view.findViewById(R.id.layout5) // Products
        layout6 = view.findViewById(R.id.layout6) // Bars Brands and Mixologists
        layout7 = view.findViewById(R.id.layout7) // Medyo(Explore Recipes)
        layoutExplorCocktails = view.findViewById(R.id.layoutexplor) // Medyo(Explore Recipes)
        layout8 = view.findViewById(R.id.layout8) // Bars
        layout9 = view.findViewById(R.id.layout9) // Cocktails Starter Kit
        likeImg = view.findViewById(R.id.like_img)
        profileImg = view.findViewById(R.id.profileImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        optionlayoutOne = layout1.findViewById(R.id.optionlayout)
        optionLayoutTwo = layout2.findViewById(R.id.optionlayout)
        optionLayoutThree = layout3.findViewById(R.id.optionlayout)
        optionLayoutFour = layout4.findViewById(R.id.optionlayout)
        optionLayoutFive = layout5.findViewById(R.id.optionlayout)
        optionLayoutSix = layout6.findViewById(R.id.optionlayout)
        optionLayoutSeven = layout7.findViewById(R.id.optionlayout)
        optionLayoutEight = layout8.findViewById(R.id.optionlayout)
        optionLayoutNine = layout8.findViewById(R.id.optionlayout)
        optionLayoutExplorCocktails = layoutExplorCocktails.findViewById(R.id.optionlayout)
        layoutTitleTextOne = layout1.findViewById(R.id.layoutTitleText)
        layoutTitleTextTwo = layout2.findViewById(R.id.layoutTitleText)
        layoutTitleTextThree = layout3.findViewById(R.id.layoutTitleText)
        layoutTitleTextEight = layout8.findViewById(R.id.layoutTitleText)
        layoutTitleTextNine = layout8.findViewById(R.id.layoutTitleText)
        seeAllLayout = layout3.findViewById(R.id.seeAllLayout)
        seeAllLayoutMixologist = layout4.findViewById(R.id.seeAllLayout)
        seeAllLayoutBars = layout8.findViewById(R.id.seeAllLayout)
        seeAllLayoutMedyo = layout7.findViewById(R.id.seeAllLayout)
        seeAllLayoutCocktailsStarterKit = layout9.findViewById(R.id.seeAllLayout)
        seeAllLayoutMedyoExplorCocktails = layoutExplorCocktails.findViewById(R.id.seeAllLayout)
        layoutTitleTextFour = layout4.findViewById(R.id.layoutTitleText)
        layoutTitleTextFive = layout5.findViewById(R.id.layoutTitleText)
        layoutTitleTextSix = layout6.findViewById(R.id.layoutTitleText)
        layoutTitleTextSeven = layout7.findViewById(R.id.layoutTitleText)
        layoutTitleTextNine = layout9.findViewById(R.id.layoutTitleText)
        layoutTitleTextExplorCocktails = layoutExplorCocktails.findViewById(R.id.layoutTitleText)
        recyclerViewOne = layout1.findViewById(R.id.recyclerViewOne)
        seeAllLayoutBlogPost = layout1.findViewById(R.id.seeAllLayout)
        seeAllLayoutCrowd = layout2.findViewById(R.id.seeAllLayout)
        recyclerViewTwo = layout2.findViewById(R.id.recyclerViewOne)
        recyclerViewThree = layout3.findViewById(R.id.recyclerViewOne)
        recyclerViewFour = layout4.findViewById(R.id.recyclerViewOne)
        val seeAllLayoutProducts = layout5.findViewById<RelativeLayout>(R.id.seeAllLayout)
        recyclerViewFive = layout5.findViewById(R.id.recyclerViewOne)
        recyclerViewSix = layout6.findViewById(R.id.recyclerViewOne)
        recyclerViewSeven = layout7.findViewById(R.id.recyclerViewOne)
        recyclerViewEight = layout8.findViewById(R.id.recyclerViewOne)
        recyclerViewNine = layout9.findViewById(R.id.recyclerViewOne)
        recyclerViewExplorCocktails = layoutExplorCocktails.findViewById(R.id.recyclerViewOne)
        indicatorRelativeLayout = view.findViewById(R.id.indicatorRelativeLayout)

        layout6.visibility = View.GONE
        seeAllLayoutProducts.visibility = View.GONE

        likeImg.setOnClickListener {
            if (!Commons.isSuccessLogin(requireContext())) {
                Commons.showLoginAskingDialog(requireContext())
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(requireContext())) {
                    return@setOnClickListener
                }
            }

            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        profileImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        bluetoothImg.setOnClickListener {
            if (!Commons.isSuccessLogin(requireContext())) {
                Commons.showLoginAskingDialog(requireContext())
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(requireContext())) {
                    return@setOnClickListener
                }
            }

            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        /*barsysImg.setOnClickListener {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastButtonPressTime > timeWindowMillis) {
                buttonPressCount = 0
            }
            lastButtonPressTime = currentTime
            buttonPressCount++
            if (buttonPressCount == requiredPressCount) {
                requestNotificationPermission()
                buttonPressCount = 0
            }
        }*/
        barsysImg.setOnClickListener {
            (activity as HomeActivity).setTab(3)
        }
        isPlayingVideo1 = true
        headerLayout.bringToFront()
        trackEvent()
    }

    fun trackEvent() {
        //custom event track
        val builder =
            CustomEvent.newBuilder("enable_pushnotification_permission") //"device_connection_seen"
        val customEvent = builder.build()
        customEvent.track() // Using track() directly on the event
        // requestNotificationPermission()
    }

    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect && BarsysApplication.whichDeviceSelect != -1) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    private fun playAndPauseVideoByScroll() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mainScrollView.setOnScrollChangeListener { _, _, _, _, _ ->
                val scrollBounds = Rect()
                mainScrollView.getDrawingRect(scrollBounds)
                val viewPagerBounds1 = Rect()
                videoViewPager.getHitRect(viewPagerBounds1)
                if (!Rect.intersects(scrollBounds, viewPagerBounds1)) {
                    isPlayingVideo1 = false
                    if (videoCarouselAdapter != null) {
                        videoCarouselAdapter!!.pauseVideo(
                            lastPosition
                        )
                    }
                } else {
                    isPlayingVideo1 = true
                    playAgainVideo()
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                )
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    private fun setBrandRecipe() {
        layoutTitleTextFive.text = "Products"
        val productsList: ArrayList<BlogPostModel> = ArrayList()
        productsList.add(
            BlogPostModel(
                R.drawable.product_img_2,
                "Coaster 2.0",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.product_img_1,
                "Barsys 360",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.product_img_3_new,
                "Barsys 2.0 +",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.wireless_mixer,
                "Wireliss Mixer",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
     if (phoneNumber.startsWith("+91")) {
         productsList.add(
             BlogPostModel(
                 R.drawable.coaster_combo,
                 "Coaster 2.0 + Mixer Combo",
                 "Lorem, Ipsum, Vueka, Lorem",
                 false,
                 "3"
             )
         )
     }

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val readyAdapter = ProductsAdapter(productsList, requireContext())
        recyclerViewFive.layoutManager = layoutManager
        recyclerViewFive.adapter = readyAdapter
        recyclerViewFive.onFlingListener = null
    }

    private fun setMedyoData() {
        layoutTitleTextSeven.text = "Explore Cocktails"
        layoutTitleTextExplorCocktails.text = "Explore Cocktails"

        val productsList: ArrayList<BlogPostModel> = ArrayList()
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_1,
                "Cocktails",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_2,
                "Popular Cocktails",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_3,
                "Cocktail Of The Week",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_4,
                "Blogs",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_5_new,
                "Popular Blogs",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val layoutManagerExplorCocktails =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = MedyoOptionAdapter(productsList, requireContext())

        recyclerViewSeven.layoutManager = layoutManager
        recyclerViewSeven.adapter = readyAdapter
        recyclerViewSeven.onFlingListener = null

        seeAllLayoutMedyo.setOnClickListener {
            val intent = Intent(context, MedyoOptionListActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        recyclerViewExplorCocktails.layoutManager = layoutManagerExplorCocktails
        recyclerViewExplorCocktails.adapter = readyAdapter
        recyclerViewExplorCocktails.onFlingListener = null

        seeAllLayoutMedyoExplorCocktails.setOnClickListener {
            val intent = Intent(context, MedyoOptionListActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent, Constants.MoreOptionRequestCode
            )
        }
    }

    private fun setBarsysMixologist() {
        layoutTitleTextFour.text = "Mixologists"
        val mixologistModels: List<MixologistModel> =
            AppDatabase.getDatabase(requireActivity())!!.mixologistsDao()!!.all

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = MixologistAdapter(mixologistModels, requireContext(), true)
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewFour.layoutManager = layoutManager
        recyclerViewFour.adapter = readyAdapter
        recyclerViewFour.onFlingListener = null

        seeAllLayoutMixologist.setOnClickListener {
            val intent = Intent(context, BarsAndMixologistsListActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
    }

    private fun setBars() {
        layoutTitleTextEight.text = context?.getString(R.string.barsBrands)
        val mixologistModels: List<BarsModel> = AppDatabase.getDatabase(requireActivity())!!
            .barsDao()!!.all

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val readyAdapter = BarsAdapter(mixologistModels, requireContext(), true)
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewEight.layoutManager = layoutManager
        recyclerViewEight.adapter = readyAdapter
        recyclerViewEight.onFlingListener = null

        seeAllLayoutBars.setOnClickListener {
            val intent = Intent(context, BarsListActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
    }

    fun setCocktailsStarterKit() {
        cocktailsStarterKit.clear()
        val playLists =
            AppDatabase.getDatabase(requireActivity())?.playlistDao()?.allStarterKitLimit
        if (!playLists.isNullOrEmpty()) {
            /*val filteredMixlistsFor360 = Config.get360FilteredMixlist(requireContext(), playLists)*/
            cocktailsStarterKit.addAll(playLists)
            setCocktailsStarterKitDataAccordingToView(2)
        }
    }

    private fun setCocktailsStarterKitDataAccordingToView(customViewType: Int) {
        if (cocktailsStarterKit.isNotEmpty()) {
            layout9.visibility = View.VISIBLE
            layoutTitleTextNine.text = context?.getString(R.string.cocktailsStarterKit)
            val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            val readyAdapter =
                ExploreRecipeAdapter(cocktailsStarterKit, requireContext(), customViewType)
            recyclerViewNine.layoutManager = layoutManager
            recyclerViewNine.adapter = readyAdapter
            recyclerViewNine.onFlingListener = null

            AnalyticsEvent().setPostCountFromRecyclerGridView(
                recyclerViewNine, requireContext(), null, cocktailsStarterKit,
                recyclerViewNine.layoutManager as LinearLayoutManager
            )

            seeAllLayout.visibility = View.VISIBLE
            seeAllLayoutCocktailsStarterKit.setOnClickListener {
                //val intent = Intent(context, ExploreRecipeActivity::class.java)
                val intent = Intent(context, AllMixListActivity::class.java)
                intent.putExtra(Constants.isFromStarterKit, true)
                (activity as HomeActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }
        } else {
            layout9.visibility = View.GONE
        }
    }

    private fun setMixlists() {
        layoutTitleTextThree.text = "Mixlists"
        val playListCategoryModels: List<PlayListsTable> =
            AppDatabase.getDatabase(requireActivity())!!
                .playlistDao()!!.allLimit5

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeAdapter(playListCategoryModels, requireContext(), 2)
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewThree.layoutManager = layoutManager
        recyclerViewThree.adapter = readyAdapter
        recyclerViewThree.onFlingListener = null

        AnalyticsEvent().setPostCountFromRecyclerGridView(
            recyclerViewThree,
            requireContext(),
            null,
            playListCategoryModels,
            recyclerViewThree.layoutManager as LinearLayoutManager
        )

        seeAllLayout.visibility = View.VISIBLE
        seeAllLayout.setOnClickListener {
//            val intent = Intent(context, ExploreRecipeActivity::class.java)
            val intent = Intent(context, AllMixListActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
    }

    fun playAgainVideo() {
        if (isPlayingVideo1) {
            if (videoCarouselAdapter != null) {
                videoCarouselAdapter!!.playAgainVideo(lastPosition)
            }
        }
    }

    fun pauseVideo() {
        if (videoCarouselAdapter != null) {
            videoCarouselAdapter!!.pauseVideo(lastPosition)
        }
    }

    override fun onPause() {
        super.onPause()
        pauseVideo()
    }

    override fun onResume() {
        super.onResume()
        setVideoViewPager()
        setBluetoothIcon()
        setCrowdFavorites()
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            onlyStarterKitAndProductsVisible()
        } else {
            showAll()
        }
        connectCoaster()
        setMedyoData()
    }

    private fun setCrowdFavorites() {
        layoutTitleTextTwo.text = "Crowd Favorites"

        val crwodFav: List<RecipeModel> = AppDatabase.getDatabase(
            requireActivity()
        )!!.recipeDao()!!.crowdFav

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = CrowdFavoriteAdapter(
            Config.getRecipes(requireActivity(), crwodFav),
            requireContext(),
            true,
            requireActivity() as HomeActivity
        )
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewTwo.layoutManager = layoutManager
        recyclerViewTwo.adapter = readyAdapter
        recyclerViewTwo.onFlingListener = null

        seeAllLayoutCrowd.setOnClickListener {
            val intent = Intent(requireActivity(), CrowdFavoritesListActivity::class.java)
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
        AnalyticsEvent().setRecipeCountFromRecyclerGridView(
            recyclerViewTwo,
            requireActivity(),
            Config.getRecipes(requireActivity(), crwodFav),
            recyclerViewTwo.layoutManager as LinearLayoutManager
        )

    }

    private fun setBlogPostLayout() {
        layoutTitleTextOne.text = "Blog Posts"
        val blogsModels: List<BlogsModel> =
            AppDatabase.getDatabase(requireActivity())!!.blogsDao()!!.allDesc

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = BlogPostAdapter(blogsModels, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewOne.layoutManager = layoutManager
        recyclerViewOne.adapter = readyAdapter
        recyclerViewOne.onFlingListener = null

        AnalyticsEvent().setPostCountFromRecyclerGridView(
            recyclerViewOne,
            requireContext(),
            blogsModels,
            null,
            recyclerViewOne.layoutManager as LinearLayoutManager
        )

        seeAllLayoutBlogPost.setOnClickListener {
            val intent = Intent(context, BlogListActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
    }

    private fun setupIndicator() {
        dotsIndicatorLayout.removeAllViews()
        for (i in exploreVideoModels.indices) {
            val indicator = ImageView(context)
            val layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
//            layoutParams.setMargins(15, 0, 10, 0)
            layoutParams.setMargins(10, 0, 5, 0)
            indicator.layoutParams = layoutParams
            indicator.setImageResource(R.drawable.inactive_indicator) // Inactive indicator image
            dotsIndicatorLayout.addView(indicator)
        }

        updateIndicator(0)
        videoViewPager.registerOnPageChangeCallback(object : OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int, positionOffset: Float, positionOffsetPixels: Int
            ) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels)
                animateIndicator(position, positionOffset)
            }

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateIndicator(position)
            }
        })
    }

    private fun animateIndicator(position: Int, positionOffset: Float) {
        for (i in 0 until dotsIndicatorLayout.childCount) {
            val indicator = dotsIndicatorLayout.getChildAt(i) as ImageView
            if (i == position) {
                indicator.scaleX = 1 + positionOffset * 0.1f
                indicator.scaleY = 1 + positionOffset * 0.1f
            } else {
                indicator.scaleX = 1f
                indicator.scaleY = 1f
            }
        }
    }

    private fun updateIndicator(position: Int) {
        for (i in 0 until dotsIndicatorLayout.childCount) {
            val indicator = dotsIndicatorLayout.getChildAt(i) as ImageView
            if (i == position) {
                indicator.setImageResource(R.drawable.active_indicator) // Active indicator image
            } else {
                indicator.setImageResource(R.drawable.inactive_indicator) // Inactive indicator image
            }
        }
    }

    fun setVideoViewPager() {
        runCatching {
            exploreVideoModels.clear()
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                val exploreVideoModel = ExploreVideoModel()
                exploreVideoModel.url =
                    "https://media.barsys.com/videos/Copy%20of%20Barsys%20360%20Instruction%20Video%20Vertical.mp4"
                exploreVideoModels.add(exploreVideoModel)
                indicatorRelativeLayout.visibility = View.GONE
            } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                // If you want to convert ExploreVideoCoaster to ExploreVideoModel:
                val exploreVideoCoaster: ArrayList<ExploreVideoCoaster> = exploreVideoCoaster
                for (coaster in exploreVideoCoaster) {
                    println("ExploreDebug${coaster.link}")
                    val exploreVideoModel = ExploreVideoModel()
                    exploreVideoModel.name = coaster.title
                    exploreVideoModel.url = coaster.link
                    exploreVideoModels.add(exploreVideoModel)
                    indicatorRelativeLayout.visibility = View.VISIBLE
                }
                println("GetExploreCoasterVideos ${exploreVideoModels.size}")
            } else {
                exploreVideoModels = AppDatabase.getDatabase(requireActivity())!!
                    .exploreVideosDao()!!.getAll as ArrayList<ExploreVideoModel>
                indicatorRelativeLayout.visibility = View.VISIBLE
            }
            setupIndicator()
            if (videoCarouselAdapter != null) {
                pauseVideo()
                videoCarouselAdapter = null
            }
            videoCarouselAdapter = VideoCarouselAdapter(
                exploreVideoModels, requireContext(), isSoundOn
            )

            videoViewPager.adapter = videoCarouselAdapter
            val viewPagerRect = Rect()
            videoViewPager.getGlobalVisibleRect(viewPagerRect)

            val parentRect = Rect()
            val parentLayout = videoViewPager.parent as ViewGroup
            parentLayout.getGlobalVisibleRect(parentRect)
            val child: View = videoViewPager.getChildAt(0)
            (child as? RecyclerView)?.overScrollMode = View.OVER_SCROLL_NEVER

            videoViewPager.setPageTransformer(CustomPageTransformer())
            if (exploreVideoModels.isNotEmpty()) {
                titleTextView.text = exploreVideoModels[0].name
            }

            videoViewPager.registerOnPageChangeCallback(object : OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    val previousPosition: Int = lastPosition
                    lastPosition = position
                    videoCarouselAdapter!!.stopVideo(
                        previousPosition
                    )
                    videoCarouselAdapter!!.playVideo(position)

                    titleTextView.text = exploreVideoModels[position].name
                }
            })
        }

        soundImg.setOnClickListener {
            if (isSoundOn) {
                isSoundOn = false
                soundImg.setImageDrawable(resources.getDrawable(R.drawable.ic_volume_down))
            } else {
                isSoundOn = true
                soundImg.setImageDrawable(resources.getDrawable(R.drawable.ic_volume_up))

                val audioFocusManager = AudioFocusManager(requireActivity())
                audioFocusManager.stopOtherAppsAudio()
            }
            videoCarouselAdapter!!.updateSoundMode(
                isSoundOn
            )
        }
    }

    fun updateCrowdFavorites() {
        setCrowdFavorites()
    }

    fun onlyStarterKitAndProductsVisible() {
        if (::layout1.isInitialized) layout1.visibility = View.GONE
        if (::layout2.isInitialized) layout2.visibility = View.GONE
        if (::layout3.isInitialized) layout3.visibility = View.GONE
        if (::layout4.isInitialized) layout4.visibility = View.GONE
        if (::layout6.isInitialized) layout6.visibility = View.GONE
        if (::layout7.isInitialized) layout7.visibility = View.GONE
        if (::layout8.isInitialized) layout8.visibility = View.GONE
    }

    fun showAll() {
        if (::layout1.isInitialized) layout1.visibility = View.VISIBLE
        if (::layout2.isInitialized) layout2.visibility = View.VISIBLE
        if (::layout3.isInitialized) layout3.visibility = View.VISIBLE
        if (::layout4.isInitialized) layout4.visibility = View.VISIBLE
        if (::layout6.isInitialized) layout6.visibility = View.VISIBLE
        if (::layout7.isInitialized) layout7.visibility = View.VISIBLE
        if (::layout8.isInitialized) layout8.visibility = View.VISIBLE
    }

    fun connectCoaster() {
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            val userInventoryBaseModels: MutableList<UserInventoryBaseModel> =
                AppDatabase.getDatabase(
                    requireActivity()
                )?.userInventoryBaseDao()?.allCurated!!
            val userInventoryMixerModels: MutableList<UserInventoryMixerModel> =
                AppDatabase.getDatabase(
                    requireActivity()
                )?.userInventoryMixerDao()?.allCurated!!

            if (userInventoryBaseModels.isNotEmpty() || userInventoryMixerModels.isNotEmpty()) {
                lblAddIngredients.visibility = View.GONE
                txtSetmybar.text = "Add Ingredients to My Bar"

            } else {
                lblAddIngredients.visibility = View.VISIBLE
                txtSetmybar.text = "Setup My Bar"
            }
            layout7.visibility = View.GONE
            setupMyBarBtn.visibility = View.VISIBLE
            layoutExplorCocktails.visibility = View.VISIBLE
        } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            val stationModelList =
                AppDatabase.getDatabase(requireContext())!!.stationDao().all
            if (stationModelList.isEmpty()) {
                lblAddIngredients.visibility = View.VISIBLE
                txtSetmybar.text = "Setup Stations"
            } else {
                lblAddIngredients.visibility = View.VISIBLE
                txtSetmybar.text = "Add Ingredients to Stations"
            }
            setupMyBarBtn.visibility = View.VISIBLE
        } else {
            setupMyBarBtn.visibility = View.GONE
            layoutExplorCocktails.visibility = View.GONE
            layout7.visibility = View.VISIBLE
        }
        setupMyBarBtn.setOnClickListener {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                val intent = Intent(requireActivity(), StationActivity::class.java)
                requireActivity().startActivity(intent)
            } else {
                val intent = Intent(requireActivity(), MyBarActivity::class.java)
                intent.putExtra(Constants.isFromControlCenter, true)
                requireActivity().startActivity(intent)
            }
            //     (activity as? HomeActivity)?.navigateToCraftParent()
        }
    }

    fun logEvent(
        context: Context,
        eventName: String,
        properties: Map<String, String>? = null
    ) {
        val values: MutableMap<String, Any> = properties
            ?.mapValues { it.value }
            ?.toMutableMap()
            ?: mutableMapOf()

        AppsFlyerLib.getInstance().logEvent(
            context,
            eventName,
            values
        )
    }
}