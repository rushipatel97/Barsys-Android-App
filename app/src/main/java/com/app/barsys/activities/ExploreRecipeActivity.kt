package com.app.barsys.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.ExploreRecipeDetailsAdapter
import com.app.barsys.models.BlogPostModel

class ExploreRecipeActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var optionlayoutOne: RelativeLayout
    lateinit var optionlayoutTwo: RelativeLayout
    lateinit var optionlayoutThree: RelativeLayout
    lateinit var optionlayoutFour: RelativeLayout
    lateinit var optionlayoutFive: RelativeLayout
    lateinit var optionlayoutSix: RelativeLayout
    lateinit var recyclerViewOne: RecyclerView
    lateinit var recyclerViewTwo: RecyclerView
    lateinit var recyclerViewThree: RecyclerView
    lateinit var recyclerViewFour: RecyclerView
    lateinit var recyclerViewFive: RecyclerView
    lateinit var recyclerViewSix: RecyclerView
    lateinit var layout1: View
    lateinit var layout2: View
    lateinit var layout3: View
    lateinit var layout4: View
    lateinit var layout5: View
    lateinit var layout6: View
    lateinit var layoutTitleTextOne: TextView
    lateinit var layoutTitleTextTwo: TextView
    lateinit var layoutTitleTextThree: TextView
    lateinit var layoutTitleTextFour: TextView
    lateinit var layoutTitleTextFive: TextView
    lateinit var layoutTitleTextSix: TextView
    lateinit var like_img: ImageView
    var isLike = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore_recipe)
        init()
        setWeeklyCocktail()
        setCocktailOfTheMonth()
        setSeasonalCocktail()
        setBars()
        setBrands()
        setMixologists()
    }

    private fun setWeeklyCocktail() {
        layoutTitleTextOne.text = "Weekly Cocktail"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewOne.layoutManager = layoutManager
        recyclerViewOne.adapter = readyAdapter
    }

    private fun setSeasonalCocktail() {
        layoutTitleTextThree.text = "Seasonal Cocktail"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewThree.setLayoutManager(layoutManager)
        recyclerViewThree.setAdapter(readyAdapter)
    }

    private fun setBars() {
        layoutTitleTextFour.text = "Bars"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewFour.setLayoutManager(layoutManager)
        recyclerViewFour.setAdapter(readyAdapter)
    }

    private fun setBrands() {
        layoutTitleTextFive.text = "Brands"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewFive.setLayoutManager(layoutManager)
        recyclerViewFive.setAdapter(readyAdapter)
    }

    private fun setMixologists() {
        layoutTitleTextSix.text = "Mixologists"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewSix.setLayoutManager(layoutManager)
        recyclerViewSix.setAdapter(readyAdapter)
    }

    private fun setCocktailOfTheMonth() {
        layoutTitleTextTwo.text = "Cocktail of the Month"
        var weeklyCocktailsList: ArrayList<BlogPostModel> = ArrayList()
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        weeklyCocktailsList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewTwo.setLayoutManager(layoutManager)
        recyclerViewTwo.setAdapter(readyAdapter)
        recyclerViewTwo.setOnFlingListener(null)
    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        like_img = findViewById(R.id.like_img)
        layout1 = findViewById(R.id.layout1)
        layout2 = findViewById(R.id.layout2)
        layout3 = findViewById(R.id.layout3)
        layout4 = findViewById(R.id.layout4)
        layout5 = findViewById(R.id.layout5)
        layout6 = findViewById(R.id.layout6)
        like_img = findViewById(R.id.like_img)
        optionlayoutOne = layout1.findViewById(R.id.optionlayout)
        optionlayoutTwo = layout2.findViewById(R.id.optionlayout)
        optionlayoutThree = layout3.findViewById(R.id.optionlayout)
        optionlayoutFour = layout4.findViewById(R.id.optionlayout)
        optionlayoutFive = layout5.findViewById(R.id.optionlayout)
        optionlayoutSix = layout6.findViewById(R.id.optionlayout)
        layoutTitleTextOne = layout1.findViewById(R.id.layoutTitleText)
        layoutTitleTextTwo = layout2.findViewById(R.id.layoutTitleText)
        layoutTitleTextThree = layout3.findViewById(R.id.layoutTitleText)
        layoutTitleTextFour = layout4.findViewById(R.id.layoutTitleText)
        layoutTitleTextFive = layout5.findViewById(R.id.layoutTitleText)
        layoutTitleTextSix = layout6.findViewById(R.id.layoutTitleText)
        recyclerViewOne = layout1.findViewById(R.id.recyclerViewOne)
        recyclerViewTwo = layout2.findViewById(R.id.recyclerViewOne)
        recyclerViewThree = layout3.findViewById(R.id.recyclerViewOne)
        recyclerViewFour = layout4.findViewById(R.id.recyclerViewOne)
        recyclerViewFive = layout5.findViewById(R.id.recyclerViewOne)
        recyclerViewSix = layout6.findViewById(R.id.recyclerViewOne)

        back_img.setOnClickListener { finish() }
        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_create_red)
            } else {
                like_img.setImageResource(R.drawable.heart_create)
            }
        }
    }

}