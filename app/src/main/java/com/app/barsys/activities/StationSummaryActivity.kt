package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import androidx.core.content.ContextCompat
import com.app.barsys.adapter.StationSummaryAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.ActivityStationSummaryBinding
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class StationSummaryActivity : BaseActivity() {
    private lateinit var binding: ActivityStationSummaryBinding
    private val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val commonIngredientsList by lazy { ArrayList<StationModel>() }
    private val stationList =
        AppDatabase.getDatabase(this@StationSummaryActivity)?.stationDao()?.all
    private val stationSummaryAdapter by lazy {
        StationSummaryAdapter(
            commonIngredientsList,
            this@StationSummaryActivity
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStationSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getIntentInfo()
        actionsPerformed()
        /*setAdapter()*/
        binding.btnRearrange.setOnClickListener {
            if (intent.extras != null) {
                if (intent?.extras!!.containsKey(Constants.bundleParams)) {
                    val argbundle = intent?.extras!!.getBundle(Constants.bundleParams)
                    if (argbundle != null) {
                        if (argbundle.containsKey(Constants.isSerializableExtra)) {
                            val serializableData =
                                argbundle.getParcelableArrayList<CuratedIngredientsBaseModel>(
                                    Constants.isSerializableExtra
                                )

                            val bundle = Bundle()
                            bundle.putParcelableArrayList(
                                Constants.isSerializableExtra,
                                serializableData
                            )
                            bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)

                            val intent =
                                Intent(this, StationSummaryRearrangeIngredientsActivity::class.java)
                            intent.putExtra(Constants.bundleParams, bundle)
                            startActivity(intent)
                            finish()
                        }
                    }
                }
            }

        }
    }

    private fun getIntentInfo() {
        if (intent.extras != null) {
            if (intent?.extras!!.containsKey(Constants.bundleParams)) {
                val argbundle = intent?.extras!!.getBundle(Constants.bundleParams)
                if (argbundle != null) {
                    if (argbundle.containsKey(Constants.isSerializableExtra)) {
                        val serializableData =
                            argbundle.getParcelableArrayList<CuratedIngredientsBaseModel>(Constants.isSerializableExtra)
                        if (!serializableData.isNullOrEmpty()) {
                            if (stationList.isNullOrEmpty()) {
                                ingredientList.addAll(serializableData)
                            } else {
                                ingredientList.addAll(serializableData)
                                for (station in stationList) {
                                    val stationName =
                                        AppDatabase.getDatabase(this)?.buParentIngredientDao()
                                            ?.getName(station.id)
                                    if (stationName != null) {
                                        for (ingredient in ingredientList) {
                                            val parentId =
                                                AppDatabase.getDatabase(this)?.ingredientsDao()
                                                    ?.getParentIngredientIdByName(ingredient.name)
                                            if (parentId != null) {
                                                val parentName = AppDatabase.getDatabase(this)
                                                    ?.buParentIngredientDao()?.getName(parentId)
                                                if (stationName == parentName) {
                                                    ingredient.baseQuantValue = station.quentity
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            setParentsList()
                        }
                    }
                }
            }
        }
    }

    private fun setParentsList() {
        val parentsList = Config.getParentIngredientsList(this, ingredientList)
        commonIngredientsList.clear()
        val stationMap = stationList?.associateBy { it.ingredient }
        parentsList.forEachIndexed { index, parentIngredient ->
            val stationModel = StationModel().apply {
                ingredient = parentIngredient.id
                station_name = (index + 1).toString()
                type = parentIngredient.ingredient_category_id.toString()
                perishable = parentIngredient.perishable
                quentity = stationMap?.get(parentIngredient.id)?.quentity ?: 750.0
            }
            commonIngredientsList.add(stationModel)
        }
        setAdapter()
    }


    private fun setAdapter() {
        binding.rvStationSummary.adapter = stationSummaryAdapter
        stationSummaryAdapter.notifyItemRangeChanged(
            0,
            commonIngredientsList.size
        )
    }

    private fun actionsPerformed() {
        binding.btnProceed.setOnClickListener {
            ingredientList.forEach { ingredient ->
                val parent = Config.getParentIngredient(this@StationSummaryActivity, ingredient)
                parent?.let { parentIngredient ->
                    val matchingStation =
                        commonIngredientsList.find { it.ingredient == parentIngredient.id }
                    matchingStation?.let {
                        ingredient.baseQuantValue = it.quentity
                    }
                }
            }
            openActivity()
        }
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun openActivity() {
        val bundle = Bundle()
        bundle.putParcelableArrayList(
            Constants.isSerializableExtra,
            ingredientList
        )
        bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)
        val intent = Intent(
            this@StationSummaryActivity,
            StationActivity::class.java
        )
        intent.putExtra(Constants.bundleParams, bundle)
        ContextCompat.startActivity(
            this@StationSummaryActivity,
            intent,
            null
        )
        finish()
    }

}

/*
data class StationItem(
    val name: String,
    var drinkML: Int,
    val drinkMLCount: Int
)*/
