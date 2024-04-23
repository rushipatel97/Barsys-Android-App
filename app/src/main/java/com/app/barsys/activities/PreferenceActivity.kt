package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PreferenceActivity : AppCompatActivity() {

    private lateinit var backImg: ImageView
    private lateinit var mlTv: TextView
    private lateinit var ozTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preference)

        backImg = findViewById(R.id.back_img)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)

        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isMlSelect) {
            setMlSelectionUI()
        } else {
            serOZSelectionUi()
        }

        backImg.setOnClickListener { finish() }

        mlTv.setOnClickListener {
            setMlSelectionUI()
            Config.setPrefBoolean(Constants.isMlSelect, true)
        }

        ozTv.setOnClickListener {
            serOZSelectionUi()
            Config.setPrefBoolean(Constants.isMlSelect, false)
        }
    }

    private fun serOZSelectionUi() {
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

    private fun setMlSelectionUI() {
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

    private fun convertIntoDP(desiredWidth: Int): Int {
        val density = resources.displayMetrics.density
        return (desiredWidth * density).toInt()
    }
}