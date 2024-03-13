package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.fragments.MyBarFragment
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.gson.Gson

class AddLiquorMixerInventoryActivity : AppCompatActivity(),
    AddLiquorMixerInventoryAdapter.AdapterCallback {
    lateinit var back_img: ImageView
    lateinit var searchEdt: EditText
    lateinit var liqourButtonTv: TextView
    lateinit var mixerButtonTv: TextView
    lateinit var item_recyclerview: RecyclerView
    var isLiquorInventorySelect = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer_inventory)
        init()
        setData()
    }

    private fun setData() {
        var itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Guide", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("15Test1", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Car", "Brand Name", false, ""))

        itemList.add(LiquorAndMixerItemModel("Dust", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Cartoon", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Floor", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Test", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Cat", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Toronto", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Zoom", "Brand Name", false, ""))

        itemList.add(LiquorAndMixerItemModel("Drum", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Desk", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("1Test2", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("American", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Traffic", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Apply", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Elephant", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Ear", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Ice", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Burn", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Best", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Answer", "Brand Name", false, ""))
        itemList.add(LiquorAndMixerItemModel("Bike", "Brand Name", false, ""))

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
        val readyAdapter = AddLiquorMixerInventoryAdapter(itemList, this)
        readyAdapter.adapterCallback = this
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
        isLiquorInventorySelect = intent.getBooleanExtra("isLiquorSelect", true)
        back_img.setOnClickListener {
            finish()
        }
        selectOptions(isLiquorInventorySelect)
        liqourButtonTv.setOnClickListener {
            isLiquorInventorySelect = true
            selectOptions(isLiquorInventorySelect)
        }
        mixerButtonTv.setOnClickListener {
            isLiquorInventorySelect = false
            selectOptions(isLiquorInventorySelect)

        }
    }

    private fun selectOptions(isLiquorInventorySelect: Boolean) {
        if (isLiquorInventorySelect) {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
        } else {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

        }
    }

    override fun onResultSelected(resultCode: Int, data: LiquorAndMixerItemModel?) {
        val gson = Gson()

        val jsonData = gson.toJson(data)
        val resultIntent = Intent()
        resultIntent.putExtra("data", jsonData)
        resultIntent.putExtra("isLiquorSelect", isLiquorInventorySelect)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}