package com.app.barsys.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.core.content.ContextCompat
import com.app.barsys.adapter.StationSummaryAdapter
import com.app.barsys.adapter.StationSummaryRearrangeAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.ActivityStationSummaryRearrangeIngredientsBinding
import com.app.barsys.databinding.CustomDialogRearrangeBinding
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class StationSummaryRearrangeIngredientsActivity : BaseActivity(){

    private lateinit var binding: ActivityStationSummaryRearrangeIngredientsBinding
    private val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val commonIngredientsList by lazy { ArrayList<StationModel>() }
    private val stationList =
        AppDatabase.getDatabase(this@StationSummaryRearrangeIngredientsActivity)?.stationDao()?.all
    private val stationSummaryAdapter by lazy {
        StationSummaryRearrangeAdapter(
            commonIngredientsList,
            this@StationSummaryRearrangeIngredientsActivity
        ) { selectedItem, position ->
            // Show dialog when clicked
           // showDialog(selectedItem)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStationSummaryRearrangeIngredientsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getIntentInfo()
        actionsPerformed()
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
                val parent = Config.getParentIngredient(this@StationSummaryRearrangeIngredientsActivity, ingredient)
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
            this@StationSummaryRearrangeIngredientsActivity,
            StationActivity::class.java
        )
        intent.putExtra(Constants.bundleParams, bundle)
        ContextCompat.startActivity(
            this@StationSummaryRearrangeIngredientsActivity,
            intent,
            null
        )
        finish()
    }

    private fun showCustomDialog(item: String) {
        // Inflate binding instead of using findViewById
        val binding = CustomDialogRearrangeBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(this)
            .setView(binding.root)
            .create()

      /*  // Access views directly via binding
        binding.dialogText.text = "You clicked: $item"

        binding.okButton.setOnClickListener {
            dialog.dismiss()
        }
*/
        dialog.show()
    }

}