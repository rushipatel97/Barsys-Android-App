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
import com.app.barsys.models.UserRecipeModel

class ExploreRecipeActivity : AppCompatActivity() {

    private lateinit var back_img: ImageView
    private lateinit var optionlayoutOne: RelativeLayout
    private lateinit var optionlayoutTwo: RelativeLayout
    private lateinit var optionlayoutThree: RelativeLayout
    private lateinit var optionlayoutFour: RelativeLayout
    private lateinit var optionlayoutFive: RelativeLayout
    private lateinit var optionlayoutSix: RelativeLayout
    private lateinit var recyclerViewOne: RecyclerView
    private lateinit var recyclerViewTwo: RecyclerView
    private lateinit var recyclerViewThree: RecyclerView
    private lateinit var recyclerViewFour: RecyclerView
    private lateinit var recyclerViewFive: RecyclerView
    private lateinit var recyclerViewSix: RecyclerView
    private lateinit var layout1: View
    private lateinit var layout2: View
    private lateinit var layout3: View
    private lateinit var layout4: View
    private lateinit var layout5: View
    private lateinit var layout6: View
    private lateinit var layoutTitleTextOne: TextView
    private lateinit var layoutTitleTextTwo: TextView
    private lateinit var layoutTitleTextThree: TextView
    private lateinit var layoutTitleTextFour: TextView
    private lateinit var layoutTitleTextFive: TextView
    private lateinit var layoutTitleTextSix: TextView
    private lateinit var likeImg: ImageView
    private var isLike = false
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
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewOne.layoutManager = layoutManager
        recyclerViewOne.adapter = readyAdapter
    }

    private fun setSeasonalCocktail() {
        layoutTitleTextThree.text = "Seasonal Cocktail"
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewThree.layoutManager = layoutManager
        recyclerViewThree.adapter = readyAdapter
    }

    private fun setBars() {
        layoutTitleTextFour.text = "Bars"
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewFour.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewFour.adapter = readyAdapter
    }

    private fun setBrands() {
        layoutTitleTextFive.text = "Brands"
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewFive.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewFive.adapter = readyAdapter
    }

    private fun setMixologists() {
        layoutTitleTextSix.text = "Mixologists"
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewSix.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewSix.adapter = readyAdapter
    }

    private fun setCocktailOfTheMonth() {
        layoutTitleTextTwo.text = "Cocktail of the Month"
        val weeklyCocktailsList: ArrayList<UserRecipeModel> = ArrayList()

        val readyAdapter = ExploreRecipeDetailsAdapter(weeklyCocktailsList, this)
        recyclerViewTwo.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewTwo.adapter = readyAdapter
        recyclerViewTwo.onFlingListener = null
    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        likeImg = findViewById(R.id.like_img)
        layout1 = findViewById(R.id.layout1)
        layout2 = findViewById(R.id.layout2)
        layout3 = findViewById(R.id.layout3)
        layout4 = findViewById(R.id.layout4)
        layout5 = findViewById(R.id.layout5)
        layout6 = findViewById(R.id.layout6)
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

        likeImg.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                likeImg.setImageResource(R.drawable.heart_create_red)
            } else {
                likeImg.setImageResource(R.drawable.heart_create)
            }
        }
    }
}