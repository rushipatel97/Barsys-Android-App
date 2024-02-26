package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.EditTextBackEvent

class EnterNameActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /*window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )*/
        setContentView(R.layout.activity_enter_name)
        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        val edittext1: EditTextBackEvent = findViewById(R.id.edittext1)
        val confirm_tv: TextView = findViewById(R.id.confirm_tv)
        backImageView.setOnClickListener { v: View? -> finish() }
        confirm_tv.setOnClickListener { v: View? ->
            val fullName = edittext1.text.toString()
            if (fullName.isNotEmpty()) {
                val intent = Intent(this, QuestionOneActivity::class.java)
                intent.putExtra("isForEmail", isForEmail)
                startActivity(intent)
            } else {
                Commons.showMessage(this, "Please Enter Full Name")
            }
        }
    }
}