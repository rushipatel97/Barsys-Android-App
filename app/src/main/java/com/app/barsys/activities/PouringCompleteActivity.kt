package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StatEventIngredients
import com.app.barsys.utils.Constants

class PouringCompleteActivity : BaseActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nextTv: TextView
    private lateinit var skipTv: TextView
    private var recipeModel: RecipeModel? = null
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_complete)

        registerScreenName(javaClass.simpleName)

        activity = this

        val recipeId = intent.getIntExtra("recipeId", 0)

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
        skipTv = findViewById(R.id.skip_tv)
        val cocktailsName: TextView = findViewById(R.id.cocktails_name_tv)
        val statEventIngredients: ArrayList<StatEventIngredients>? =
            intent.getParcelableArrayListExtra("statEventIngredients")

        cocktailsName.text = recipeModel!!.name

        closeImg.setOnClickListener { finish() }

        var isAdditionalIngredient = false

        for (additional in recipeModel!!.curatedIngredientsGarnishModels) {
            if (additional.requiredExtra == 1) {
                isAdditionalIngredient = true
                break
            }
        }

        if (!isAdditionalIngredient) {
            nextTv.visibility = View.GONE
            skipTv.text = "Next"
        }

        nextTv.setOnClickListener {
            val intent = Intent(this, PouringAdditionalIngredientsActivity::class.java)
            intent.putExtra("recipeId", recipeModel!!.id)
            intent.putExtra("statEventIngredients", statEventIngredients)
            if (recipeModel!!.id == 0) {
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
            }
            val isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
            if (isFromParentChildCheck) {
                val parentChildMapJson = intent.getStringExtra("parentChildMapJson")
                intent.putExtra("isFromParentChildCheck", true)
                intent.putExtra("parentChildMapJson", parentChildMapJson)
            }
            startActivity(intent)
            finish()
        }

        skipTv.setOnClickListener {
            val intent = Intent(this, PouringDrinkCompletedActivity::class.java)
            intent.putExtra("recipeId", recipeModel!!.id)
            intent.putExtra("statEventIngredients", statEventIngredients)
            if (recipeModel!!.id == 0) {
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
            }
            val isFromParentChildCheck = intent.getBooleanExtra("isFromParentChildCheck", false)
            if (isFromParentChildCheck) {
                val parentChildMapJson = intent.getStringExtra("parentChildMapJson")
                intent.putExtra("isFromParentChildCheck", true)
                intent.putExtra("parentChildMapJson", parentChildMapJson)
            }
            startActivity(intent)
            finish()
        }
    }
}