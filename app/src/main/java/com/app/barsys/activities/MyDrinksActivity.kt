package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.app.barsys.R
import com.app.barsys.adapter.ExploreMoreAdapter
import com.app.barsys.adapter.ExploreRecipeDetailsAdapter
import com.app.barsys.models.BlogPostModel

class MyDrinksActivity : AppCompatActivity() {
    var isLike = false
    lateinit var like_img: ImageView
    lateinit var myDrinksRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_drinks)
        init()
        setMyDrinksData()
    }

    private fun setMyDrinksData() {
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
        myDrinksRv.layoutManager = layoutManager
        myDrinksRv.adapter = readyAdapter
       /* var exploreMoreList: ArrayList<BlogPostModel> = ArrayList()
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
        val readyAdapter = ExploreMoreAdapter(exploreMoreList, this)
        val staggeredGridLayoutManager = StaggeredGridLayoutManager(2, LinearLayoutManager.VERTICAL)

        myDrinksRv.setLayoutManager(staggeredGridLayoutManager)

        myDrinksRv.setAdapter(readyAdapter)
        myDrinksRv.setOnFlingListener(null)*/
    }

    private fun init() {
        like_img = findViewById(R.id.like_img)
        myDrinksRv = findViewById(R.id.myDrinksRv)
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