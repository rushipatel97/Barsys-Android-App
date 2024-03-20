package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.RecipeDetailsFragment

class RecipeActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var like_img: ImageView
    lateinit var craftTv: TextView
    lateinit var aboutTv: TextView
    lateinit var recipeTv: TextView
    lateinit var recipeViewPager: ViewPager
    var isLike = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe)
        init()
    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        like_img = findViewById(R.id.like_img)
        aboutTv = findViewById(R.id.aboutTv)
        recipeTv = findViewById(R.id.recipeTv)
        craftTv = findViewById(R.id.craftTv)
        recipeViewPager = findViewById(R.id.recipeViewPager)
        back_img.setOnClickListener {
            finish()
        }
        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_red_header_icon)
            } else {
                like_img.setImageResource(R.drawable.heart_header_icon)
            }
        }
        craftTv.setOnClickListener {
            val intent = Intent(this, PouringActivity::class.java)
            startActivity(intent)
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

    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(AboutRecipeFragment())
        fragmentAdapter.addFragment(RecipeDetailsFragment())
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

}