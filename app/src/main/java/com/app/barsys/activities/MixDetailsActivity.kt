package com.app.barsys.activities

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.CocktailsFragment
import com.app.barsys.fragments.IngredientsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsysInstacartModelForMixlist
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BarsysInstacartCall
import com.app.barsys.utils.Constants.ZipCodeCall
import com.app.barsys.utils.EditTextBackEvent
import com.bumptech.glide.Glide
import com.google.android.material.slider.Slider
import com.google.gson.JsonElement

class MixDetailsActivity : BaseActivity(), View.OnClickListener, ResponseInterface {
    private lateinit var tvCocktails: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvTitle: TextView
    private lateinit var mixDetailsViewPager: ViewPager
    private lateinit var ivBanner: ImageView
    private lateinit var backImg: ImageView
    private lateinit var shareImageView: ImageView
    private lateinit var bottomOptionLayout: RelativeLayout
    private lateinit var btnBuyWithInstacart: TextView
    private lateinit var servingsSlider: Slider

    //    private lateinit var servingsSlider: SeekBar
    private lateinit var tvServingsIndicator: TextView
    private var playListId = 0
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private var isFromMyMixList: Boolean? = null
    private var playListImg: String? = null
    private var description: String? = null
    private var zipCodeText: String? = null
    private lateinit var zipDialog: Dialog
    private var servings: Float = 10F

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mix_details)
        activity = this
        init()
    }

    private fun init() {
        tvCocktails = findViewById(R.id.tvCocktails)
        tvIngredients = findViewById(R.id.tvIngredients)
        tvTitle = findViewById(R.id.titleTv)
        mixDetailsViewPager = findViewById(R.id.recipeViewPager)
        ivBanner = findViewById(R.id.ivBanner)
        backImg = findViewById(R.id.backImg)
        shareImageView = findViewById(R.id.shareImageView)
        bottomOptionLayout = findViewById(R.id.bottomOptionLayout)
        btnBuyWithInstacart = findViewById(R.id.btnBuyWithInstacart)
        servingsSlider = findViewById(R.id.servingsSlider)
        tvServingsIndicator = findViewById(R.id.tvServingsIndicator)
        getIntentInfo()
        setClickListeners()
        setViewPagerButtons()
        setData()
    }

    private fun getIntentInfo() {
        playListId = intent.getIntExtra("playListId", 0)
        isFromMyMixList = intent.getBooleanExtra("isFromMyMixList", false)
        Log.d(
            "TAG",
            "getIntentInfo: $playListId, $isFromMyMixList, token: ${Config.getPrefString(Constants.authToken)}"
        )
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
            tvServingsIndicator.text = String.format("%d", servings.toInt())
        }
//        val step = 10f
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
                createDyanmicLinkForAll(
                    playListId,
                    "mixlist",
                    name,
                    description = if (isFromMyMixList!! || description.isNullOrEmpty()) "" else description!!,
                    playListImg!!,
                    this
                )
            }

            R.id.btnBuyWithInstacart -> {
                showZipDialog(0)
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
        val userPN = Config.getPrefString(Constants.phoneNumber)
        val userCC = userPN!!.substring(0, userPN.length - 10)
        if (userCC != "+1") {
            bottomOptionLayout.visibility = View.GONE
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
                        recipeModels.add(setCustomRecipeData(rIds))
                    }
                }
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
            }
        }
    }

    private fun setCustomRecipeData(recipeId: Int): RecipeModel {
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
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

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(CocktailsFragment(playListId, recipeModels))
        fragmentAdapter.addFragment(IngredientsFragment(playListId, recipeModels))
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixDetailsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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
                        this,
                        BarsysInstacartModelForMixlist(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            playListId,
                            isFromMyMixList!!
                        ),
                        null,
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
                        this,
                        BarsysInstacartModelForMixlist(
                            servings.toInt(),
                            this.getString(R.string.goBack),
                            playListId,
                            isFromMyMixList!!
                        ),
                        null,
                        BarsysInstacartCall
                    )
                }
            }
        }
        zipDialog.show()
    }
}