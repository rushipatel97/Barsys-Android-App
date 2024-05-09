package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class InfoActivity : AppCompatActivity() {

    private lateinit var mainLayout: RelativeLayout
    private lateinit var continueTv: TextView
    private lateinit var backBtn: ImageView
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info1)

        mainLayout = findViewById(R.id.mainLayout)
        backBtn = findViewById(R.id.back_btn)
        continueTv = findViewById(R.id.continueTv)

        backBtn.setOnClickListener {
            finish()
        }

        continueTv.setOnClickListener {
            counter++
            when (counter) {
                1 -> {
                    mainLayout.setBackgroundDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.get_start_3,
                            null
                        )
                    )
                }

                2 -> {
                    mainLayout.setBackgroundDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.get_start_2,
                            null
                        )
                    )
                }

                else -> {
                    Config.setPrefBoolean(Constants.preferenceThree, true)
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finishAffinity()
                }
            }
        }
    }
}