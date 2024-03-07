package com.app.barsys.fragments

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
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.app.barsys.R
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.adapter.BrandRecipeAdapter
import com.app.barsys.adapter.CrowdFavoriteAdapter
import com.app.barsys.adapter.ExploreRecipeAdapter
import com.app.barsys.adapter.HeaderItemAdapter
import com.app.barsys.adapter.MixologistAdapter
import com.app.barsys.models.BlogPostModel


class ExploreFragment : Fragment() {
    lateinit var imageList: ArrayList<Int>
    lateinit var imageViewPager: ViewPager2
    lateinit var titleTextView: TextView
    lateinit var dots_indicator_layout: LinearLayout
    lateinit var optionlayoutOne: RelativeLayout
    lateinit var optionLayoutTwo: RelativeLayout
    lateinit var optionLayoutThree: RelativeLayout
    lateinit var optionLayoutFour: RelativeLayout
    lateinit var optionLayoutFive: RelativeLayout
    lateinit var recyclerViewOne: RecyclerView
    lateinit var recyclerViewTwo: RecyclerView
    lateinit var recyclerViewThree: RecyclerView
    lateinit var recyclerViewFour: RecyclerView
    lateinit var recyclerViewFive: RecyclerView
    lateinit var layout1: View
    lateinit var layout2: View
    lateinit var layout3: View
    lateinit var layout4: View
    lateinit var layout5: View
    lateinit var layoutTitleTextOne: TextView
    lateinit var layoutTitleTextTwo: TextView
    lateinit var layoutTitleTextThree: TextView
    lateinit var layoutTitleTextFour: TextView
    lateinit var layoutTitleTextFive: TextView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_explore, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        imageViewPager = view.findViewById(R.id.imageViewPager)
        titleTextView = view.findViewById(R.id.titleTextView)
        dots_indicator_layout = view.findViewById(R.id.dots_indicator_layout)
        layout1 = view.findViewById(R.id.layout1)
        layout2 = view.findViewById(R.id.layout2)
        layout3 = view.findViewById(R.id.layout3)
        layout4 = view.findViewById(R.id.layout4)
        layout5 = view.findViewById(R.id.layout5)
        optionlayoutOne = layout1.findViewById(R.id.optionlayout)
        optionLayoutTwo = layout2.findViewById(R.id.optionlayout)
        optionLayoutThree = layout3.findViewById(R.id.optionlayout)
        optionLayoutFour = layout4.findViewById(R.id.optionlayout)
        optionLayoutFive = layout5.findViewById(R.id.optionlayout)
        layoutTitleTextOne = layout1.findViewById(R.id.layoutTitleText)
        layoutTitleTextTwo = layout2.findViewById(R.id.layoutTitleText)
        layoutTitleTextThree = layout3.findViewById(R.id.layoutTitleText)
        layoutTitleTextFour = layout4.findViewById(R.id.layoutTitleText)
        layoutTitleTextFive = layout5.findViewById(R.id.layoutTitleText)
        recyclerViewOne = layout1.findViewById(R.id.recyclerViewOne)
        recyclerViewTwo = layout2.findViewById(R.id.recyclerViewOne)
        recyclerViewThree = layout3.findViewById(R.id.recyclerViewOne)
        recyclerViewFour = layout4.findViewById(R.id.recyclerViewOne)
        recyclerViewFive = layout5.findViewById(R.id.recyclerViewOne)
        setHeaderViewPager()
        setupIndicator()
        setBlogPostLayout()
        setCrowdFavorites()
        setExploreRecipes()
        setBarsysMixologist()
        setBrandRecipe()
    }

    private fun setBrandRecipe() {
        layoutTitleTextFive.text = "Brand Recipe"
        var brandRecipeList: ArrayList<BlogPostModel> = ArrayList()
        brandRecipeList.add(
            BlogPostModel(
                R.drawable.gin_img,
                "Gin",
                false,
                ""
            )
        )
        brandRecipeList.add(
            BlogPostModel(
                R.drawable.rum_img,
                "Rum",
                false,
                ""
            )
        )
        brandRecipeList.add(
            BlogPostModel(
                R.drawable.tequila_img,
                "Tequila",
                false,
                ""
            )
        )
        brandRecipeList.add(
            BlogPostModel(
                R.drawable.vodka_img,
                "Vodka",
                false,
                ""
            )
        )
        brandRecipeList.add(
            BlogPostModel(
                R.drawable.whiskey_img,
                "Whiskey",
                false,
                ""
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = BrandRecipeAdapter(brandRecipeList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewFive.setLayoutManager(layoutManager)
        recyclerViewFive.setAdapter(readyAdapter)
        recyclerViewFive.setOnFlingListener(null)
    }

    private fun setBarsysMixologist() {
        layoutTitleTextFour.text = "Barsys Mixologist"
        var mixologistList: ArrayList<BlogPostModel> = ArrayList()
        mixologistList.add(
            BlogPostModel(
                R.drawable.mixologist_img,
                "Yolanda",
                false,
                "@cocktail_circus"
            )
        )
        mixologistList.add(
            BlogPostModel(
                R.drawable.mixologist_img,
                "Maghan",
                false,
                "@garnishgirl"
            )
        )
        mixologistList.add(
            BlogPostModel(
                R.drawable.mixologist_img,
                "Trevor",
                false,
                "@themixologist"
            )
        )
        mixologistList.add(
            BlogPostModel(
                R.drawable.mixologist_img,
                "Noah",
                false,
                "@cocktail_sensei"
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = MixologistAdapter(mixologistList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewFour.setLayoutManager(layoutManager)
        recyclerViewFour.setAdapter(readyAdapter)
        recyclerViewFour.setOnFlingListener(null)
    }

    private fun setExploreRecipes() {
        layoutTitleTextThree.text = "Explore Recipes"
        var exploreRecipeList: ArrayList<BlogPostModel> = ArrayList()
        exploreRecipeList.add(
            BlogPostModel(
                R.drawable.explore_recipe_1,
                "Community Favorites",
                false,
                "Explore what our community is making"
            )
        )
        exploreRecipeList.add(
            BlogPostModel(
                R.drawable.explore_recipe_1,
                "Populars This Week",
                false,
                "Explore the popular cocktails this week"
            )
        )
        exploreRecipeList.add(
            BlogPostModel(
                R.drawable.explore_recipe_1,
                "Winter Cocktails",
                false,
                "All our winter specials in one place"
            )
        )
        exploreRecipeList.add(
            BlogPostModel(
                R.drawable.explore_recipe_1,
                "Strong Cocktails",
                false,
                "Explore our strongest drinks here"
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeAdapter(exploreRecipeList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewThree.setLayoutManager(layoutManager)
        recyclerViewThree.setAdapter(readyAdapter)
        recyclerViewThree.setOnFlingListener(null)
    }

    private fun setCrowdFavorites() {
        layoutTitleTextTwo.text = "Crowd Favorites"
        var crowdFavoriteList: ArrayList<BlogPostModel> = ArrayList()
        crowdFavoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Classic Margarita",
                false,
                "20k"
            )
        )
        crowdFavoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Jalisco Mule",
                false,
                "20k"
            )
        )
        crowdFavoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Bloody Maria",
                false,
                "20k"
            )
        )
        crowdFavoriteList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Sangria",
                false,
                "20k"
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = CrowdFavoriteAdapter(crowdFavoriteList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewTwo.setLayoutManager(layoutManager)
        recyclerViewTwo.setAdapter(readyAdapter)
        recyclerViewTwo.setOnFlingListener(null)
    }

    private fun setBlogPostLayout() {
        layoutTitleTextOne.text = "Blog Posts"
        var blogPostList: ArrayList<BlogPostModel> = ArrayList()
        blogPostList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Raise a Glass on Hanukkahs: 8 Recipes for a Cheerful Celebration!",
                false,
                "5 MIN READ"
            )
        )
        blogPostList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "The Ultimate starter Mix-list: Four Classic Cocktails to Master for any Newbie home Bartender!",
                false,
                "5 MIN READ"
            )
        )
        blogPostList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Raise a Glass on Hanukkahs: 8 Recipes for a Cheerful Celebration!",
                false,
                "5 MIN READ"
            )
        )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = BlogPostAdapter(blogPostList, requireContext())
        val gridLayoutManager = GridLayoutManager(context, 2)
        gridLayoutManager.orientation = RecyclerView.HORIZONTAL
        recyclerViewOne.setLayoutManager(layoutManager)
        recyclerViewOne.setAdapter(readyAdapter)
        recyclerViewOne.setOnFlingListener(null)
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
        imageViewPager.registerOnPageChangeCallback(object : OnPageChangeCallback() {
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