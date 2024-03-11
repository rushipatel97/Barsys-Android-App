package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiqourMixerAdapter
import com.app.barsys.adapter.RecipeIngredientAdapter
import com.app.barsys.models.LiqourAndMixerItemModel

class AddLiqourAndMixerActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var searchEdt: EditText
    lateinit var liqourButtonTv: TextView
    lateinit var mixerButtonTv: TextView
    lateinit var item_recyclerview: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liqour_mixer)
        init()
        setData()
    }

    private fun setData() {
        var itemList = ArrayList<LiqourAndMixerItemModel>()
        itemList.add(LiqourAndMixerItemModel("Guide", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("15Test1", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Car", "Brand Name", false, ""))

        itemList.add(LiqourAndMixerItemModel("Dust", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Cartoon", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Floor", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Test", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Cat", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Toronto", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Zoom", "Brand Name", false, ""))

        itemList.add(LiqourAndMixerItemModel("Drum", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Desk", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("1Test2", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("American", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Traffic", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Apply", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Elephant", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Ear", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Ice", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Burn", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Best", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Answer", "Brand Name", false, ""))
        itemList.add(LiqourAndMixerItemModel("Bike", "Brand Name", false, ""))

        itemList.sortBy { it.title }

        var currentHeaderChar = '0'
        for (model in itemList) {
            val titleFirstChar = model.title!!.firstOrNull()?.toUpperCase()

            if (titleFirstChar != null && titleFirstChar.isLetter()) {
                if (titleFirstChar != currentHeaderChar) {
                    model.showHeader = true
                    model.firstChar = titleFirstChar.toString()
                    currentHeaderChar = titleFirstChar
                }
            } else if (titleFirstChar != null && titleFirstChar.isDigit()) {
                model.showHeader = true
                model.firstChar = "#"
            }
        }
        val readyAdapter = AddLiqourMixerAdapter(itemList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        item_recyclerview.setLayoutManager(layoutManager)

        item_recyclerview.setAdapter(readyAdapter)
        item_recyclerview.setOnFlingListener(null)

    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        searchEdt = findViewById(R.id.searchEdt)
        liqourButtonTv = findViewById(R.id.liqourButtonTv)
        mixerButtonTv = findViewById(R.id.mixerButtonTv)
        item_recyclerview = findViewById(R.id.item_recyclerview)

        back_img.setOnClickListener {
            finish()
        }

        liqourButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
        }
        mixerButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

        }
    }
}