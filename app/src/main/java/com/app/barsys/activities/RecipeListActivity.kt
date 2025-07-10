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
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.urbanairship.analytics.CustomEvent
import kotlin.concurrent.thread

class RecipeListActivity : BaseActivity(), RecipeListAdapter.SelectedRecipe {
    private lateinit var recipeRv: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchIcon: ImageView
    private var filterRecipeModels: ArrayList<RecipeModel> = ArrayList()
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
        filterRecipeModels =
            (AppDatabase.getDatabase(this)!!.recipeDao()?.all as ArrayList<RecipeModel>?)!!
        val userId: Int = Config.getPrefInt(Constants.userId)
        val userRecipeModelList =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!

        if (!userRecipeModelList.isNullOrEmpty()) {
            for (customRecipe in userRecipeModelList) {
                filterRecipeModels.add(0, setCustomRecipeData(customRecipe.id))
            }
        }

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

    private fun setCustomRecipeData(recipeId: Int): RecipeModel {
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
        val stringBuilder = java.lang.StringBuilder()

        val recipeModel = RecipeModel()
        recipeModel.name = userRecipeModel.name
        recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
        recipeModel.isCustom = 1
        recipeModel.id = userRecipeModel.id
        recipeModel.image = userRecipeModel.image
        recipeModel.description = userRecipeModel.description
        recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
        recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
        recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
        recipeModel.authorName = userRecipeModel.authorName
        recipeModel.likedByYou = userRecipeModel.likedByYou

        val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

        val userCuratedIngredientsBaseModel =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedIngredientsBaseModel!!) {
            val curatedMixer = CuratedIngredientsBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
            curatedMixer.name = mixer.name
            bases.add(curatedMixer)
            stringBuilder.append(mixer.name).append(", ")
        }
        recipeModel.curatedIngredientsBaseModels = bases

        val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

        val userCuratedMixersBaseModels =
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedMixersBaseModels!!) {
            val curatedMixer = CuratedMixersBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.mixerQuantValue = mixer.mixerQuantValue
            curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
            curatedMixer.name = mixer.name
            mixers.add(curatedMixer)
            stringBuilder.append(mixer.name).append(", ")
        }
        recipeModel.curatedMixersBaseModels = mixers

        val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

        val userCuratedIngredientsGarnishModels =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                ?.getAllById(recipeId)

        for (mixer in userCuratedIngredientsGarnishModels!!) {
            if (mixer.requiredExtra == 1) {
                val curatedMixer = CuratedIngredientsGarnishModel()
                curatedMixer.name = AppDatabase.getDatabase(this)?.garnishDao()
                    ?.getNameById(mixer.fkIngredientGarnish)
                curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                curatedMixer.garnishQuantMetric =
                    if (mixer.garnishQuantMetric.isNullOrEmpty()) 0 else mixer.garnishQuantMetric!!.toInt()
                curatedMixer.requiredExtra = mixer.requiredExtra
                garnishes.add(curatedMixer)
                stringBuilder.append(curatedMixer.name).append(", ")
            }

        }
        var s = stringBuilder.toString().trim { it <= ' ' }
        if (s.endsWith(",")) {
            s = s.substring(0, s.length - 1)
        }
        s = s.split(",").joinToString(", ") { word ->
            word.trim().lowercase().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase() else it.toString()
            }
        }

        recipeModel.recipesIngredients = s
        recipeModel.curatedIngredientsGarnishModels = garnishes
        return recipeModel
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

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
                if (p0.toString().trim().length >= 3) {
                    airshipRecipeSearch(searchEditText.text.toString())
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
        recipeRv.adapter = readyAdapter
    }

    override fun getRecipe(position: Int, recipeModel: RecipeModel) {
        val intent = Intent()
        intent.putExtra("item", recipeModel.id)
        setResult(RESULT_OK, intent)
        finish()
    }

    private fun airshipRecipeSearch(recipeName: String) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("searched_recipe_by_user") //"device_connection_seen"
            builder.addProperty("recipeName", recipeName)
            val customEvent = builder.build()
            customEvent.track()
        }
    }
}