package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.models.BlogPostModel

class MyFavoritesActivity : AppCompatActivity() {

    var isLike = false
    lateinit var like_img: ImageView
    lateinit var back_img: ImageView
    private lateinit var myFavoritesRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_favorites)
        init()
        setFavoriteLayout()
    }

    private fun setFavoriteLayout() {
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
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = FavoritesAdapter(favoriteList, this)
        myFavoritesRv.setLayoutManager(layoutManager)
        myFavoritesRv.setAdapter(readyAdapter)
        myFavoritesRv.setOnFlingListener(null)
    }

    private fun init() {
        like_img = findViewById(R.id.like_img)
        back_img = findViewById(R.id.back_img)
        back_img.setOnClickListener { finish() }
        myFavoritesRv = findViewById(R.id.myFavoritesRv)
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