package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class PouringAdditionalIngredientsActivity : AppCompatActivity() {
    lateinit var close_img: ImageView
    lateinit var next_tv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_additional_ingredients)
        init()
    }

    private fun init() {
        close_img = findViewById(R.id.close_img)
        next_tv = findViewById(R.id.next_tv)
        close_img.setOnClickListener { finish() }
        next_tv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            startActivity(intent)
        }
    }

}