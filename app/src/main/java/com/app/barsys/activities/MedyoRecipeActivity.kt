package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.MedyoDataModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.gson.Gson
import com.google.gson.JsonElement

class MedyoRecipeActivity : BaseActivity(), ResponseInterface {
    private lateinit var backImg: ImageView
    private lateinit var titleTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var medyoDetailsRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medyo_recipe)
        init()
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        medyoDetailsRv = findViewById(R.id.medyoDetailsRv)
        backImg.setOnClickListener { finish() }

        val title = intent.getStringExtra("title")
        val position = intent.getIntExtra("position", 0)

        titleTv.text = title
        val fkUserId = Config.getPrefInt(Constants.userId)

        if (position == 0) {
            getCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        } else if (position == 1) {
            getPopularCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        } else if (position == 2) {
            getWeeklyCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getCocktailMedyo", true)) {
            val response = parseJson(jsonElement!!)
            val recipeModels: ArrayList<RecipeModel> = ArrayList()

            if (response == null) {
                noDataFoundTv.visibility = View.VISIBLE
                return
            }

            for (item in response.items) {
                AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(item.itemId.toInt())?.let {
                    recipeModels.add(
                        it
                    )
                }
            }

            if (!recipeModels.isNullOrEmpty()) {
                val readyAdapter =
                    MixListDetailsAdapter(Config.getRecipes(this, recipeModels), this)
                val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                medyoDetailsRv.layoutManager = layoutManager
                medyoDetailsRv.adapter = readyAdapter
                medyoDetailsRv.onFlingListener = null

                AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                    medyoDetailsRv,
                    this,
                    Config.getRecipes(this, recipeModels),
                    medyoDetailsRv.layoutManager as LinearLayoutManager
                )
            }
        }
    }

    private fun parseJson(jsonString: JsonElement): MedyoDataModel? {
        if (jsonString.isJsonObject) {
            return Gson().fromJson(jsonString, MedyoDataModel::class.java)
        } else {
            return null
        }

    }
}