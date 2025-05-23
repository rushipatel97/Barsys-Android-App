package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.ViewPagerAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.PartyModeCocktailsFragment
import com.app.barsys.fragments.PartyModeIngredientsFragment
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.updateButtonBackgrounds
import com.app.barsys.utils.Constants
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.bumptech.glide.Glide
import com.google.gson.Gson

class PartyModeMixlistDetailsActivity : BaseActivity(), ConnectionListener {
    private lateinit var tvCocktails: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvTitle: TextView
    private lateinit var mixDetailsViewPager: ViewPager
    private lateinit var ivBanner: ImageView
    private lateinit var backImg: ImageView
    private lateinit var shareImageView: ImageView
    private lateinit var tvProceedToFillStations: TextView
    private var playListId: Int? = null
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private var isFromMyMixList: Boolean? = null
    private var playListImg: String? = null
    private lateinit var recipeModel: RecipeModel
    private lateinit var partyModeIngredientsFragment: PartyModeIngredientsFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_party_mode_mixlist_details)
        getIntentInfo()
        ConnectionReceiver.bindListener(this)
        init()
    }

    override fun onResume() {
        super.onResume()
        if (BarsysApplication.whichDeviceSelect == -1) {
            Config.bluetoothOff(this, HomeActivity::class.java)
        } else {
            ConnectionReceiver.bindListener(this)
        }
    }

    private fun init() {
        tvCocktails = findViewById(R.id.tvCocktails)
        tvIngredients = findViewById(R.id.tvIngredients)
        tvProceedToFillStations = findViewById(R.id.tvProceedToFillStations)
        tvTitle = findViewById(R.id.titleTv)
        mixDetailsViewPager = findViewById(R.id.recipeViewPager)
        ivBanner = findViewById(R.id.ivBanner)
        backImg = findViewById(R.id.backImg)
        shareImageView = findViewById(R.id.shareImageView)
        recipeModel = RecipeModel()
        setViewPagerButtons()
        clickListeners()
        setData()
    }

    private fun getIntentInfo() {
        if (intent != null) {
            if (intent.hasExtra(Constants.playListId)) {
                playListId = intent.getIntExtra(Constants.playListId, 0)
            }
            if (intent.hasExtra(Constants.isFromMyMixList)) {
                isFromMyMixList = intent.getBooleanExtra(Constants.isFromMyMixList, false)
            }
        }
    }

    private fun clickListeners() {
        backImg.setOnClickListener {
            finish()
        }
        tvProceedToFillStations.setOnClickListener {
            if (!checkPerishableIngredientsInStationsDialog()) {
                val bundle = Bundle()
                bundle.putParcelableArrayList(Constants.isSerializableExtra, partyModeIngredientsFragment.ingredientList)
                bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)
                val intent = Intent(this, StationActivity::class.java)
                intent.putExtra(Constants.bundleParams, bundle)
                startActivityForResult(intent, Constants.RESULT_CLOSE_ALL)
            }
        }
    }

    private fun setViewPagerButtons() {
        val buttons = listOf(tvCocktails, tvIngredients)
        setViewPager(mixDetailsViewPager, buttons)
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                mixDetailsViewPager.currentItem = index
                updateButtonBackgrounds(this, index, buttons)
            }
        }
        updateButtonBackgrounds(this, 0, buttons)
    }

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(this)?.buParentIngredientDao()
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

    private fun setData() {
        if (isFromMyMixList!!) {
            val recipeIds = AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()?.getAllIds(
                playListId!!, Config.getPrefInt(
                    Constants.userId
                )
            )
            tvTitle.text = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getName(playListId!!)
            playListImg =
                AppDatabase.getDatabase(this)?.userPlaylistDao()?.getPlayListImage(playListId!!)
            Glide.with(this).load(playListImg)
                .placeholder(R.drawable.craft_placeholder_img).into(ivBanner)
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
            }
        } else {
            val recipeIds = AppDatabase.getDatabase(this)?.playListRecipeDao()?.getAll(playListId!!)
            tvTitle.text = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId!!)
            playListImg =
                AppDatabase.getDatabase(this)?.playlistDao()?.getPlayListImage(playListId!!)
            Glide.with(this).load(playListImg)
                .placeholder(R.drawable.craft_placeholder_img).into(ivBanner)
            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds.fkRecipeDisp)?.let {
                        recipeModels.add(it)
                    }
                }
            }
        }
    }

    private fun setCustomRecipeData(recipeId: Int): RecipeModel? {
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)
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
                curatedMixer.fkIngredientBase = mixer.fkIngredientBase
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
                curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer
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
        partyModeIngredientsFragment = PartyModeIngredientsFragment(playListId!!, recipeModels)
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(PartyModeCocktailsFragment(playListId!!, recipeModels))
        fragmentAdapter.addFragment(partyModeIngredientsFragment)
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixDetailsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                updateButtonBackgrounds(this@PartyModeMixlistDetailsActivity, position, buttons)
            }

            override fun onPageScrollStateChanged(state: Int) {}
        })
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            BarsysApplication.bleManager = null
            BluetoothService.mBindedService = null
            BarsysApplication.whichDeviceSelect = -1
            Config.bluetoothOff(this, HomeActivity::class.java)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when(requestCode) {
            Constants.RESULT_CLOSE_ALL -> {
                val finAct = data?.getBooleanExtra("ABC", false)
                if (finAct != null) {
                    if (finAct) {
                        finish()
                    }
                }
            }
        }
    }
}