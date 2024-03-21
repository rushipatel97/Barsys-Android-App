package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.EditTextBackEvent

class EnterNameActivity : AppCompatActivity() {
    lateinit var back_btn: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_name)
        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        back_btn = findViewById(R.id.back_btn)
        back_btn.setOnClickListener { finish() }
        val firstNameEt: EditTextBackEvent = findViewById(R.id.firstNameEt)
        val lastNameEt: EditTextBackEvent = findViewById(R.id.lastNameEt)
        val next_tv: TextView = findViewById(R.id.next_tv)
        backImageView.setOnClickListener { v: View? -> finish() }
        next_tv.setOnClickListener { v: View? ->
            val fullName = firstNameEt.text.toString()
            val lastName = lastNameEt.text.toString()
            if (fullName.isNotEmpty() && lastName.isNotEmpty()) {
                val intent = Intent(this, QuestionOneActivity::class.java)
                startActivity(intent)
            } else {
                if (fullName.isEmpty()) {
                    Commons.showMessage(this, "Please Enter First Name")
                } else {
                    Commons.showMessage(this, "Please Enter Last Name")
                }

            }
        }
    }
}