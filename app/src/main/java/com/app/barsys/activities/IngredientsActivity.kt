package com.app.barsys.activities

import android.os.Bundle
import com.app.barsys.adapter.CoasterBarIngredientsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.databinding.ActivityIngredientsBinding
import com.app.barsys.utils.Constants.segregateLiquorsAndMixers

class IngredientsActivity : BaseActivity() {
    private lateinit var binding: ActivityIngredientsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val ingredientNamesList = intent.getStringArrayListExtra("ingredients_list") ?: listOf()
        val (liquorItemList, mixerItemList) = segregateLiquorsAndMixers(ingredientNamesList)

        val adapter = CoasterBarIngredientsAdapter(ingredientNamesList)
        binding.rvIngredients.adapter = adapter
    }
}