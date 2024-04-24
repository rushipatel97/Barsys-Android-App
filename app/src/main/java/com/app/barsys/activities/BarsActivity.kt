package com.app.barsys.activities

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.fragments.AboutBarsFragment
import com.app.barsys.fragments.AboutMixoLogistFragment
import com.app.barsys.fragments.CocktailBarsFragment
import com.app.barsys.fragments.CocktailsMixoLogistFragment
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide

class BarsActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var aboutTv: TextView
    private lateinit var cocktailsTv: TextView
    private lateinit var barsViewPager: ViewPager
    private lateinit var imageViewPager: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bars)

        init()
    }

    private fun init() {
        profileImg = findViewById(R.id.profileImg)
        backImg = findViewById(R.id.backImg)
        aboutTv = findViewById(R.id.aboutTv)
        cocktailsTv = findViewById(R.id.cocktailsTv)
        barsViewPager = findViewById(R.id.barsViewPager)
        imageViewPager = findViewById(R.id.imageViewPager)
        titleTv = findViewById(R.id.titleTv)
        moreIv = findViewById(R.id.moreIv)

        backImg.setOnClickListener { finish() }

        val buttons = listOf(aboutTv, cocktailsTv)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                barsViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)


        setViewPager(barsViewPager, buttons)
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)

        fragmentAdapter.addFragment(AboutBarsFragment())
        fragmentAdapter.addFragment(CocktailBarsFragment())
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        barsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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
}