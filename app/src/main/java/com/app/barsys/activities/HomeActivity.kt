package com.app.barsys.activities

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.app.barsys.R
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.fragments.ExploreFragment
import com.app.barsys.fragments.HomeFragment
import com.app.barsys.fragments.MoreFragment
import com.app.barsys.fragments.MyBarFragment
import com.app.barsys.utils.NonSwipeableViewPager

class HomeActivity : AppCompatActivity() {
    lateinit var viewPager: NonSwipeableViewPager
    lateinit var imageView1: ImageView
    lateinit var imageView2: ImageView
    lateinit var imageView3: ImageView
    lateinit var imageView4: ImageView
    lateinit var imageView5: ImageView
    lateinit var tabTextView1: TextView
    lateinit var tabTextView2: TextView
    lateinit var tabTextView3: TextView
    lateinit var tabTextView4: TextView
    lateinit var tabTextView5: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        viewPager = findViewById(R.id.viewPager)

        val homeView: View = findViewById(R.id.homeView)
        val createView: View = findViewById(R.id.createView)
        val exploreView: View = findViewById(R.id.exploreView)
        val myBarView: View = findViewById(R.id.myBarView)
        val moreView: View = findViewById(R.id.moreView)

        homeView.setOnClickListener { v: View? ->
            setTab(
                1
            )
        }
        createView.setOnClickListener { v: View? ->
            setTab(
                2
            )
        }
        exploreView.setOnClickListener { v: View? ->
            setTab(
                3
            )
        }
        myBarView.setOnClickListener { v: View? ->
            setTab(
                4
            )
        }
        moreView.setOnClickListener { v: View? ->
            setTab(
                5
            )
        }
        imageView1 = homeView.findViewById(R.id.imageView)
        tabTextView1 = homeView.findViewById(R.id.tabTextView)

        imageView2 = createView.findViewById(R.id.imageView)
        tabTextView2 = createView.findViewById(R.id.tabTextView)

        imageView3 = exploreView.findViewById(R.id.imageView)
        tabTextView3 = exploreView.findViewById(R.id.tabTextView)

        imageView4 = myBarView.findViewById(R.id.imageView)
        tabTextView4 = myBarView.findViewById(R.id.tabTextView)

        imageView5 = moreView.findViewById(R.id.imageView)
        tabTextView5 = moreView.findViewById(R.id.tabTextView)

        tabTextView1.setText("Home")
        tabTextView2.setText("Create")
        tabTextView3.setText("Explore")
        tabTextView4.setText("MyBar")
        tabTextView5.setText("More")

        if (!isDestroyed) {
            setViewPager()
        }
        setTab(3)

    }

    private fun setViewPager() {
        val fragmentAdapter: ViewPagerAdapter =
            ViewPagerAdapter(
                supportFragmentManager
            )

        fragmentAdapter.addFragment(HomeFragment())
        fragmentAdapter.addFragment(CreateFragment())
        fragmentAdapter.addFragment(ExploreFragment())
        fragmentAdapter.addFragment(MyBarFragment())
        fragmentAdapter.addFragment(MoreFragment())
        viewPager!!.adapter = fragmentAdapter
        viewPager!!.offscreenPageLimit = 5

        viewPager!!.setCurrentItem(0, false)
    }

    fun setTab(whichTab: Int) {
        imageView1!!.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources,
                R.drawable.home_img,
                null
            )
        )
        imageView2!!.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources,
                R.drawable.create_img,
                null
            )
        )
        imageView3!!.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources,
                R.drawable.barsys_img,
                null
            )
        )
        imageView4!!.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources,
                R.drawable.my_bar_img,
                null
            )
        )
        imageView5!!.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources,
                R.drawable.more_img,
                null
            )
        )
        tabTextView1!!.setTextColor(resources.getColor(R.color.white))
        tabTextView2!!.setTextColor(resources.getColor(R.color.white))
        tabTextView3!!.setTextColor(resources.getColor(R.color.white))
        tabTextView4!!.setTextColor(resources.getColor(R.color.white))
        tabTextView5!!.setTextColor(resources.getColor(R.color.white))

        imageView1!!.imageTintList =
            ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3!!.imageTintList =
            ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4!!.imageTintList =
            ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView5!!.imageTintList =
            ColorStateList.valueOf(resources.getColor(R.color.white))

        if (whichTab == 1) {
            viewPager!!.setCurrentItem(0, false)
            imageView1!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.home_img,
                    null
                )
            )
            imageView1!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView1!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
        } else if (whichTab == 2) {
            viewPager!!.setCurrentItem(1, false)
            imageView2!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.create_img_red,
                    null
                )
            )
            tabTextView2!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
        } else if (whichTab == 3) {
            viewPager!!.setCurrentItem(2, false)
            imageView3!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.barsys_img,
                    null
                )
            )
            imageView3!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView3!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
        } else if (whichTab == 4) {
            viewPager!!.setCurrentItem(3, false)
            imageView4!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.my_bar_img,
                    null
                )
            )
            imageView4!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView4!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
        } else if (whichTab == 5) {
            viewPager!!.setCurrentItem(4, false)
            imageView5!!.setImageDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.more_img,
                    null
                )
            )
            imageView5!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.text_color_dark_orange))
            tabTextView5!!.setTextColor(resources.getColor(R.color.text_color_dark_orange))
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

        override fun getPageTitle(position: Int): CharSequence? {
            return null
        }
    }

}