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
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.BarsysMixlistFragment
import com.app.barsys.fragments.MyMixListFragment
import com.app.barsys.fragments.RecipeDetailsFragment

class AllMixListActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var titleTv: TextView
    lateinit var barsysMixListTv: TextView
    lateinit var myMixListTv: TextView
    lateinit var mixlistViewPager: ViewPager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_mix_list)
        init()
    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        titleTv = findViewById(R.id.titleTv)
        mixlistViewPager = findViewById(R.id.mixlistViewPager)
        barsysMixListTv = findViewById(R.id.barsysMixListTv)
        myMixListTv = findViewById(R.id.myMixListTv)

        back_img.setOnClickListener {
            finish()
        }
        val buttons = listOf<TextView>(barsysMixListTv, myMixListTv)
        setViewPager(mixlistViewPager, buttons)



        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                mixlistViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(BarsysMixlistFragment())
        fragmentAdapter.addFragment(MyMixListFragment())
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixlistViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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
                if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.color.transparant
            val textColor =
                if (isSelected) resources.getColor(R.color.black) else resources.getColor(R.color.white)
            button.setBackgroundResource(backgroundResource)
            button.setTextColor(textColor)
            if (isSelected) {
                titleTv.text = button.text
            }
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
}