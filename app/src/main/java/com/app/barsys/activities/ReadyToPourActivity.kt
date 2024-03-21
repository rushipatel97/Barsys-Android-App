package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.models.BlogPostModel

class ReadyToPourActivity : AppCompatActivity() {
    var isLike = false
    lateinit var like_img: ImageView
    lateinit var readyToPourRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ready_to_pour)
        init()
        setReadyToPourLayout()
    }

    private fun setReadyToPourLayout() {
        var readyToPourList: ArrayList<BlogPostModel> = ArrayList()
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_1,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_2,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_3,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_4,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = ReadyToPourAdapter(readyToPourList, this)
        readyToPourRv.setLayoutManager(layoutManager)
        readyToPourRv.setAdapter(readyAdapter)
        readyToPourRv.setOnFlingListener(null)
    }

    private fun init() {
        like_img = findViewById(R.id.like_img)
        readyToPourRv = findViewById(R.id.readyToPourRv)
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