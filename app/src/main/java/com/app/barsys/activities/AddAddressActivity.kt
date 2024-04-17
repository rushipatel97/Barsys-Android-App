package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.app.barsys.R

class AddAddressActivity : AppCompatActivity() {

    private lateinit var backImg: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_address)
        backImg = findViewById(R.id.back_img)
        backImg.setOnClickListener { finish() }
    }
}