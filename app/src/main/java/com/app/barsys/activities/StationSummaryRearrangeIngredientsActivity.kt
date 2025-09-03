package com.app.barsys.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.barsys.adapter.RearrangeIngredientsAdapter
import com.app.barsys.adapter.StationSummaryRearrangeAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.ActivityStationSummaryRearrangeIngredientsBinding
import com.app.barsys.databinding.CustomDialogRearrangeBinding
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class StationSummaryRearrangeIngredientsActivity : BaseActivity() {

    private lateinit var binding: ActivityStationSummaryRearrangeIngredientsBinding
    private val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val commonIngredientsList by lazy { ArrayList<StationModel>() }
    private val stationList =
        AppDatabase.getDatabase(this@StationSummaryRearrangeIngredientsActivity)?.stationDao()?.all
    private val stationSummaryAdapter by lazy {
        StationSummaryRearrangeAdapter(
            commonIngredientsList,
            this@StationSummaryRearrangeIngredientsActivity
        ) { stationModel, stationName1, position, onSwap ->

            showSwapDialog(stationModel.toMutableList(), stationName1, position)
            { oldId, newId, oldPos, newPos ->

                println("Swapped IDs: oldId=$oldId, newId=$newId")

                // ✅ Update with Int IDs
                //  commonIngredientsList[oldPos].ingredient = newId
                //  commonIngredientsList[newPos].ingredient = oldId
                // ✅ Swap ingredient IDs
                val oldIngredient = commonIngredientsList[oldPos].ingredient
                val oldQty = commonIngredientsList[oldPos].quentity

                commonIngredientsList[oldPos].ingredient = commonIngredientsList[newPos].ingredient
                commonIngredientsList[oldPos].quentity = commonIngredientsList[newPos].quentity

                commonIngredientsList[newPos].ingredient = oldIngredient
                commonIngredientsList[newPos].quentity = oldQty
                // Trigger adapter’s callback
                onSwap(oldId, newId, oldPos, newPos)
            }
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
                val parent = Config.getParentIngredient(
                    this@StationSummaryRearrangeIngredientsActivity,
                    ingredient
                )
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

    private fun showSwapDialog(
        stationModel: MutableList<StationModel>,
        stationName1: String,     // clicked value (Vodka name)
        clickedPosition: Int,
        onSwapped: (oldId: Int, newId: Int, oldPos: Int, newPos: Int) -> Unit
    ) {
        val binding = CustomDialogRearrangeBinding.inflate(layoutInflater)
        val stationNameList = ArrayList<StationModel>()

        val dialog = AlertDialog.Builder(this)
            .setView(binding.root)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Build list except clicked one
        for (i in stationModel) {
            val stationName =
                AppDatabase.getDatabase(this)?.buParentIngredientDao()?.getName(i.ingredient)
            if (stationName != stationName1) {
                stationNameList.add(i)
            }
        }

        binding.rvStationSummary.layoutManager = LinearLayoutManager(this)
        binding.rvStationSummary.adapter =
            RearrangeIngredientsAdapter(stationNameList, this) { selectedItem, _ ->

                val selectedPosition =
                    stationModel.indexOfFirst { it.ingredient == selectedItem.ingredient }

                if (selectedPosition != -1) {
                    // Swap IDs in temp list
                    val temp = stationModel[clickedPosition]
                    stationModel[clickedPosition] = stationModel[selectedPosition]
                    stationModel[selectedPosition] = temp

                    // Get swapped IDs
                    val newClickedId = stationModel[clickedPosition].ingredient
                    val newSelectedId = stationModel[selectedPosition].ingredient
                    val newClickedQty = stationModel[clickedPosition].quentity
                    val newSelectedQty = stationModel[selectedPosition].quentity
                    // 🔔 Return IDs + positions
                    onSwapped(newSelectedId, newClickedId, clickedPosition, selectedPosition)
                }

                dialog.dismiss()
            }

        dialog.show()
    }

    private fun showSwapDialog1(
        stationModel: MutableList<StationModel>,
        stationName1: String,     // clicked value (Vodka)
        clickedPosition: Int,
        onSwapped: (oldValue: String, newValue: String, oldPos: Int, newPos: Int) -> Unit
    ) {
        val binding = CustomDialogRearrangeBinding.inflate(layoutInflater)
        val stationNameList = ArrayList<StationModel>()

        val dialog = AlertDialog.Builder(this)
            .setView(binding.root)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Build list except the clicked one
        for (i in stationModel) {
            val stationName =
                AppDatabase.getDatabase(this)?.buParentIngredientDao()?.getName(i.ingredient)
            if (!stationName.equals(stationName1)) {
                stationNameList.add(i)
            }
        }

        binding.rvStationSummary.layoutManager = LinearLayoutManager(this)
        binding.rvStationSummary.adapter =
            RearrangeIngredientsAdapter(stationNameList, this) { selectedItem, _ ->

                val selectedPosition =
                    stationModel.indexOfFirst { it.ingredient == selectedItem.ingredient }

                if (selectedPosition != -1) {
                    // Swap in temporary list
                    val temp = stationModel[clickedPosition]
                    stationModel[clickedPosition] = stationModel[selectedPosition]
                    stationModel[selectedPosition] = temp

                    // Get values after swap
                    val newClickedValue = AppDatabase.getDatabase(this)
                        ?.buParentIngredientDao()
                        ?.getName(stationModel[clickedPosition].ingredient) ?: ""
                    val newSelectedValue = AppDatabase.getDatabase(this)
                        ?.buParentIngredientDao()
                        ?.getName(stationModel[selectedPosition].ingredient) ?: ""

                    // 🔔 return both rows info
                    onSwapped(newSelectedValue, newClickedValue, clickedPosition, selectedPosition)
                }

                dialog.dismiss()
            }

        dialog.show()
    }

}