package com.app.barsys.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R

class DobFailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dob_fail)

        val backImageView: ImageView = findViewById(R.id.back_btn)
        val backHomeBtn: TextView = findViewById(R.id.back_home_btn)
        val textView1: TextView = findViewById(R.id.textView1)

        backImageView.setOnClickListener { v: View? -> finish() }
        backHomeBtn.setOnClickListener { v: View? -> finish() }

        val drinking_age = intent.getStringExtra("drinking_age")

        val warningMessage = getString(R.string.age_warning, drinking_age)

        textView1.text = warningMessage
    }
}