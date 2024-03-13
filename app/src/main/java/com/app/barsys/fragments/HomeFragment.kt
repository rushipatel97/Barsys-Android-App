package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.adapter.ExploreMoreAdapter
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.adapter.HeaderItemAdapter
import com.app.barsys.models.BlogPostModel


class HomeFragment : Fragment() {
    lateinit var imageList: ArrayList<Int>
    lateinit var imageViewPager: ViewPager2
    lateinit var titleTextView: TextView
    lateinit var dots_indicator_layout: LinearLayout
    lateinit var optionlayoutOne: RelativeLayout
    lateinit var optionlayoutTwo: RelativeLayout
    lateinit var recyclerViewOne: RecyclerView
    lateinit var recyclerViewTwo: RecyclerView
    lateinit var layout1: View
    lateinit var layout2: View
    lateinit var layoutTitleTextOne: TextView
    lateinit var layoutTitleTextTwo: TextView
    lateinit var seeAllLayout: RelativeLayout
    lateinit var like_img: ImageView
    var isLike = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)

        setHeaderViewPager()
        setupIndicator()
        setFavoriteLayout()
        setExploreMore()
    }

    private fun setExploreMore() {
        layoutTitleTextTwo.text = "Explore more"
        var exploreMoreList: ArrayList<BlogPostModel> = ArrayList()
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_1,
                "Lorem Ipsum",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_2,
                "Lorem Ipsum Vueka",
                "Lorem, Ipsum, Vueka, Lorem, Ipsum, Vueka, Lorem",
                false,
                "10"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_3,
                "Lorem Ipsum",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "4"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_4,
                "Lorem",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "4"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_1,
                "Lorem Ipsum",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_2,
                "Lorem Ipsum Vueka",
                "Lorem, Ipsum, Vueka, Lorem, Ipsum, Vueka, Lorem",
                false,
                "10"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_3,
                "Lorem Ipsum",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "4"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_4,
                "Lorem",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "4"
            )
        )
        val readyAdapter = ExploreMoreAdapter(exploreMoreList, requireContext())
        val staggeredGridLayoutManager = StaggeredGridLayoutManager(2, LinearLayoutManager.VERTICAL)

        recyclerViewTwo.setLayoutManager(staggeredGridLayoutManager)

        recyclerViewTwo.setAdapter(readyAdapter)
        recyclerViewTwo.setOnFlingListener(null)
        seeAllLayout.setOnClickListener {
            val intent = Intent(context, AllMixListActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setFavoriteLayout() {
        layoutTitleTextOne.text = "Favorites"
        var favoriteList: ArrayList<BlogPostModel> = ArrayList()
        favoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Classic Margarita",
                "",
                false,
                "Lorem ipsum dolor sit"
            )
        )
        favoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Jalisco Mule",
                "",
                false,
                "Lorem ipsum dolor sit"
            )
        )
        favoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Bloody Maria",
                "",
                false,
                "Lorem ipsum dolor sit"
            )
        )
        favoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Sangria",
                "",
                false,
                "Lorem ipsum dolor sit"
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = FavoritesAdapter(favoriteList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewOne.setLayoutManager(layoutManager)
        recyclerViewOne.setAdapter(readyAdapter)
        recyclerViewOne.setOnFlingListener(null)
    }

    private fun init(view: View) {
        imageViewPager = view.findViewById(R.id.imageViewPager)
        titleTextView = view.findViewById(R.id.titleTextView)
        dots_indicator_layout = view.findViewById(R.id.dots_indicator_layout)
        layout1 = view.findViewById(R.id.layout1)
        layout2 = view.findViewById(R.id.layout2)
        like_img = view.findViewById(R.id.like_img)
        optionlayoutOne = layout1.findViewById(R.id.optionlayout)
        optionlayoutTwo = layout2.findViewById(R.id.optionlayout)
        layoutTitleTextOne = layout1.findViewById(R.id.layoutTitleText)
        layoutTitleTextTwo = layout2.findViewById(R.id.layoutTitleText)
        seeAllLayout = layout2.findViewById(R.id.seeAllLayout)
        recyclerViewOne = layout1.findViewById(R.id.recyclerViewOne)
        recyclerViewTwo = layout2.findViewById(R.id.recyclerViewOne)
        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_red_header_icon)
            } else {
                like_img.setImageResource(R.drawable.heart_header_icon)
            }
        }
    }

    private fun setupIndicator() {
        for (i in imageList.indices) {
            val indicator = ImageView(context)
            val layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            layoutParams.setMargins(15, 0, 10, 0)
            indicator.layoutParams = layoutParams
            indicator.setImageResource(R.drawable.inactive_indicator) // Inactive indicator image
            dots_indicator_layout.addView(indicator)
        }

        updateIndicator(0)
        imageViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels)
                animateIndicator(position, positionOffset)
            }

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateIndicator(position)
            }
        })
    }

    private fun animateIndicator(position: Int, positionOffset: Float) {
        for (i in 0 until dots_indicator_layout.childCount) {
            val indicator = dots_indicator_layout.getChildAt(i) as ImageView
            if (i == position) {
                indicator.scaleX = 1 + positionOffset * 0.1f
                indicator.scaleY = 1 + positionOffset * 0.1f
            } else {
                indicator.scaleX = 1f
                indicator.scaleY = 1f
            }
        }
    }

    private fun updateIndicator(position: Int) {
        for (i in 0 until dots_indicator_layout.childCount) {
            val indicator = dots_indicator_layout.getChildAt(i) as ImageView
            if (i == position) {
                indicator.setImageResource(R.drawable.active_indicator) // Active indicator image
            } else {
                indicator.setImageResource(R.drawable.inactive_indicator) // Inactive indicator image
            }
        }
    }

    private fun setHeaderViewPager() {
        imageList = arrayListOf()
        imageList.add(R.drawable.explore_top_bg)
        imageList.add(R.drawable.explore_top_bg)
        imageList.add(R.drawable.explore_top_bg)
        imageList.add(R.drawable.explore_top_bg)

        val headerItemAdapter = HeaderItemAdapter(
            imageList,
            requireActivity()
        )
        imageViewPager.setAdapter(headerItemAdapter)

        val child: View = imageViewPager.getChildAt(0)
        (child as? RecyclerView)?.overScrollMode = View.OVER_SCROLL_NEVER

    }


}