package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.ExploreRecipeDetailsAdapter
import com.app.barsys.adapter.RecipeListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel

class RecipeListActivity : BaseActivity(), RecipeListAdapter.SelectedRecipe {
    private lateinit var recipeRv: RecyclerView
    private var filterRecipeModels: List<RecipeModel> = ArrayList()
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_list)
        init()
        setAdapter()
    }

    private fun setAdapter() {
        filterRecipeModels = ArrayList<RecipeModel>()
        filterRecipeModels = AppDatabase.getDatabase(this)!!.recipeDao()?.all!!

        val readyAdapter = RecipeListAdapter(filterRecipeModels, this, this)
        recipeRv.layoutManager = LinearLayoutManager(this)
        recipeRv.adapter = readyAdapter
    }

    private fun init() {
        recipeRv = findViewById(R.id.recipeRv)
        val backImg: ImageView = findViewById(R.id.backImg)

        backImg.setOnClickListener {
            finish()
        }
    }

    override fun getRecipe(position: Int, recipeModel: RecipeModel) {
        val intent = Intent()
        intent.putExtra("item", recipeModel)
        setResult(RESULT_OK, intent)
        finish()
    }
}