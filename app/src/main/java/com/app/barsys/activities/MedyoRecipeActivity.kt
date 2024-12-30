package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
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
import com.app.barsys.utils.MoreOptionCustomDialog
import com.google.gson.Gson
import com.google.gson.JsonElement

class MedyoRecipeActivity : BaseActivity(), ResponseInterface, MixListDetailsAdapter.CraftCallBack {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var medyoDetailsRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medyo_recipe)
        init()
        setData()
    }

    private fun setData() {
        val position = intent.getIntExtra("position", 0)
        val fkUserId = Config.getPrefInt(Constants.userId)

        if (position == 0) {
            getCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        } else if (position == 1) {
            getPopularCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        } else if (position == 2) {
            getWeeklyCocktailMedyo(this, fkUserId.toString(), "getCocktailMedyo")
        }
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        moreIv = findViewById(R.id.moreIv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        medyoDetailsRv = findViewById(R.id.medyoDetailsRv)
        backImg.setOnClickListener { finish() }

        val title = intent.getStringExtra("title")

        titleTv.text = title

        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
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
                    MixListDetailsAdapter(Config.getRecipes(this, recipeModels), this, this)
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean? =
                        data?.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val recipeId: Int? = data?.getIntExtra("recipeId", 0)
                        val isCustom: Boolean? =
                            data?.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)
                        val isFromParentChildCheck: Boolean? =
                            data?.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data?.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }

                    }
                }
                setResult(RESULT_OK, intent)
                finish()
            } else {
                setData()
            }
        }
    }

    override fun onCraftClick(recipeId: Int) {
        TODO("Not yet implemented")
    }
}