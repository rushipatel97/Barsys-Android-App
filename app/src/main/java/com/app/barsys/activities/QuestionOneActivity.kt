package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.utils.Commons

class QuestionOneActivity : AppCompatActivity() {
    lateinit var que_1: LinearLayout
    lateinit var que_2: LinearLayout
    lateinit var que_3: LinearLayout
    lateinit var que_one_iv: ImageView
    lateinit var que_two_iv: ImageView
    lateinit var que_three_iv: ImageView
    lateinit var continueTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* window.setFlags(
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
         )*/
        setContentView(R.layout.activity_question_one)
        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        val isFromConfirmCode = intent.getBooleanExtra("isFromConfirmCode", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        que_1 = findViewById(R.id.que_1)
        que_2 = findViewById(R.id.que_2)
        que_3 = findViewById(R.id.que_3)
        que_one_iv = findViewById(R.id.que_one_iv)
        que_two_iv = findViewById(R.id.que_two_iv)
        que_three_iv = findViewById(R.id.que_three_iv)
        continueTv = findViewById(R.id.continueTv)

        que_1.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            continueTv.text = "Continue"
        }
        que_2.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            continueTv.text = "Continue"
        }
        que_3.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round))
            continueTv.text = "Continue"
        }
        continueTv.setOnClickListener {
            if (!isFromConfirmCode) {
                val intent = Intent(this, LastQuestionActivity::class.java)
                intent.putExtra("isForEmail", isForEmail)
                startActivity(intent)
            } else {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
        }
    }
}