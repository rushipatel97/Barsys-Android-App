package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class PouringCompleteActivity : AppCompatActivity() {
    lateinit var close_img: ImageView
    lateinit var next_tv: TextView
    lateinit var skip_tv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_complete)
        init()
    }

    private fun init() {
        close_img = findViewById(R.id.close_img)
        next_tv = findViewById(R.id.next_tv)
        skip_tv = findViewById(R.id.skip_tv)
        close_img.setOnClickListener { finish() }
        next_tv.setOnClickListener {
            val intent = Intent(this, PouringAdditionalIngredientsActivity::class.java)
            startActivity(intent)
        }
        skip_tv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            startActivity(intent)
        }
    }

}