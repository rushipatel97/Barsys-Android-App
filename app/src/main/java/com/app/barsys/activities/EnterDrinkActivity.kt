package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.SelectedIngredientsMixerAndGarnishAdapter
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.models.LiquorAndMixerItemModel

class EnterDrinkActivity : AppCompatActivity() {
    lateinit var ingredientsItemTextTv: TextView
    lateinit var ingredientsItemCountTv: TextView
    lateinit var mixerItemTextTv: TextView
    lateinit var mixerItemCountTv: TextView
    lateinit var ingredientsRv: RecyclerView
    lateinit var mixerRv: RecyclerView
    lateinit var back_img: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_drink)
        ingredientsItemTextTv = findViewById(R.id.ingredientsItemTextTv)
        ingredientsItemCountTv = findViewById(R.id.ingredientsItemCountTv)
        mixerItemTextTv = findViewById(R.id.mixerItemTextTv)
        ingredientsRv = findViewById(R.id.ingredientsRv)
        mixerItemCountTv = findViewById(R.id.mixerItemCountTv)
        mixerRv = findViewById(R.id.mixerRv)
        back_img = findViewById(R.id.back_img)
        back_img.setOnClickListener { finish() }
        setIngredientsData()
        setMixerData()
    }

    private fun setIngredientsData() {
        var itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Vodka", "", false, "", 0.75))
        var totalQty = itemList.map { it.qty }.sum()
        ingredientsItemTextTv.text = totalQty.toString()
        val readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(itemList, this)
        val layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        ingredientsItemCountTv.text = "(" + itemList.size + ")"
        ingredientsRv.setLayoutManager(layoutManager)

        ingredientsRv.setAdapter(readyAdapter)
        ingredientsRv.setOnFlingListener(null)

    }

    private fun setMixerData() {
        var itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Orange Juice", "", false, "", 0.75))
        var totalQty = itemList.map { it.qty }.sum()
        mixerItemTextTv.text = totalQty.toString()
        val readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(itemList, this)
        val layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixerItemCountTv.text = "(" + itemList.size + ")"
        mixerRv.setLayoutManager(layoutManager)

        mixerRv.setAdapter(readyAdapter)
        mixerRv.setOnFlingListener(null)

    }
}