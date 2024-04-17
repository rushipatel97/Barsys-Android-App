package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.fragments.AboutMixoLogistFragment
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.CocktailsMixoLogistFragment
import com.app.barsys.fragments.RecipeDetailsFragment

class MixologistActivity : AppCompatActivity() {
    lateinit var backImg: ImageView
    lateinit var profileImg: ImageView
    lateinit var aboutTv: TextView
    lateinit var cocktailsTv: TextView
    lateinit var mixologistViewPager: ViewPager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mixologist)
        init()
    }

    private fun init() {
        profileImg = findViewById(R.id.profileImg)
        backImg = findViewById(R.id.backImg)
        aboutTv = findViewById(R.id.aboutTv)
        cocktailsTv = findViewById(R.id.cocktailsTv)
        mixologistViewPager = findViewById(R.id.mixologistViewPager)
        backImg.setOnClickListener { finish() }

        val buttons = listOf<TextView>(aboutTv, cocktailsTv)
        setViewPager(mixologistViewPager, buttons)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                mixologistViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(AboutMixoLogistFragment())
        fragmentAdapter.addFragment(CocktailsMixoLogistFragment())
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
}