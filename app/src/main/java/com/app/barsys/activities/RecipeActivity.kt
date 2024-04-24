package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.RecipeDetailsFragment
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide

class RecipeActivity : BaseActivity(), ProgressListener, ConnectionListener {

    private lateinit var backImg: ImageView
    private lateinit var moreImg: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var craftTv: TextView
    private lateinit var aboutTv: TextView
    private lateinit var recipeTv: TextView
    private lateinit var recipeViewPager: ViewPager
    private lateinit var recipeModel: RecipeModel
    private var isCustom = false
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe)

        activity = this
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)
        /*        setOnResume()
                bluetoothClick()*/
        val recipeId = intent.getIntExtra("recipeId", 0)
        isCustom = intent.getBooleanExtra("isCustom", false)

        if (isCustom) {
            val userRecipeModel =
                AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!

            recipeModel = RecipeModel()
            recipeModel.name = userRecipeModel.name
            recipeModel.isCustom = 1
            recipeModel.id = userRecipeModel.id
            recipeModel.image = userRecipeModel.image
            recipeModel.description = userRecipeModel.description
            recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
            recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
            recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
            recipeModel.authorName = userRecipeModel.authorName

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()
            for (mixer in userRecipeModel.userCuratedMixersBaseModels) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.name = mixer.name
                mixers.add(curatedMixer)
            }
            recipeModel.curatedMixersBaseModels = mixers

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()
            for (mixer in userRecipeModel.userCuratedIngredientsBaseModels) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                if (mixer.baseQuantValue != null) {
                    curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                } else {
                    curatedMixer.baseQuantValue = 0.0
                }
                curatedMixer.name = mixer.name
                bases.add(curatedMixer)
            }
            recipeModel.curatedIngredientsBaseModels = bases


            val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()
            for (mixer in userRecipeModel.userCuratedIngredientsGarnishModels) {
                val curatedMixer = CuratedIngredientsGarnishModel()
                curatedMixer.id = mixer.id
                if (mixer.garnishQuantValue != null) {
                    curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                } else {
                    curatedMixer.garnishQuantValue = 0.0
                }

                if (mixer.garnishQuantMetric != null) {
                    curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                } else {
                    curatedMixer.garnishQuantMetric = 0
                }
                garnishes.add(curatedMixer)
            }
            recipeModel.curatedIngredientsGarnishModels = garnishes

        } else {
            recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!
        }

        recipeModel = Config.getRecipe(this, recipeModel)

        init()
    }

    private fun init() {
        val imageViewPager = findViewById<ImageView>(R.id.imageViewPager)
        val titleTv = findViewById<TextView>(R.id.titleTv)
        val drinkByTextView = findViewById<TextView>(R.id.drinkByTextView)
        val shareImageView = findViewById<ImageView>(R.id.shareImageView)

        backImg = findViewById(R.id.back_img)
        likeImg = findViewById(R.id.like_img)
        aboutTv = findViewById(R.id.aboutTv)
        recipeTv = findViewById(R.id.recipeTv)
        craftTv = findViewById(R.id.craftTv)
        moreImg = findViewById(R.id.moreImg)
        recipeViewPager = findViewById(R.id.recipeViewPager)
        val customizeImageView = findViewById<ImageView>(R.id.customizeImageView)

        backImg.setOnClickListener {
            finish()
        }

        customizeImageView.setOnClickListener {

            val intent = Intent(this, SaveDrinkActivity::class.java)
            intent.putExtra("recipeId", recipeModel.id)
            intent.putExtra("fromRecipeDetails", true)
            startActivity(intent)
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
        }

        likeImg.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (recipeModel.likedByYou == 1) {
                recipeModel.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
            } else {
                recipeModel.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
            }

            likeUnlike(this, likeUnlikeModel, Constants.PostUserFavoritesApiCall)
            Config.setLikeDislike(recipeModel.likedByYou, likeImg)
        }

        Config.setLikeDislike(recipeModel.likedByYou, likeImg)

        craftTv.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {

                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeId", recipeModel.id)
                startActivity(intent)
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

        Glide.with(this).load(recipeModel.image).into(imageViewPager)
        titleTv.text = recipeModel.name
        val tags: String = Config.getTagList(recipeModel.tagName, -1)
        if (!tags.equals("", ignoreCase = true)) {
            drinkByTextView.text = tags
        } else {
            drinkByTextView.visibility = View.GONE
        }
        moreImg.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreImg)
            customDialog.setCraftClickListener {
                val intent = Intent()
                intent.putExtra("tab", 1)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setCreateClickListener {
                val intent = Intent()
                intent.putExtra("tab", 2)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setExploreClickListener {
                val intent = Intent()
                intent.putExtra("tab", 3)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setMyBarClickListener {
                val intent = Intent()
                intent.putExtra("tab", 4)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setSearchClickListener {
                val intent = Intent()
                intent.putExtra("tab", 5)
                setResult(RESULT_OK, intent)
                finish()
            }

            customDialog.show()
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
}