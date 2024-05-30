package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserFavoritesModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.gson.JsonElement

class MyFavoritesActivity : BaseActivity(), ResponseInterface {

    private lateinit var backImg: ImageView
    private lateinit var myFavoritesRv: RecyclerView
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private val userRecipeModels: ArrayList<UserRecipeModel> = ArrayList()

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

        val readyAdapter = FavoritesAdapter(Config.getRecipes(this, recipeModels) as ArrayList<RecipeModel>, this)
        myFavoritesRv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        myFavoritesRv.adapter = readyAdapter
        myFavoritesRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        myFavoritesRv = findViewById(R.id.myFavoritesRv)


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
                setResult(RESULT_OK)
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {

    }
}