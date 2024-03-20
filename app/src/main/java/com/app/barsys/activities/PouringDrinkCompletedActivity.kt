package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.app.barsys.R

class PouringDrinkCompletedActivity : AppCompatActivity() {
    lateinit var close_img: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_drink_completed)
        init()
    }

    private fun init() {
        close_img = findViewById(R.id.close_img)
        close_img.setOnClickListener { finish() }
    }

}