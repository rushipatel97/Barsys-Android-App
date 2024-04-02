package com.app.barsys.activities

import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.fragments.CraftFragment
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.fragments.ExploreFragment
import com.app.barsys.fragments.MyBarFragment
import com.app.barsys.fragments.SearchFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.IngredientsBrand
import com.app.barsys.models.IngredientsBrand.Companion.getIngredientsBrand
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.PlayListCategoryModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.dismissCustomProgress
import com.app.barsys.utils.Constants.GetBlogs
import com.app.barsys.utils.Constants.GetExploreVideos
import com.app.barsys.utils.Constants.IngredientsBrandCall
import com.app.barsys.utils.Constants.PlayListApiCall
import com.app.barsys.utils.Constants.RecipeApiCall
import com.app.barsys.utils.Constants.UserMixlogists
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.NonSwipeableViewPager
import com.devhoony.lottieproegressdialog.LottieProgressDialog
import com.google.gson.JsonElement

class HomeActivity : BaseActivity(), ResponseInterface, DrawerLayout.DrawerListener {
    private lateinit var viewPager: NonSwipeableViewPager
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var imageView5: ImageView
    private lateinit var close_img: ImageView
    private lateinit var right_arrow_device: ImageView
    private lateinit var bluetoothIv: ImageView
    private lateinit var deviceIcon: ImageView
    private lateinit var tabTextView1: TextView
    private lateinit var tabTextView2: TextView
    private lateinit var tabTextView3: TextView
    private lateinit var tabTextView4: TextView
    private lateinit var tabTextView5: TextView
    private lateinit var deviceInfoTv: TextView
    private lateinit var deviceTv: TextView
    private lateinit var device_layout: RelativeLayout
    private lateinit var settings_layout: RelativeLayout
    private lateinit var my_drink_layout: LinearLayout
    private lateinit var mixlist_layout: LinearLayout
    private lateinit var favorite_layout: LinearLayout
    private lateinit var fileProgressDialog: LottieProgressDialog
    private lateinit var myProgressDialog: MyProgressDialog
    private var isFromOpen: Boolean = false
    private var ifFromVersion: Boolean = false
    private var versionCount = 0
    private var apiCount = 0
    private var totalApisCalled = 20
    private lateinit var bottomView: LinearLayout
    private lateinit var drawerLayout: DrawerLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        init()
        /*if (!isDestroyed) {
            setViewPager()
            setTab(3)
        }*/

