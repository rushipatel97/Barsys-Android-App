package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.RecipeListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent

class RecipeListActivity : BaseActivity(), RecipeListAdapter.SelectedRecipe {
    private lateinit var recipeRv: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchIcon: ImageView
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

        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            recipeRv,
            this,
            filterRecipeModels,
            recipeRv.layoutManager as LinearLayoutManager
        )
    }

    private fun init() {
        recipeRv = findViewById(R.id.recipeRv)
        searchEditText = findViewById(R.id.searchEditText)
        searchIcon = findViewById(R.id.searchIcon)
        val backImg: ImageView = findViewById(R.id.backImg)

        backImg.setOnClickListener {
            finish()
        }
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                setSearchableData(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }
    }

    private fun setSearchableData(searchText: String) {
        val filteredList = filterRecipeModels.filter { item ->
            item.name.contains(searchText, ignoreCase = true)
        }
        val readyAdapter = RecipeListAdapter(filteredList, this, this)
        recipeRv.adapter=readyAdapter
    }

    override fun getRecipe(position: Int, recipeModel: RecipeModel) {
        val intent = Intent()
        intent.putExtra("item", recipeModel.id)
        setResult(RESULT_OK, intent)
        finish()
    }
}