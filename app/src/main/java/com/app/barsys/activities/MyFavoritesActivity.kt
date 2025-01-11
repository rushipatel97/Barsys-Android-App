package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserFavoritesModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.gson.JsonElement

class MyFavoritesActivity : BaseActivity(), ResponseInterface, FavoritesAdapter.DeleteCount {

    private lateinit var backImg: ImageView
    private lateinit var mainBGLayout: View
    private lateinit var myFavoritesRv: RecyclerView
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private val userRecipeModels: ArrayList<UserRecipeModel> = ArrayList()
    private val userFavoritesModelList: ArrayList<UserFavoritesModel> = ArrayList()
    private lateinit var noDataFoundTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_favorites)
        init()
        setFavoriteLayout()
    }

    private fun setFavoriteLayout() {
        val userFavoritesModels: List<UserFavoritesModel> =
            AppDatabase.getDatabase(this)?.favRecipeDao()?.getAll()!!
        recipeModels.clear()
        userRecipeModels.clear()
        userFavoritesModelList.clear()
        userFavoritesModelList.addAll(userFavoritesModels)
        if (userFavoritesModels.size > 0) {
            noDataFoundTv.visibility = View.GONE
            myFavoritesRv.visibility = View.VISIBLE
            for (i in userFavoritesModels.indices) {
                val recipeModel: RecipeModel? =
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(
                        userFavoritesModels[i].fkCuratedRecipeDisp
                    )
                if (recipeModel != null) {
                    recipeModels.add(recipeModel)
                }
                val userRecipeModel: UserRecipeModel? =
                    AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(
                        userFavoritesModels[i].fkCustomRecipeDisp
                    )
                if (userRecipeModel != null) {
                    userRecipeModels.add(userRecipeModel)
                }
            }

            for (uRV in userRecipeModels) {
                val recipeModel = RecipeModel()
                recipeModel.id = uRV.id
                recipeModel.name = uRV.name
                recipeModel.image = uRV.image
                recipeModel.likecount = 1
                recipeModel.isCustom = 1
                recipeModel.likedByYou = uRV.likedByYou
                recipeModels.add(recipeModel)
            }

            val readyAdapter =
                FavoritesAdapter(
                    Config.getRecipes(this, recipeModels) as ArrayList<RecipeModel>,
                    this,
                    this
                )
            myFavoritesRv.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            myFavoritesRv.adapter = readyAdapter
            myFavoritesRv.onFlingListener = null

            AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                myFavoritesRv,
                this,
                Config.getRecipes(this, recipeModels),
                myFavoritesRv.layoutManager as LinearLayoutManager
            )

        } else {
            noDataFoundTv.visibility = View.VISIBLE
            myFavoritesRv.visibility = View.GONE
        }

    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        myFavoritesRv = findViewById(R.id.myFavoritesRv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        mainBGLayout = findViewById(R.id.mainBGLayout)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }


        backImg.setOnClickListener { finish() }
    }

    @Deprecated("Deprecated in Java")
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
                return
            }
            val id1: Int? = data?.getIntExtra("id", 0)
            if (id1 != 0) {
                recipeModels.removeIf { it.id == id1 }
                myFavoritesRv.adapter?.notifyDataSetChanged()

                val returnIntent = Intent()
                returnIntent.putExtra("isLike", false)
                returnIntent.putExtra("id", id1)
                setResult(Activity.RESULT_OK, returnIntent)
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {

    }

    override fun onDeleteCount(position: Int) {
        if (userFavoritesModelList.isNotEmpty()) {
            userFavoritesModelList.removeAt(position)
            if (userFavoritesModelList.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
                myFavoritesRv.visibility = View.GONE
            }

        }
    }
}