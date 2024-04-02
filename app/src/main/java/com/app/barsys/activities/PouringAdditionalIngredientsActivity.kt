package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class PouringAdditionalIngredientsActivity : AppCompatActivity() {

    lateinit var closeImg: ImageView
    lateinit var nextTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_additional_ingredients)
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        nextTv = findViewById(R.id.next_tv)

        closeImg.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            startActivity(intent)
        }
    }
}