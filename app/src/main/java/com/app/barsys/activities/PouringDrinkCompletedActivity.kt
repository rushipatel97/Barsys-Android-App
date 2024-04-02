package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.app.barsys.R

class PouringDrinkCompletedActivity : AppCompatActivity() {

    private lateinit var closeImg: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_drink_completed)
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        closeImg.setOnClickListener { finish() }
    }
}