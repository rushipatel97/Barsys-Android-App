package com.app.barsys.activities

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.RecipeDetailsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.PostShareModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.PostShareApiCall
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class RecipeActivity : BaseActivity(), ProgressListener, ConnectionListener {

    private lateinit var backImg: ImageView
    private lateinit var addMixListImg: ImageView
    private lateinit var moreImg: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var craftTv: TextView
    private lateinit var aboutTv: TextView
    private lateinit var recipeTv: TextView
    private lateinit var recipeViewPager: ViewPager
    private lateinit var recipeModel: RecipeModel
    private var isCustom = false
    var recipeId = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe)

        activity = this
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)
        recipeId = intent.getIntExtra("recipeId", 0)
        isCustom = intent.getBooleanExtra("isCustom", false)
        if (isCustom) {
            setCustomRecipeData()
            init()
            setLocalBroadCast()
            statsEventApiCall(0, recipeModel.id, 2)
            return
        } else {
            recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!
            recipeModel.curatedIngredientsGarnishModels =
                (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                    ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
            statsEventApiCall(recipeModel.id, 0, 2)
        }

        recipeModel = Config.getRecipe(this, recipeModel)

        init()
        setLocalBroadCast()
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
                val intent = Intent()
                intent.putExtra("tab", 2)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("fromRecipeDetails", true)
                intent.putExtra("isCustom", isCustom)
                setResult(RESULT_OK, intent)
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
                curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                curatedMixer.requiredExtra = mixer.requiredExtra
                garnishes.add(curatedMixer)
            }

        }
        recipeModel.curatedIngredientsGarnishModels = garnishes
    }

    private fun init() {
        val imageViewPager = findViewById<ImageView>(R.id.imageViewPager)
        val titleTv = findViewById<TextView>(R.id.titleTv)
        val drinkByTextView = findViewById<TextView>(R.id.drinkByTextView)
        val shareImageView = findViewById<ImageView>(R.id.shareImageView)

        backImg = findViewById(R.id.backImg)
        likeImg = findViewById(R.id.likeImg)
        aboutTv = findViewById(R.id.aboutTv)
        recipeTv = findViewById(R.id.recipeTv)
        craftTv = findViewById(R.id.craftTv)
        moreImg = findViewById(R.id.moreImg)
        addMixListImg = findViewById(R.id.addMixListImg)
        recipeViewPager = findViewById(R.id.recipeViewPager)
        val customizeImageView = findViewById<ImageView>(R.id.customizeImageView)

        backImg.setOnClickListener {
            finish()
        }

        customizeImageView.setOnClickListener {

            /* val intent = Intent(this, SaveDrinkActivity::class.java)
             intent.putExtra("recipeId", recipeModel.id)
             intent.putExtra("fromRecipeDetails", true)
             intent.putExtra("isCustom", isCustom)
             startActivityForResult(intent, Constants.MoreOptionRequestCode)*/
            val intent = Intent()
            intent.putExtra("tab", 2)
            intent.putExtra("recipeId", recipeModel.id)
            intent.putExtra("fromRecipeDetails", true)
            intent.putExtra("isCustom", isCustom)
            setResult(RESULT_OK, intent)
            finish()
        }

        shareImageView.setOnClickListener {
            if (isCustom) {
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
            }

            val fkUserId: Int = getPrefInt(userId)
            val postShareModel = PostShareModel(fkUserId, recipeModel.id, "2")
            postShare(this, postShareModel, PostShareApiCall)
        }

        likeImg.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (recipeModel.likedByYou == 1) {
                recipeModel.likedByYou = 0
                if (isCustom) {
                    likeUnlikeModel = LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                } else {
                    likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
                }

            } else {
                recipeModel.likedByYou = 1
                if (isCustom) {
                    likeUnlikeModel = LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                } else {
                    likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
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
            if (mBindedService != null && mBindedService!!.btConnect) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    val stationModelList =
                        AppDatabase.getDatabase(this)!!.stationDao().all
                    var isItemAvailable = false
                    var isIngredientsQtyAvailable = false
                    var isMixerQtyAvailable = false
                    if (stationModelList.isNotEmpty()) {
                        val filteredIngredients = recipeModel.curatedIngredientsBaseModels.filter {
                            it.fkIngredientBase != 0
                        }
                        /*for (station in stationModelList) {
                            isItemAvailable = Constants.isStationInIngredientsList(
                                recipeModel.curatedIngredientsBaseModels,
                                station
                            )
                            if (!isItemAvailable) {
                                isItemAvailable = Constants.isStationInMixerList(
                                    recipeModel.curatedMixersBaseModels,
                                    station
                                )
                            }

                        }*/

                        if (filteredIngredients.isNotEmpty()) {
                            for (liquor in filteredIngredients) {
                                isItemAvailable = Constants.isStationInIngredientsList(
                                    stationModelList as ArrayList<StationModel>,
                                    liquor
                                )
                            }
                        }

                        if (recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                isItemAvailable = Constants.isStationInMixerList(
                                    stationModelList as ArrayList<StationModel>,
                                    mixer
                                )
                            }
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

                        if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                            val intent = Intent(this, PouringActivity::class.java)
                            intent.putExtra("recipeId", recipeModel.id)
                            startActivityForResult(intent, Constants.MoreOptionRequestCode)
                        } else {
                            if (!isItemAvailable) {
                                showToast("Ingredients not available into station")
                            } else {
                                showToast("Ingredients Quantity not much available into station")
                            }

                        }
                    } else {
                        showToast("Please Add Ingredients into station")
                    }
                } else {
                    val intent = Intent(this, PouringActivity::class.java)
                    intent.putExtra("recipeId", recipeModel.id)
                    startActivityForResult(intent, Constants.MoreOptionRequestCode)
                }

            } else {
                showToast("Device not connected")
            }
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
            val customDialog = MoreOptionCustomDialog(this, moreImg)
            customDialog.show()
        }
        addMixListImg.setOnClickListener {
            val count = AppDatabase.getDatabase(this)!!.userPlaylistDao().count
            if (count > 0) {
                val intent = Intent(this, AllMixListActivity::class.java)
                intent.putExtra("position", 1)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            } else {
                val intent = Intent(this, CreateEditMixListActivity::class.java)
                intent.putExtra("isFromEdit", false)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("isFromRecipe", true)
                intent.putExtra("isCustom", isCustom)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }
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

    private class ViewPagerAdapter constructor(manager: FragmentManager) :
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

    }

    override fun onProgress(progress: Int, text: String) {
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister the BroadcastReceiver
        unregisterReceiver(customRecipeBroadcastReceiver)
    }
}