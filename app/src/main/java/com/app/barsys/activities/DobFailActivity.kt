package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class DobFailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dob_fail)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        val back_home_btn: TextView = findViewById(R.id.back_home_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        back_home_btn.setOnClickListener { v: View? -> finish() }
    }
}