package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class QuestionOneActivity : AppCompatActivity() {
    lateinit var que_1: LinearLayout
    lateinit var que_2: LinearLayout
    lateinit var que_3: LinearLayout
    lateinit var que_one_iv: ImageView
    lateinit var que_two_iv: ImageView
    lateinit var que_three_iv: ImageView
    lateinit var nextTv: TextView
    lateinit var try_again_btn: TextView
    lateinit var bottomLayout: RelativeLayout
    lateinit var alterDialog: RelativeLayout
    var isSelectAnyOption: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question_one)
        val isFromConfirmCode = intent.getBooleanExtra("isFromConfirmCode", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        que_1 = findViewById(R.id.que_1)
        que_2 = findViewById(R.id.que_2)
        que_3 = findViewById(R.id.que_3)
        que_one_iv = findViewById(R.id.que_one_iv)
        que_two_iv = findViewById(R.id.que_two_iv)
        que_three_iv = findViewById(R.id.que_three_iv)
        nextTv = findViewById(R.id.nextTv)
        bottomLayout = findViewById(R.id.bottomLayout)
        alterDialog = findViewById(R.id.alterDialog)
        try_again_btn = findViewById(R.id.try_again_btn)
        isSelectAnyOption = false

        que_1.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            isSelectAnyOption = true
        }
        que_2.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            isSelectAnyOption = true
        }
        que_3.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            isSelectAnyOption = true
        }
        try_again_btn.setOnClickListener {
            alterDialog.visibility = View.GONE
            bottomLayout.visibility = View.VISIBLE
        }
        nextTv.setOnClickListener {
            if (!isFromConfirmCode) {
                if (isSelectAnyOption) {
                    Config.setPrefBoolean(Constants.preferenceOne, true)
                    val intent = Intent(this, LastQuestionActivity::class.java)
                    startActivity(intent)
                    //finish()
                } else {
                    alterDialog.visibility = View.VISIBLE
                    bottomLayout.visibility = View.GONE
                }

            } else {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
        }
    }
}