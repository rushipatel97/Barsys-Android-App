package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AdditionalIngredientsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StatEventIngredients
import com.app.barsys.utils.Constants

class PouringAdditionalIngredientsActivity : BaseActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nextTv: TextView
    private var recipeModel: RecipeModel? = null
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var isFromParentChildCheck: Boolean = false
    private var parentChildJson: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_additional_ingredients)

        registerScreenName(javaClass.simpleName)

        val recipeId = intent.getIntExtra("recipeId", 0)
        isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
        if (isFromParentChildCheck) {
            parentChildJson = intent.getStringExtra("parentChildMapJson")!!
        }

        if (recipeId > 0) {
            recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)
            if (recipeModel != null) {
                recipeModel!!.curatedIngredientsGarnishModels =
                    (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                        ?.getAllRequired(recipeModel!!.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
            } else {
                recipeModel = Constants.setCustomRecipeData(this, recipeId)
            }

        } else {
            mixerItemList =
                (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            liquorItemList =
                (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!

            recipeModel = createCustomRecipeModel(mixerItemList, liquorItemList)
        }

        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        nextTv = findViewById(R.id.next_tv)
        val cocktailsName: TextView = findViewById(R.id.cocktails_name_tv)
        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)
        val statEventIngredients: ArrayList<StatEventIngredients>? =
            intent.getParcelableArrayListExtra("statEventIngredients")

        cocktailsName.text = recipeModel!!.name

        val readyAdapter =
            AdditionalIngredientsAdapter(recipeModel!!.curatedIngredientsGarnishModels, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = readyAdapter

        closeImg.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            intent.putExtra("recipeId", recipeModel!!.id)
            intent.putExtra("statEventIngredients", statEventIngredients)
            if (recipeModel!!.id == 0) {
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
            }
            if (isFromParentChildCheck) {
                intent.putExtra("isFromParentChildCheck", isFromParentChildCheck)
                intent.putExtra("parentChildMapJson", parentChildJson)
            }
            startActivity(intent)
            finish()
        }
    }
}