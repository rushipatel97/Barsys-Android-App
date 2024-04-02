package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class PouringCompleteActivity : AppCompatActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nextTv: TextView
    private lateinit var skipTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_complete)
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        nextTv = findViewById(R.id.next_tv)
        skipTv = findViewById(R.id.skip_tv)

        closeImg.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            val intent = Intent(this, PouringAdditionalIngredientsActivity::class.java)
            startActivity(intent)
        }

        skipTv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            startActivity(intent)
        }
    }
}