package com.app.barsys.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type


class SelectQuantityActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var mlTv: TextView
    lateinit var ozTv: TextView
    lateinit var itemNameTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_quantity)
        back_img = findViewById(R.id.back_img)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)
        itemNameTv = findViewById(R.id.itemNameTv)

        back_img.setOnClickListener {
            finish()
        }
        var isLiquorSelect = intent.getBooleanExtra("isLiquorSelect", true)
        val jsonDataString = intent.getStringExtra("data")

        val gson = Gson()
        val type: Type = object : TypeToken<LiquorAndMixerItemModel?>() {}.getType()
        val liqourAndMixerItemModel: LiquorAndMixerItemModel = gson.fromJson(jsonDataString, type)
        itemNameTv.text = liqourAndMixerItemModel.title

        mlTv.setOnClickListener {
            mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
            mlTv.setTextColor(resources.getColor(R.color.black))

            ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
            ozTv.setTextColor(resources.getColor(R.color.white))

        }
        ozTv.setOnClickListener {
            ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
            ozTv.setTextColor(resources.getColor(R.color.black))

            mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
            mlTv.setTextColor(resources.getColor(R.color.white))

        }

    }

}