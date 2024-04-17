package com.app.barsys.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.SelectedIngredientsMixerAndGarnishAdapter
import com.app.barsys.models.LiquorAndMixerItemModel

class EnterDrinkActivity : AppCompatActivity() {

    private lateinit var ingredientsItemTextTv: TextView
    private lateinit var ingredientsItemCountTv: TextView
    private lateinit var mixerItemTextTv: TextView
    private lateinit var mixerItemCountTv: TextView
    private lateinit var ingredientsRv: RecyclerView
    private lateinit var mixerRv: RecyclerView
    private lateinit var backImg: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_drink)

        ingredientsItemTextTv = findViewById(R.id.ingredientsItemTextTv)
        ingredientsItemCountTv = findViewById(R.id.ingredientsItemCountTv)
        mixerItemTextTv = findViewById(R.id.mixerItemTextTv)
        ingredientsRv = findViewById(R.id.ingredientsRv)
        mixerItemCountTv = findViewById(R.id.mixerItemCountTv)
        mixerRv = findViewById(R.id.mixerRv)
        backImg = findViewById(R.id.back_img)

        backImg.setOnClickListener { finish() }

        setIngredientsData()
        setMixerData()
    }

    private fun setIngredientsData() {
        val itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Vodka", "", false, "", 0.75))

        val totalQty = itemList.sumOf { it.qty }
        ingredientsItemTextTv.text = totalQty.toString()

        val readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(itemList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        ingredientsItemCountTv.text = "(" + itemList.size + ")"
        ingredientsRv.layoutManager = layoutManager
        ingredientsRv.adapter = readyAdapter
        ingredientsRv.onFlingListener = null

    }

    private fun setMixerData() {
        val itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Orange Juice", "", false, "", 0.75))

        val totalQty = itemList.sumOf { it.qty }
        mixerItemTextTv.text = totalQty.toString()

        val readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(itemList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixerItemCountTv.text = "(" + itemList.size + ")"
        mixerRv.layoutManager = layoutManager
        mixerRv.adapter = readyAdapter
        mixerRv.onFlingListener = null
    }
}