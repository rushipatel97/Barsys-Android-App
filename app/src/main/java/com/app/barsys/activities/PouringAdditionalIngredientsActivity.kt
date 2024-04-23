package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AdditionalIngredientsAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel

class PouringAdditionalIngredientsActivity : AppCompatActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nextTv: TextView
    private lateinit var recipeModel : RecipeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_additional_ingredients)

        val recipeId = intent.getIntExtra("recipeId", 0)
        recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!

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
            intent.putExtra("recipeId", recipeModel.id)
            startActivity(intent)
            finish()
        }
    }
}