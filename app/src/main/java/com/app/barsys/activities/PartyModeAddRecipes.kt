package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeAddRecipesAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PartyModeAddRecipes : BaseActivity(), PartyModeAddRecipesAdapter.IngredientsMisMatch {
    private lateinit var ivBack: ImageView
    private lateinit var tvAFTitle: TextView
    private lateinit var rvAddRecipes: RecyclerView
    private lateinit var etSearchMixlist: EditText
    private lateinit var tvNoDataAvailable: TextView
    private lateinit var ivSearch: ImageView
    private lateinit var partyModeAddRecipesAdapter: PartyModeAddRecipesAdapter
    private val recipesList = ArrayList<RecipeModel>()
    private var searchTxt: String? = null
    private var recipeModel = RecipeModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_party_mode_add_recipes)
        init()
    }

    private fun init() {
        ivBack = findViewById(R.id.ivBack)
        tvAFTitle = findViewById(R.id.tvAFTitle)
        rvAddRecipes = findViewById(R.id.rvAddRecipes)
        tvNoDataAvailable = findViewById(R.id.tvNoDataAvailable)
        etSearchMixlist = findViewById(R.id.etSearchMixlist)
        ivSearch = findViewById(R.id.ivSearch)
        setData()
        clickListeners()
        searchRecipes()
    }

    private fun setData() {
        tvAFTitle.text = String.format("Add Recipes")
        setRecipes()
    }

    private fun clickListeners() {
        ivBack.setOnClickListener {
            finish()
        }
        ivSearch.setOnClickListener {
            searchTxt = null
            etSearchMixlist.setText("".trim())
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.search_icon, null))
            setRecipes()
        }
    }

    private fun setRecipes() {
        recipesList.clear()
        val curatedRecipes = AppDatabase.getDatabase(this)?.recipeDao()?.all
        val userCuratedRecipes = AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(
            Config.getPrefInt(
                Constants.userId
            )
        )
        if (!userCuratedRecipes.isNullOrEmpty()) {
            userCuratedRecipes.forEach { userRecipe ->
                if (userRecipe.userCuratedIngredientsBaseModels.size + userRecipe.userCuratedMixersBaseModels.size <= 6) {
                    val recipeModel = RecipeModel()
                    recipeModel.id = userRecipe.id
                    recipeModel.name = userRecipe.name
                    recipeModel.image = userRecipe.image
                    recipeModel.recipesIngredients = userRecipe.recipesIngredients
                    recipesList.add(recipeModel)
                }
            }
        }
        if (!curatedRecipes.isNullOrEmpty()) {
            curatedRecipes.forEach { curatedRecipe ->
                if (curatedRecipe.curatedIngredientsBaseModels.size + curatedRecipe.curatedMixersBaseModels.size <= 6) {
                    recipesList.add(curatedRecipe)
                }
            }
        }
        partyModeAddRecipesAdapter = PartyModeAddRecipesAdapter(this, recipesList, this)
        rvAddRecipes.adapter = partyModeAddRecipesAdapter
        partyModeAddRecipesAdapter.notifyItemRangeChanged(0, recipesList.size - 1)
    }

    private fun searchRecipes() {
        etSearchMixlist.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    doSearchFilteration(s.toString().trim())
                } else {
                    doSearchFilteration("".trim())
                }
            }

            override fun afterTextChanged(s: Editable?) {

            }
        })
    }

    private fun doSearchFilteration(search: String?) {
        searchTxt = search
        if (searchTxt.isNullOrEmpty()) {
            rvAddRecipes.visibility = View.VISIBLE
            tvNoDataAvailable.visibility = View.GONE
            setRecipes()
            setSearchIcon(true)
        } else {
            val filteredList = recipesList.filter {
                it.name.lowercase().trim().contains(searchTxt!!.lowercase().trim())
            }

            if (filteredList.isNotEmpty()) {
                partyModeAddRecipesAdapter.searchFilteration(filteredList)
                rvAddRecipes.visibility = View.VISIBLE
                tvNoDataAvailable.visibility = View.GONE
            } else {
                rvAddRecipes.visibility = View.GONE
                tvNoDataAvailable.visibility = View.VISIBLE
                partyModeAddRecipesAdapter.notifyDataSetChanged()
            }
            setSearchIcon(false)
        }
    }

    private fun setSearchIcon(isSearchEmpty: Boolean) {
        if (isSearchEmpty) {
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.search_icon, null))
        } else {
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.close_img, null))
        }
    }

    override fun ingredientsMismatch(id: Int) {
        val stationItemList = AppDatabase.getDatabase(this)?.stationDao()?.all
        val curatedRecipe = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(id)
        if (curatedRecipe == null) {
            val userCuratedRecipe = AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(id)
            if (userCuratedRecipe != null) {
                recipeModel.id = userCuratedRecipe.id
                recipeModel.name = userCuratedRecipe.name
                recipeModel.image = recipeModel.image
                for (base in userCuratedRecipe.userCuratedIngredientsBaseModels) {
                    val curatedIngredientBaseModel = CuratedIngredientsBaseModel()
                    curatedIngredientBaseModel.id = base.id
                    curatedIngredientBaseModel.fkIngredientBase = base.fkIngredientBase
                    curatedIngredientBaseModel.name = base.name
                    curatedIngredientBaseModel.fkNewIngredientBase = base.fkNewIngredientBase
                    curatedIngredientBaseModel.baseQuantValue =
                        base.baseQuantValue!!.trim().toDouble()
                    curatedIngredientBaseModel.baseQuantMetric = base.baseQuantMetric
                    curatedIngredientBaseModel.fkRecipeDisp = base.fkCustomRecipeDisp
                    recipeModel.curatedIngredientsBaseModels.add(curatedIngredientBaseModel)
                }

                for (mixer in userCuratedRecipe.userCuratedMixersBaseModels) {
                    val curatedMixerBaseModel = CuratedMixersBaseModel()
                    curatedMixerBaseModel.id = mixer.id
                    curatedMixerBaseModel.name = mixer.name
                    curatedMixerBaseModel.fkIngredientMixer = mixer.fkIngredientMixer
                    curatedMixerBaseModel.mixerQuantValue = mixer.mixerQuantValue
                    curatedMixerBaseModel.mixerQuantMetric = mixer.mixerQuantMetric
                    curatedMixerBaseModel.fkRecipeDisp = mixer.fkCustomRecipeDisp
                    recipeModel.curatedMixersBaseModels.add(curatedMixerBaseModel)
                }
            }
        } else {
            recipeModel = curatedRecipe
        }

        var ingredientsMisMatch = false
        outerLoop@ for (station in stationItemList!!) {
            for (base in recipeModel.curatedIngredientsBaseModels) {
                val parent_ingredient_id =
                    AppDatabase.getDatabase(this)?.ingredientsDao()?.getParentIngredientId(base.id)
                if (parent_ingredient_id != station.ingredient) {
                    ingredientsMisMatch = true
                    break@outerLoop
                }
            }
            for (mixer in recipeModel.curatedMixersBaseModels) {
                val parent_ingredient_id =
                    AppDatabase.getDatabase(this)?.mixersDao()?.getParentIngredientId(mixer.id)
                if (parent_ingredient_id != station.ingredient) {
                    ingredientsMisMatch = true
                    break@outerLoop
                }
            }
        }

        if (ingredientsMisMatch) {

        } else {
            val intent = Intent()
            intent.putExtra(Constants.recipeID, id)
            setResult(Activity.RESULT_OK, intent)
            finish()
        }
    }
}