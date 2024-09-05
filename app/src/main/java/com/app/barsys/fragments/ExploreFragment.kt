package com.app.barsys.fragments

import android.Manifest
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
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
import com.app.barsys.activities.BarsAndMixologistsListActivity
import com.app.barsys.activities.BlogListActivity
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.ExploreRecipeActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.adapter.CrowdFavoriteAdapter
import com.app.barsys.adapter.ExploreRecipeAdapter
import com.app.barsys.adapter.MedyoOptionAdapter
import com.app.barsys.adapter.MixologistAdapter
import com.app.barsys.adapter.ProductsAdapter
import com.app.barsys.adapter.VideoCarouselAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachinesDialog
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.AudioFocusManager
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.NOTIFICATION_PERMISSION_REQUEST_CODE
import com.app.barsys.utils.CustomPageTransformer

class ExploreFragment : Fragment() {

    private lateinit var videoViewPager: ViewPager2
    private lateinit var titleTextView: TextView
    private lateinit var dotsIndicatorLayout: LinearLayout
    private lateinit var optionlayoutOne: RelativeLayout
    private lateinit var optionLayoutTwo: RelativeLayout
    private lateinit var optionLayoutThree: RelativeLayout
    private lateinit var optionLayoutFour: RelativeLayout
    private lateinit var optionLayoutFive: RelativeLayout
    private lateinit var optionLayoutSix: RelativeLayout
    private lateinit var optionLayoutSeven: RelativeLayout
    private lateinit var recyclerViewOne: RecyclerView
    private lateinit var recyclerViewTwo: RecyclerView
    private lateinit var recyclerViewThree: RecyclerView
    private lateinit var recyclerViewFour: RecyclerView
    private lateinit var recyclerViewFive: RecyclerView
    private lateinit var recyclerViewSix: RecyclerView
    private lateinit var recyclerViewSeven: RecyclerView
    private lateinit var layout1: View
    private lateinit var layout2: View
    private lateinit var layout3: View
    private lateinit var layout4: View
    private lateinit var layout5: View
    private lateinit var layout6: View
    private lateinit var layout7: View
    private lateinit var layoutTitleTextOne: TextView
    private lateinit var layoutTitleTextTwo: TextView
    private lateinit var layoutTitleTextThree: TextView
    private lateinit var seeAllLayout: RelativeLayout
    private lateinit var seeAllLayoutMixologist: RelativeLayout
    private lateinit var seeAllLayoutCrowd: RelativeLayout
    private lateinit var seeAllLayoutBlogPost: RelativeLayout
    private lateinit var seeAllLayoutMedyo: RelativeLayout
    private lateinit var layoutTitleTextFour: TextView
    private lateinit var layoutTitleTextFive: TextView
    private lateinit var layoutTitleTextSix: TextView
    private lateinit var layoutTitleTextSeven: TextView
    private lateinit var mainScrollView: ScrollView
    private var exploreVideoModels: List<ExploreVideoModel> = ArrayList()
    private lateinit var soundImg: ImageView
    private var isSoundOn = false
    private lateinit var likeImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private var isLike = false
    private var lastPosition = 0
    private var isPlayingVideo1 = true
    private var videoCarouselAdapter: VideoCarouselAdapter? = null
    private var buttonPressCount = 0
    private val requiredPressCount = 5
    private val timeWindowMillis = 3000L
    private var lastButtonPressTime: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_explore, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)

        setVideoViewPager()
        setupIndicator()
        setBlogPostLayout()
        setCrowdFavorites()
        setExploreRecipes()
        setBarsysMixologist()
        setBrandRecipe()
        setMedyoData()
        //setBars()
        playAndPauseVideoByScroll()

    }

    private fun init(view: View) {
        videoViewPager = view.findViewById(R.id.imageViewPager)
        titleTextView = view.findViewById(R.id.titleTextView)
        dotsIndicatorLayout = view.findViewById(R.id.dots_indicator_layout)
        mainScrollView = view.findViewById(R.id.mainScrollView)
        soundImg = view.findViewById(R.id.sound_img)
        val barsysImg: ImageView = view.findViewById(R.id.barsysImg)
        layout1 = view.findViewById(R.id.layout1) // BlogPost
        layout2 = view.findViewById(R.id.layout2) // Crowd Favorites
        layout3 = view.findViewById(R.id.layout3) // MixLists
        layout4 = view.findViewById(R.id.layout4) // Barsys Mixologist
        layout5 = view.findViewById(R.id.layout5) // Products
        layout6 = view.findViewById(R.id.layout6) // Bars
        layout7 = view.findViewById(R.id.layout7) // Medyo(Explore Recipes)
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
        layoutTitleTextOne = layout1.findViewById(R.id.layoutTitleText)
        layoutTitleTextTwo = layout2.findViewById(R.id.layoutTitleText)
        layoutTitleTextThree = layout3.findViewById(R.id.layoutTitleText)
        seeAllLayout = layout3.findViewById(R.id.seeAllLayout)
        seeAllLayoutMixologist = layout4.findViewById(R.id.seeAllLayout)
        seeAllLayoutMedyo = layout7.findViewById(R.id.seeAllLayout)
        layoutTitleTextFour = layout4.findViewById(R.id.layoutTitleText)
        layoutTitleTextFive = layout5.findViewById(R.id.layoutTitleText)
        layoutTitleTextSix = layout6.findViewById(R.id.layoutTitleText)
        layoutTitleTextSeven = layout7.findViewById(R.id.layoutTitleText)
        recyclerViewOne = layout1.findViewById(R.id.recyclerViewOne)
        seeAllLayoutBlogPost = layout1.findViewById(R.id.seeAllLayout)
        seeAllLayoutCrowd = layout2.findViewById<RelativeLayout>(R.id.seeAllLayout)
        recyclerViewTwo = layout2.findViewById(R.id.recyclerViewOne)
        recyclerViewThree = layout3.findViewById(R.id.recyclerViewOne)
        recyclerViewFour = layout4.findViewById(R.id.recyclerViewOne)
        val seeAllLayoutProducts = layout5.findViewById<RelativeLayout>(R.id.seeAllLayout)
        recyclerViewFive = layout5.findViewById(R.id.recyclerViewOne)
        recyclerViewSix = layout6.findViewById(R.id.recyclerViewOne)
        recyclerViewSeven = layout7.findViewById(R.id.recyclerViewOne)

        layout6.visibility = View.GONE
        seeAllLayoutProducts.visibility = View.GONE

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            (requireContext() as BaseActivity).startActivityForResult(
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
            if (activity is HomeActivity) {
                if (mBindedService != null && mBindedService!!.btConnect) {
                    openDeviceConnectedDialog()
                } else {
                    val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                    if (!bluetoothAdapter.isEnabled) {
                        openBluetoothOnPermissionDialog()
                    } else {
                        (activity as HomeActivity).openDialog()
                    }
                }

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
        isPlayingVideo1 = true
    }

    private fun openDeviceConnectedDialog() {
        val dialog = Dialog(requireContext(), R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connected)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val deviceImg = dialog.findViewById<ImageView>(R.id.deviceImg)
        val deviceTitle = dialog.findViewById<TextView>(R.id.deviceTitle)
        val deviceName = dialog.findViewById<TextView>(R.id.deviceName)
        val disconnectTv = dialog.findViewById<TextView>(R.id.disconnectTv)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }
        disconnectTv.setOnClickListener {
            dialog.dismiss()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                BluetoothService.mBindedService!!.disconnectble(requireActivity())
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (!(requireActivity() as HomeActivity).isDestroyed) {
                        BarsysApplication.whichDeviceSelect = -1
                        (requireActivity() as HomeActivity).updateViewPagerForMyBar()
                    }
                }
            }
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_device_img))
            deviceTitle.text = "Barsys360"
        }

        deviceName.text = Interchange.name

        dialog.show()
    }

    private fun openBluetoothOnPermissionDialog() {
        val dialog = Dialog(requireContext(), R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_bluetooth_permission)

        val enableTv = dialog.findViewById<TextView>(R.id.enableTv)

        enableTv.setOnClickListener {
            dialog.dismiss()
            BaseActivity.activity = (requireActivity() as HomeActivity)
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        BaseActivity.activity!!, Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        BaseActivity.activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                    )
                    return@setOnClickListener
                }
            }
            (requireActivity() as HomeActivity).startActivityForResult(enableBtIntent, 1)
        }

        dialog.show()
    }

    private val BLUETOOTH_PERMISSIONS_S1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf()
    }

    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect) {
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
                R.drawable.product_img_1,
                "Barsys 360",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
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
                R.drawable.product_img_3_new,
                "Barsys 2.0 +",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ProductsAdapter(productsList, requireContext())
        recyclerViewFive.layoutManager = layoutManager
        recyclerViewFive.adapter = readyAdapter
        recyclerViewFive.onFlingListener = null
    }

    private fun setMedyoData() {
        layoutTitleTextSeven.text = "Explore Recipes"
        seeAllLayoutMedyo.visibility = View.GONE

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

        val readyAdapter = MedyoOptionAdapter(productsList, requireContext())
        recyclerViewSeven.layoutManager = layoutManager
        recyclerViewSeven.adapter = readyAdapter
        recyclerViewSeven.onFlingListener = null
    }

    private fun setBarsysMixologist() {
        layoutTitleTextFour.text = "Bars & Mixologists"
        val mixologistModels: List<MixologistModel> = AppDatabase.getDatabase(requireActivity())!!
            .mixologistsDao()!!.all

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = MixologistAdapter(mixologistModels, requireContext(), true)
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewFour.layoutManager = layoutManager
        recyclerViewFour.adapter = readyAdapter
        recyclerViewFour.onFlingListener = null

        seeAllLayoutMixologist.setOnClickListener {
            val intent = Intent(context, BarsAndMixologistsListActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
    }

    private fun setExploreRecipes() {
        layoutTitleTextThree.text = "MixList"
        val playListCategoryModels: List<PlayListsTable> =
            AppDatabase.getDatabase(requireActivity())!!
                .playlistDao()!!.allLimit5

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeAdapter(playListCategoryModels, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewThree.layoutManager = layoutManager
        recyclerViewThree.adapter = readyAdapter
        recyclerViewThree.onFlingListener = null

        AnalyticsEvent().setPostCountFromRecyclerGridView(
            recyclerViewThree, requireContext(), null, playListCategoryModels,
            recyclerViewThree.layoutManager as LinearLayoutManager
        )

        seeAllLayout.visibility = View.VISIBLE
        seeAllLayout.setOnClickListener {
            val intent = Intent(context, ExploreRecipeActivity::class.java)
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
        if (videoCarouselAdapter == null) {
            setVideoViewPager()
            setupIndicator()
        } else {
            playAgainVideo()
        }

    }

    private fun setCrowdFavorites() {
        layoutTitleTextTwo.text = "Crowd Favorites"

        val crwodFav: List<RecipeModel> = AppDatabase.getDatabase(
            requireActivity()
        )!!.recipeDao()!!.crowdFav

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter =
            CrowdFavoriteAdapter(
                Config.getRecipes(requireActivity(), crwodFav),
                requireContext(),
                true
            )
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewTwo.layoutManager = layoutManager
        recyclerViewTwo.adapter = readyAdapter
        recyclerViewTwo.onFlingListener = null

        seeAllLayoutCrowd.setOnClickListener {
            val intent = Intent(requireActivity(), CrowdFavoritesListActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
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
        val blogsModels: List<BlogsModel> = AppDatabase.getDatabase(requireActivity())!!
            .blogsDao()!!.allDesc

        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = BlogPostAdapter(blogsModels, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewOne.layoutManager = layoutManager
        recyclerViewOne.adapter = readyAdapter
        recyclerViewOne.onFlingListener = null

        AnalyticsEvent().setPostCountFromRecyclerGridView(
            recyclerViewOne, requireContext(), blogsModels, null,
            recyclerViewOne.layoutManager as LinearLayoutManager
        )

        seeAllLayoutBlogPost.setOnClickListener {
            val intent = Intent(context, BlogListActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
    }

    private fun setupIndicator() {
        for (i in exploreVideoModels.indices) {
            val indicator = ImageView(context)
            val layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            layoutParams.setMargins(15, 0, 10, 0)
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

    private fun setVideoViewPager() {
        exploreVideoModels = AppDatabase.getDatabase(requireContext())!!.exploreVideosDao()!!.getAll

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
                videoCarouselAdapter!!.playVideo(position)
                videoCarouselAdapter!!.stopVideo(
                    previousPosition
                )
                titleTextView.text = exploreVideoModels[position].name
            }
        })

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

}