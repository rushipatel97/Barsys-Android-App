package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.app.barsys.R

class AddAddressActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_address)
        back_img = findViewById(R.id.back_img)
        back_img.setOnClickListener { finish() }
    }
}