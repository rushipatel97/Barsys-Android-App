package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PouringDrinkCompletedActivity : BaseActivity() {

    private lateinit var closeImg: ImageView
    private var recipeModel: RecipeModel? = null
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring_drink_completed)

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
        val cocktailsName: TextView = findViewById(R.id.cocktails_name_tv)
        val ingredient_tv: TextView = findViewById(R.id.ingredient_tv)
        val makeAgainTv: TextView = findViewById(R.id.make_again_tv)
        val customizeTv: TextView = findViewById(R.id.customize_tv)
        val item_name_tv: TextView = findViewById(R.id.item_name_tv)
        val info_tv: TextView = findViewById(R.id.info_tv)
        val doneTv: TextView = findViewById(R.id.done_tv)

        cocktailsName.text = recipeModel!!.name

        if (recipeModel!!.isCustom == 1) {
            val garnishModels: List<UserCuratedIngredientsGarnishModel> =
                AppDatabase.getDatabase(this)!!.userCuratedIngredientsGarnishDao()
                    .getAllNotRequired(recipeModel!!.id)
            val stringBuilder = StringBuilder()

            for (i in garnishModels.indices) {
                val name = AppDatabase.getDatabase(this)!!.garnishDao()!!
                    .getNameById(garnishModels[i].fkIngredientGarnish)
                if (i + 1 == garnishModels.size) {
                    stringBuilder.append(name)
                } else {
                    stringBuilder.append(name).append("\n")
                }
            }

            ingredient_tv.text = stringBuilder.toString().trim()

        } else {
            ingredient_tv.text = Config.getNonRequiredGarnish(this, recipeModel!!.id, true)!![0]
        }

        if (ingredient_tv.text.toString().trim().isEmpty()) {
            info_tv.visibility = View.GONE
            item_name_tv.text = "Your drink is completed. Enjoy!"
        }

        makeAgainTv.setOnClickListener {

            if (BarsysApplication.drinkStarted) {
                showToast("Please lift glass to complete the previous make process.")
                return@setOnClickListener
            }
            val intent = Intent(this, PouringActivity::class.java)
            intent.putExtra("recipeId", recipeModel!!.id)
            if (recipeModel!!.id == 0) {
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
            }
            startActivity(intent)
            finish()
        }

        customizeTv.setOnClickListener {
            if (BarsysApplication.drinkStarted) {
                showToast("Please lift glass to complete the previous make process.")
                return@setOnClickListener
            }
            /*val intent = Intent(this, RecipeActivity::class.java)
            intent.putExtra("tab", 2)
            intent.putExtra("recipeId", recipeModel.id)
            intent.putExtra("fromRecipeDetails", true)
            intent.putExtra("fromCustomizePouring", true)
            if (recipeModel.id != 0) {
                if (recipeModel.isCustom == 1) {
                    intent.putExtra("isCustom", true)
                } else {
                    intent.putExtra("isCustom", false)
                }
            } else {
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
            }

           // setResult(Activity.RESULT_OK, intent)
            startActivityForResult(intent, Constants.MoreOptionRequestCode)*/
            finish()
        }

        doneTv.setOnClickListener {
            if (BarsysApplication.drinkStarted) {
                showToast("Please lift glass to complete the previous make process.")
                return@setOnClickListener
            }
            finish()
        }

        closeImg.setOnClickListener {
            if (BarsysApplication.drinkStarted) {
                showToast("Please lift glass to complete the previous make process.")
                return@setOnClickListener
            }
            finish()
        }
    }
}