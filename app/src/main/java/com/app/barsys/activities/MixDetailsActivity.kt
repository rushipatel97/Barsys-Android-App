package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.BuildConfig
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.CocktailsFragment
import com.app.barsys.fragments.IngredientsFragment
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide


class MixDetailsActivity : BaseActivity(), View.OnClickListener {
    private lateinit var tvCocktails: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvTitle: TextView
    private lateinit var mixDetailsViewPager: ViewPager
    private lateinit var ivBanner: ImageView
    private lateinit var backImg: ImageView
    private lateinit var shareImageView: ImageView
    private var playListId = 0
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()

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
        setClickListeners()
        setViewPagerButtons()
        setData()
    }

    private fun setClickListeners() {
        backImg.setOnClickListener(this)
        shareImageView.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when(v!!.id) {
            R.id.backImg -> finish()
            R.id.shareImageView -> {
//                val sendIntent = Intent()
//                sendIntent.setAction(Intent.ACTION_SEND)
//                sendIntent.putExtra(
//                    Intent.EXTRA_TEXT,
//                    "Hey check out my app at: https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID
//                )
//                sendIntent.setType("text/plain")
//                startActivity(sendIntent)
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
        playListId = intent.getIntExtra("playListId", 0)
        val isFromMyMixList = intent.getBooleanExtra("isFromMyMixList", false)
        if (isFromMyMixList) {
            val recipeIds = AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()?.getAllIds(
                playListId, Config.getPrefInt(
                    Constants.userId
                )
            )
            tvTitle.text = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getName(playListId)
            val playListImg = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getPlayListImage(playListId)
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
            val desc = AppDatabase.getDatabase(this)?.playlistDao()?.getDescription(playListId)
            val playListImg = AppDatabase.getDatabase(this)?.playlistDao()?.getPlayListImage(playListId)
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

}