         if (!isNetworkConnected(this)) {
             if (!isDestroyed) {
                 setViewPager()
                 setTab(3)
             }
         } else {
             fileProgressDialog = Config.customProgressBar(this)

             isFromOpen = true
             versionCount = 6
             getExploreVideos(this, GetExploreVideos)
             getBlogs(this, GetBlogs)
             getRecipeApicall(this, RecipeApiCall)
             getAllplaylist(this, PlayListApiCall)
             getMixologists(this, UserMixlogists)
             brandApicall(this, IngredientsBrandCall)
             setTab(3)
         }

    }

    private fun init() {
        initDrawer()
        viewPager = findViewById(R.id.viewPager)


        val homeView: View = findViewById(R.id.homeView)
        val createView: View = findViewById(R.id.createView)
        val exploreView: View = findViewById(R.id.exploreView)
        val myBarView: View = findViewById(R.id.myBarView)
        val moreView: View = findViewById(R.id.moreView)
        bottomView = findViewById(R.id.bottomView)

        homeView.setOnClickListener {
            setTab(1)
        }
        createView.setOnClickListener {
            setTab(2)
        }
        exploreView.setOnClickListener {
            setTab(3)
        }
        myBarView.setOnClickListener {
            setTab(4)
        }
        moreView.setOnClickListener {
            setTab(5)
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

        tabTextView1.setText("Craft")
        tabTextView2.setText("Create")
        tabTextView3.setText("Explore")
        tabTextView4.setText("MyBar")
        tabTextView5.setText("Search")
    }

    private fun initDrawer() {
        val helpImg = findViewById<ImageView>(R.id.helpImg)
        val help_right_arrow = findViewById<ImageView>(R.id.help_right_arrow)
        val infoImg = findViewById<ImageView>(R.id.infoImg)
        val settingsImg = findViewById<ImageView>(R.id.settingsImg)
        val privacy_right_arrow = findViewById<ImageView>(R.id.privacy_right_arrow)
        val settings_right_arrow = findViewById<ImageView>(R.id.settings_right_arrow)
        val helpTv = findViewById<TextView>(R.id.helpTv)
        val privacyTv = findViewById<TextView>(R.id.privacyTv)
        val settingsTv = findViewById<TextView>(R.id.settingsTv)
        val systemResetTv = findViewById<TextView>(R.id.systemResetTv)
        val helpDetailsLayout = findViewById<RelativeLayout>(R.id.helpDetailsLayout)
        val help_layout = findViewById<RelativeLayout>(R.id.help_layout)
        val settingsDetailsLayout = findViewById<RelativeLayout>(R.id.settingsDetailsLayout)
        val privacy_legal_layout = findViewById<RelativeLayout>(R.id.privacy_legal_layout)
        val privacyDetailsLayout = findViewById<RelativeLayout>(R.id.privacyDetailsLayout)
        val about_barsys_layout = findViewById<RelativeLayout>(R.id.about_barsys_layout)
        val aboutBarsysDetailsLayout = findViewById<RelativeLayout>(R.id.aboutBarsysDetailsLayout)
        val barsysImg = findViewById<ImageView>(R.id.barsysImg)
        val right_arrow_about = findViewById<ImageView>(R.id.right_arrow_about)
        val aboutBarsysTv = findViewById<TextView>(R.id.aboutBarsysTv)
        val preferenceTv = findViewById<TextView>(R.id.preferenceTv)
        val yourProfileTv = findViewById<TextView>(R.id.yourProfileTv)
        val userNameLayout = findViewById<RelativeLayout>(R.id.userNameLayout)
        val store_layout = findViewById<LinearLayout>(R.id.store_layout)

        close_img = findViewById(R.id.close_img)
        deviceIcon = findViewById(R.id.deviceIcon)
        bluetoothIv = findViewById(R.id.bluetoothIv)
        right_arrow_device = findViewById(R.id.right_arrow_device)
        device_layout = findViewById(R.id.device_layout)
        my_drink_layout = findViewById(R.id.my_drink_layout)
        settings_layout = findViewById(R.id.settings_layout)
        mixlist_layout = findViewById(R.id.mixlist_layout)
        favorite_layout = findViewById(R.id.favorite_layout)
        drawerLayout = findViewById(R.id.drawer_layout)
        deviceInfoTv = findViewById(R.id.deviceInfoTv)
        deviceTv = findViewById(R.id.deviceTv)

        drawerLayout.addDrawerListener(this)
        close_img.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
        }
        deviceInfoTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            openDialog()
        }
        preferenceTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, PreferenceActivity::class.java)
            startActivity(intent)
        }
        yourProfileTv.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        userNameLayout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        device_layout.setOnClickListener {
            if (deviceInfoTv.visibility == View.GONE) {
                bluetoothIv.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                deviceIcon.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                right_arrow_device.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                right_arrow_device.rotation = 90f
                deviceTv.setTextColor(getColor(R.color.like_color))
                deviceInfoTv.visibility = View.VISIBLE
                deviceIcon.visibility = View.VISIBLE
                systemResetTv.visibility = View.VISIBLE
            } else {
                deviceInfoTv.visibility = View.GONE
                deviceIcon.visibility = View.GONE
                systemResetTv.visibility = View.GONE
                bluetoothIv.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                deviceIcon.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                right_arrow_device.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                right_arrow_device.rotation = 0f
                deviceTv.setTextColor(getColor(R.color.white))
            }

        }
        help_layout.setOnClickListener {
            if (helpDetailsLayout.visibility == View.GONE) {
                helpImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                help_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                help_right_arrow.rotation = 90f
                helpTv.setTextColor(getColor(R.color.like_color))
                helpDetailsLayout.visibility = View.VISIBLE
            } else {
                helpDetailsLayout.visibility = View.GONE
                helpImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                help_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                help_right_arrow.rotation = 0f
                helpTv.setTextColor(getColor(R.color.white))
            }

        }
        settings_layout.setOnClickListener {
            if (settingsDetailsLayout.visibility == View.GONE) {
                settingsImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                settings_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                settings_right_arrow.rotation = 90f
                settingsTv.setTextColor(getColor(R.color.like_color))
                settingsDetailsLayout.visibility = View.VISIBLE
            } else {
                settingsDetailsLayout.visibility = View.GONE
                settingsImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                settings_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                settings_right_arrow.rotation = 0f
                settingsTv.setTextColor(getColor(R.color.white))
            }

        }
        privacy_legal_layout.setOnClickListener {
            if (privacyDetailsLayout.visibility == View.GONE) {
                infoImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                privacy_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                privacy_right_arrow.rotation = 90f
                privacyTv.setTextColor(getColor(R.color.like_color))
                privacyDetailsLayout.visibility = View.VISIBLE
            } else {
                privacyDetailsLayout.visibility = View.GONE
                infoImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                privacy_right_arrow!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                privacy_right_arrow.rotation = 0f
                privacyTv.setTextColor(getColor(R.color.white))
            }

        }
        about_barsys_layout.setOnClickListener {
            if (aboutBarsysDetailsLayout.visibility == View.GONE) {
                barsysImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                right_arrow_about!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.like_color))
                right_arrow_about.rotation = 90f
                aboutBarsysTv.setTextColor(getColor(R.color.like_color))
                aboutBarsysDetailsLayout.visibility = View.VISIBLE
            } else {
                aboutBarsysDetailsLayout.visibility = View.GONE
                barsysImg!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                right_arrow_about!!.imageTintList =
                    ColorStateList.valueOf(resources.getColor(R.color.white))
                right_arrow_about.rotation = 0f
                aboutBarsysTv.setTextColor(getColor(R.color.white))
            }

        }
        my_drink_layout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, MyDrinksActivity::class.java)
            startActivity(intent)
        }

        mixlist_layout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, AllMixListActivity::class.java)
            startActivity(intent)
        }
        favorite_layout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
            val intent = Intent(this, MyFavoritesActivity::class.java)
            startActivity(intent)
        }
    }

    private fun openDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_choose_device)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val barsys_coaster_layout = dialog.findViewById<LinearLayout>(R.id.barsys_coaster_layout)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        barsys_coaster_layout.setOnClickListener {
            dialog.dismiss()
            openDialog2()
        }

        dialog.show()
    }

    private fun openDialog2() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_listing)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val backImageView = dialog.findViewById<ImageView>(R.id.backImageView)

        backImageView.setOnClickListener {
            dialog.dismiss()
            openDialog()
        }
        closeImageView.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun setViewPager() {
        val fragmentAdapter = ViewPagerAdapter(
            supportFragmentManager
        )

        fragmentAdapter.addFragment(CraftFragment())
        fragmentAdapter.addFragment(CreateFragment())
        fragmentAdapter.addFragment(ExploreFragment())
        fragmentAdapter.addFragment(MyBarFragment())
        fragmentAdapter.addFragment(SearchFragment())
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 5

        viewPager.setCurrentItem(0, false)
    }

    fun setTab(whichTab: Int) {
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
                resources, R.drawable.barsys_img, null
            )
        )
        imageView4.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.my_bar_img, null
            )
        )
        imageView5.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.more_img, null
            )
        )
        tabTextView1.setTextColor(resources.getColor(R.color.white))
        tabTextView2.setTextColor(resources.getColor(R.color.white))
        tabTextView3.setTextColor(resources.getColor(R.color.white))
        tabTextView4.setTextColor(resources.getColor(R.color.white))
        tabTextView5.setTextColor(resources.getColor(R.color.white))

        imageView1.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView5.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))

        if (whichTab == 1) {
            viewPager.setCurrentItem(0, false)
            imageView1.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.home_img, null
                )
            )
            imageView1!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView1!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            ExploreFragment().pauseVideo()
        } else if (whichTab == 2) {
            viewPager!!.setCurrentItem(1, false)
            imageView2!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.create_img_red, null
                )
            )
            tabTextView2!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            ExploreFragment().pauseVideo()
        } else if (whichTab == 3) {
            viewPager!!.setCurrentItem(2, false)
            imageView3!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.barsys_img, null
                )
            )
            imageView3!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView3!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            ExploreFragment().playAgainVideo()
        } else if (whichTab == 4) {
            viewPager!!.setCurrentItem(3, false)
            imageView4!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.my_bar_img, null
                )
            )
            imageView4!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView4!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            ExploreFragment().pauseVideo()
        } else if (whichTab == 5) {
            viewPager!!.setCurrentItem(4, false)
            imageView5!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources, R.drawable.more_img, null
                )
            )
            imageView5!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView5!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
            ExploreFragment().pauseVideo()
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

        override fun getPageTitle(position: Int): CharSequence? {
            return null
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(GetExploreVideos, ignoreCase = true)) {
            val exploreVideoModels: ArrayList<ExploreVideoModel> =
                ExploreVideoModel.getAllExploreVideos(jsonElement!!)
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.insertAll(exploreVideoModels)
            incrementApiCall()
        } else if (tag.equals(GetBlogs, ignoreCase = true)) {
            val blogsModels: ArrayList<BlogsModel> = BlogsModel.getBlogs(jsonElement!!)
            AppDatabase.getDatabase(this)!!.blogsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.blogsDao()!!.insertAll(blogsModels)

            incrementApiCall()
        } else if (tag.equals(RecipeApiCall, ignoreCase = true)) {
            val recipeModels: ArrayList<RecipeModel> = RecipeModel.getAllRecipe(jsonElement!!)
            AppDatabase.getDatabase(this)!!.recipeDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.recipeDao()!!.insertAll(recipeModels)

            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!.deleteAll()
            val ingre: ArrayList<CuratedIngredientsBaseModel> =
                ArrayList<CuratedIngredientsBaseModel>()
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
        } else if (tag.equals(PlayListApiCall, ignoreCase = true)) {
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
                    playListCategoryModel.fkRecipeDisp = playLists[i].recipes.get(k)
                    ingredients.add(playListCategoryModel)
                }
                AppDatabase.getDatabase(this)!!.playListRecipeDao()!!.insertAll(ingredients)
            }

            incrementApiCall()
        } else if (tag.equals(UserMixlogists, ignoreCase = true)) {
            val mixologistModels: ArrayList<MixologistModel> =
                MixologistModel.getMixologists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.insertAll(mixologistModels)

            incrementApiCall()
        } else if (tag.equals(IngredientsBrandCall, ignoreCase = true)) {
            val ingredients: ArrayList<IngredientsBrand> = getIngredientsBrand(jsonElement!!)
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.insertAll(ingredients)

            incrementApiCall()
        }
    }

    fun incrementApiCall() {
        apiCount += 1
        if (isFromOpen && apiCount == versionCount) {
            isFromOpen = false
            if (!isDestroyed) {
                setViewPager()
                setTab(3)
            }
            if (fileProgressDialog != null) {
                dismissCustomProgress(fileProgressDialog, this@HomeActivity)
                Handler(Looper.getMainLooper()).postDelayed({
                    fileProgressDialog
                }, 100)
            } else {
                if (!isDestroyed && !isFinishing && myProgressDialog != null && myProgressDialog.isShowing) {
                    myProgressDialog.dismiss()
                }
            }
        } else if (ifFromVersion && apiCount == versionCount) {
        } else if (apiCount == totalApisCalled) {
        }
    }

    override fun onDrawerSlide(drawerView: View, slideOffset: Float) {

    }

    override fun onDrawerOpened(drawerView: View) {
        // ExploreFragment().pauseVideo()
    }

    override fun onDrawerClosed(drawerView: View) {
        //ExploreFragment().playAgainVideo()
    }

    override fun onDrawerStateChanged(newState: Int) {
    }

    public fun callDrawerMethod(){
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END)
                ExploreFragment().playAgainVideo()
            } else {
                drawerLayout.openDrawer(GravityCompat.END)
            }
    }
}