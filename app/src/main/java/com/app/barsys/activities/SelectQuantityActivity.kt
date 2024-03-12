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
    lateinit var liqourButtonTv: TextView
    lateinit var mixerButtonTv: TextView
    lateinit var mlTv: TextView
    lateinit var ozTv: TextView
    lateinit var itemNameTv: TextView
    var isLiquorSelect = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_quantity)
        back_img = findViewById(R.id.back_img)
        liqourButtonTv = findViewById(R.id.liqourButtonTv)
        mixerButtonTv = findViewById(R.id.mixerButtonTv)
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
        selectOptions(isLiquorSelect)
        liqourButtonTv.setOnClickListener {
            isLiquorSelect = true
            selectOptions(isLiquorSelect)
        }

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
        mixerButtonTv.setOnClickListener {
            isLiquorSelect = false
            selectOptions(isLiquorSelect)

        }
    }

    private fun selectOptions(isLiquorSelect: Boolean) {
        if (isLiquorSelect) {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
        } else {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

        }
    }
}