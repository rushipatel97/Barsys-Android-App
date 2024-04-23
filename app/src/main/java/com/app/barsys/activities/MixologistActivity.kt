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
import com.app.barsys.fragments.AboutMixoLogistFragment
import com.app.barsys.fragments.CocktailsMixoLogistFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.UserRecipeModel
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
            var url = mixologist?.facebook_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        instagramImageView.setOnClickListener {
            var url = mixologist?.instagram_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        twitterImageView.setOnClickListener {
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

            if (cocktailFragment.isAdded) {
                cocktailFragment.setAdapter(recipeModels)
            }
        }
    }
}