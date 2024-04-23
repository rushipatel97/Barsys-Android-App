package com.app.barsys.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.AboutMixoLogistFragment
import com.app.barsys.fragments.CocktailsMixoLogistFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.google.gson.JsonElement

class MixologistActivity : BaseActivity(), ResponseInterface {

    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var aboutTv: TextView
    private lateinit var cocktailsTv: TextView
    private lateinit var mixologistViewPager: ViewPager
    private lateinit var imageViewPager: ImageView
    private lateinit var titleTv: TextView
    private var mixologist: MixologistModel? = null
    private lateinit var cocktailFragment: CocktailsMixoLogistFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mixologist)

        init()
    }

    private fun init() {
        profileImg = findViewById(R.id.profileImg)
        backImg = findViewById(R.id.backImg)
        aboutTv = findViewById(R.id.aboutTv)
        moreIv = findViewById(R.id.moreIv)
        cocktailsTv = findViewById(R.id.cocktailsTv)
        mixologistViewPager = findViewById(R.id.mixologistViewPager)
        imageViewPager = findViewById(R.id.imageViewPager)
        titleTv = findViewById(R.id.titleTv)
        val facebookImageView = findViewById<ImageView>(R.id.facebookImageView)
        val instagramImageView = findViewById<ImageView>(R.id.instagramImageView)
        val twitterImageView = findViewById<ImageView>(R.id.twitterImageView)

        backImg.setOnClickListener { finish() }

        val buttons = listOf(aboutTv, cocktailsTv)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                mixologistViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)

        mixologist = intent.getParcelableExtra("mixologist")

        if (mixologist == null) {
            finish()
            return
        }

        Glide.with(this).load(mixologist?.userCoverImage).into(imageViewPager)
        titleTv.text = mixologist?.username

        setViewPager(mixologistViewPager, buttons)
        getMixologistDrinks(this, mixologist?.id!!, Constants.GetMixologistsDrinks)

        facebookImageView.setOnClickListener {
            if (mixologist == null || mixologist!!.facebook_profile_url == null){
                return@setOnClickListener
            }
            var url = mixologist?.facebook_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        instagramImageView.setOnClickListener {
            if (mixologist == null || mixologist!!.instagram_profile_url == null){
                return@setOnClickListener
            }

            var url = mixologist?.instagram_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        twitterImageView.setOnClickListener {

            if (mixologist == null || mixologist!!.twitter_profile_url == null){
                return@setOnClickListener
            }
            var url = mixologist?.twitter_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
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

        cocktailFragment = CocktailsMixoLogistFragment(mixologist)

        fragmentAdapter.addFragment(AboutMixoLogistFragment(mixologist))
        fragmentAdapter.addFragment(cocktailFragment)
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixologistViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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
        if (tag.equals(Constants.GetMixologistsDrinks, ignoreCase = true)) {
            val recipeModels: java.util.ArrayList<UserRecipeModel> =
                UserRecipeModel().getAllUserRecipe(jsonElement!!)

            //Deleting Recipes
            val recipeIds : ArrayList<Int> = ArrayList()
            val recipes = AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(mixologist!!.id)
            if (recipes != null) {
                for (rId in recipes) {
                    recipeIds.add(rId.id)
                }
            }

            AppDatabase.getDatabase(this)?.userRecipeDao()?.deleteByUser(mixologist!!.id)
            for (rId in recipeIds) {
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.deleteAllForRecipe(rId)
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.deleteAllForRecipe(rId)
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.deleteAllForRecipe(rId)
            }

            // Inserting new Recipes
            AppDatabase.getDatabase(this)?.userRecipeDao()?.insertAll(recipeModels)
            val ingre: java.util.ArrayList<UserCuratedIngredientsBaseModel> =
                java.util.ArrayList<UserCuratedIngredientsBaseModel>()
            for (i in recipeModels.indices) {
                for (k in 0 until recipeModels[i].userCuratedIngredientsBaseModels.size) {
                    recipeModels[i].userCuratedIngredientsBaseModels[k].name =
                        AppDatabase.getDatabase(this)?.ingredientsDao()?.getName(
                            recipeModels[i].userCuratedIngredientsBaseModels[k].fkIngredientBase
                        )
                }
                ingre.addAll(recipeModels[i].userCuratedIngredientsBaseModels)
            }
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.insertAll(ingre)
            val mixers: java.util.ArrayList<UserCuratedMixersBaseModel> =
                java.util.ArrayList<UserCuratedMixersBaseModel>()
            for (i in recipeModels.indices) {
                for (k in 0 until recipeModels[i].userCuratedMixersBaseModels.size) {
                    recipeModels[i].userCuratedMixersBaseModels[k].name =
                        AppDatabase.getDatabase(this)?.mixersDao()?.getName(
                            recipeModels[i].userCuratedMixersBaseModels[k].fkIngredientMixer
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
            val userId: Int = Config.getPrefInt(Constants.userId)
            val recipeModelss: List<UserRecipeModel> = Config.getUserRecipes(
                this,
                AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!
            )
            AppDatabase.getDatabase(this)?.userRecipeDao()?.update(recipeModelss)

            if (cocktailFragment.isAdded) {
                cocktailFragment.setAdapter(recipeModels)
            }
        }
    }
}