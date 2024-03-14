package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class PreferenceActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var mlTv: TextView
    lateinit var ozTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preference)
        back_img = findViewById(R.id.back_img)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)
        back_img.setOnClickListener { finish() }

        mlTv.setOnClickListener {
            mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
            mlTv.setTextColor(resources.getColor(R.color.black))


            val layoutParams = mlTv.layoutParams
            layoutParams.width = convertIntoDP(40)
            mlTv.layoutParams = layoutParams

            val layoutParams2 = ozTv.layoutParams
            layoutParams2.width = convertIntoDP(32)
            ozTv.layoutParams = layoutParams2


            ozTv.setBackgroundColor(resources.getColor(R.color.transparant))
            ozTv.setTextColor(resources.getColor(R.color.white))

        }
        ozTv.setOnClickListener {
            ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
            ozTv.setTextColor(resources.getColor(R.color.black))
            val layoutParams = mlTv.layoutParams
            layoutParams.width = convertIntoDP(32)
            mlTv.layoutParams = layoutParams

            val layoutParams2 = ozTv.layoutParams
            layoutParams2.width = convertIntoDP(40)
            ozTv.layoutParams = layoutParams2

            mlTv.setBackgroundColor(resources.getColor(R.color.transparant))
            mlTv.setTextColor(resources.getColor(R.color.white))

        }
    }

    private fun convertIntoDP(desiredWidth: Int): Int {
        val density = resources.displayMetrics.density
        val desiredWidthInPixels = (desiredWidth * density).toInt()
        return desiredWidthInPixels
    }

}