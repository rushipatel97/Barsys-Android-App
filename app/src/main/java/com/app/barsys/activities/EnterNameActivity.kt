package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.EditTextBackEvent

class EnterNameActivity : AppCompatActivity() {

    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_name)

        val firstNameEt: EditTextBackEvent = findViewById(R.id.firstNameEt)
        val lastNameEt: EditTextBackEvent = findViewById(R.id.lastNameEt)
        val nextTv: TextView = findViewById(R.id.next_tv)
        backBtn = findViewById(R.id.back_btn)

        backBtn.setOnClickListener { finish() }

        nextTv.setOnClickListener {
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