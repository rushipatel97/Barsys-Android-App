package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AdditionalIngredientsAdapter
import com.app.barsys.adapter.BarsAdapter
import com.app.barsys.models.RecipeModel

class PouringAdditionalIngredientsActivity : AppCompatActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nextTv: TextView
    private lateinit var recipeModel : RecipeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_additional_ingredients)

        recipeModel = intent.getParcelableExtra("recipeModel")!!
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        nextTv = findViewById(R.id.next_tv)
        val cocktailsName: TextView = findViewById(R.id.cocktails_name_tv)
        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)

        cocktailsName.text = recipeModel.name

        val readyAdapter = AdditionalIngredientsAdapter(recipeModel.curatedIngredientsGarnishModels, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = readyAdapter

        closeImg.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            intent.putExtra("recipeModel", recipeModel)
            startActivity(intent)
            finish()
        }
    }
}