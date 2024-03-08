package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.ui.graphics.Color
import com.app.barsys.R

class RecipeActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var like_img: ImageView
    lateinit var aboutTv: TextView
    lateinit var recipeTv: TextView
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
        aboutTv.setOnClickListener {
            aboutTv.setBackgroundResource(R.drawable.capsule_shape_fill_round_corner)
            aboutTv.setTextColor(resources.getColor(R.color.black))
            recipeTv.setBackgroundResource(R.drawable.capsule_shape_gray_fill_round_corner_28)
            recipeTv.setTextColor(resources.getColor(R.color.white))
        }
        recipeTv.setOnClickListener {
            recipeTv.setBackgroundResource(R.drawable.capsule_shape_fill_round_corner)
            recipeTv.setTextColor(resources.getColor(R.color.black))

            aboutTv.setBackgroundResource(R.drawable.capsule_shape_gray_fill_round_corner_28)
            aboutTv.setTextColor(resources.getColor(R.color.white))
        }
    }
}