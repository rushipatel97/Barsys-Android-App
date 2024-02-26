package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R

class InfoActivity : AppCompatActivity() {
    lateinit var mainLayout: RelativeLayout
    lateinit var continueTv: TextView
    lateinit var back_btn: ImageView
    var counter = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
      /*  window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )*/
        setContentView(R.layout.activity_info1)
        mainLayout = findViewById(R.id.mainLayout)
        back_btn = findViewById(R.id.back_btn)
        continueTv = findViewById(R.id.continueTv)

        val isForEmail = intent.getBooleanExtra("isForEmail", false)

        back_btn.setOnClickListener {
            finish()
        }
        continueTv.setOnClickListener {
            counter++
            when (counter) {
                1 -> {
                    mainLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.get_start_3))
                }
                2 -> {
                    mainLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.get_start_2))
                }
                else -> {
                    val intent = Intent(this, EnterPhoneNumAndEmailActivity::class.java)
                    intent.putExtra("isForEmail", isForEmail)
                    startActivity(intent)
                }
            }
        }
    }
}