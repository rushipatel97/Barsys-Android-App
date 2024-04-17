package com.app.barsys.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PouringDrinkCompletedActivity : BaseActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var recipeModel : RecipeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_drink_completed)

        recipeModel = intent.getParcelableExtra("recipeModel")!!
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        val cocktailsName : TextView = findViewById(R.id.cocktails_name_tv)
        val ingredient_tv : TextView = findViewById(R.id.ingredient_tv)
        val makeAgainTv : TextView = findViewById(R.id.make_again_tv)
        val customizeTv : TextView = findViewById(R.id.customize_tv)
        val doneTv : TextView = findViewById(R.id.done_tv)

        cocktailsName.text = recipeModel.name

        ingredient_tv.text = Config.getNonRequiredGarnish(this, recipeModel.id, true)!![0]

        makeAgainTv.setOnClickListener {

            if (BarsysApplication.drinkStarted){
                showToast("Please lift glass to complete the previous make process.")
                return@setOnClickListener
            }
            val intent = Intent(this, PouringActivity::class.java)
            intent.putExtra("recipeModel", recipeModel)
            startActivity(intent)
            finish()
        }

        customizeTv.setOnClickListener { finish() }

        doneTv.setOnClickListener { finish() }

        closeImg.setOnClickListener { finish() }
    }
}