package com.app.barsys.activities

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.app.barsys.adapter.CoasterBarIngredientsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.databinding.ActivityIngredientsBinding
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants.AddUserInventoryBaseGetApiCall
import com.app.barsys.utils.Constants.AddUserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.IngredientMixerApiCall
import com.app.barsys.utils.Constants.IngredientsApiCall
import com.app.barsys.utils.Constants.isDeviceConnectRedirection
import com.app.barsys.utils.Constants.isIngredients
import com.app.barsys.utils.Constants.isScreenRedirection
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.JsonElement
import kotlinx.coroutines.launch


class IngredientsActivity : BaseActivity(), ResponseInterface {
    private lateinit var binding: ActivityIngredientsBinding
    private var ingredientsList: ArrayList<IngredientsTable> = arrayListOf()
    private var mixList: ArrayList<IngredientsTable> = arrayListOf()
    private var ingredientNamesList: ArrayList<String> = arrayListOf()
    private var totalInventoryCallsToMake = 0
    private var inventoryResponseCount = 0
    private var myProgressDialog: MyProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ingredientNamesList = intent.getStringArrayListExtra("ingredients_list")
            ?.distinct()?.let { ArrayList(it) } ?: arrayListOf()

        val userInventoryBaseModels = AppDatabase.getDatabase(this@IngredientsActivity)
            ?.userInventoryBaseDao()?.allCurated ?: mutableListOf()
        val userInventoryMixerModels =
            AppDatabase.getDatabase(this@IngredientsActivity)?.userInventoryMixerDao()?.allCurated
                ?: mutableListOf()

        val baseNames = userInventoryBaseModels.mapNotNull { it.name }
        val mixerNames = userInventoryMixerModels.mapNotNull { it.name }
        val inventoryNameSet = (baseNames + mixerNames).toSet()

        val newIngredientList = ingredientNamesList.filterNot { it in inventoryNameSet }

        totalInventoryCallsToMake = newIngredientList.size

        myProgressDialog = MyProgressDialog.show(this, "", "")
        getIngredientsApicall(this, IngredientsApiCall)

        binding.btnProceed.setOnClickListener {
            callAPIForStoreIngredient(newIngredientList)
        }
        binding.backImg.setOnClickListener {
            finish()
        }
    }

    private fun callAPIForStoreIngredient(newIngredientList: List<String>) {
        inventoryResponseCount = 0

        if (totalInventoryCallsToMake == 0) {
            Toast.makeText(this, "No new ingredients to add.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            newIngredientList.forEach { data ->
                ingredientsList.firstOrNull { it.name == data }?.let { result ->
                    val model = UserInventoryBaseModel(
                        0,
                        1,
                        0,
                        0,
                        0,
                        getPrefInt(userId),
                        result.parent_ingredient_id,
                        "0",
                        0,
                        0,
                        ""
                    )
                    addUserInventoryBase(
                        this@IngredientsActivity,
                        model,
                        AddUserInventoryBaseGetApiCall
                    )
                }
                mixList.firstOrNull { it.name == data }?.let { result ->
                    val model = UserInventoryMixerModel(
                        0,
                        1,
                        0,
                        0,
                        0,
                        getPrefInt(userId),
                        result.parent_ingredient_id,
                        "0",
                        0,
                        0,
                        ""
                    )
                    addUserInventoryMixer(
                        this@IngredientsActivity,
                        model,
                        AddUserInventoryMixerGetApiCall
                    )
                }
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        try {
            when (tag?.lowercase()) {
                IngredientsApiCall.lowercase() -> {
                    ingredientsList = IngredientsTable.getIngredients(jsonElement)
                    getIngredientMixerApicall(this, IngredientMixerApiCall)
                }

                IngredientMixerApiCall.lowercase() -> {

                    mixList = IngredientsTable.getIngredients(jsonElement)

                    val adapter = CoasterBarIngredientsAdapter(ingredientNamesList)
                    binding.rvIngredients.adapter = adapter
                }

                AddUserInventoryBaseGetApiCall.lowercase(), AddUserInventoryMixerGetApiCall.lowercase() -> {
                    inventoryResponseCount++
                    if (inventoryResponseCount >= totalInventoryCallsToMake) {
                        Toast.makeText(
                            this,
                            "All ingredients added successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                        isIngredients = "ingredients"
                        isDeviceConnectRedirection = "0"
                        isScreenRedirection = "1"
                        setResult(RESULT_OK)
                        finish()
                    }

                    val db = AppDatabase.getDatabase(this) ?: return
                    if (tag.equals(AddUserInventoryMixerGetApiCall, ignoreCase = true)) {
                        val model = UserInventoryMixerModel.getMixerInventory(jsonElement)
                        val count = db.userInventoryMixerDao().getCount(model.id)
                        if (count > 0) {
                            db.userInventoryMixerDao().update(model)
                        } else {
                            db.userInventoryMixerDao().insert(model)
                        }
                    } else {
                        val model = UserInventoryBaseModel.getBaseInventory(jsonElement)
                        val count = db.userInventoryBaseDao().getCount(model.id)
                        if (count > 0) {
                            db.userInventoryBaseDao().update(model)
                        } else {
                            db.userInventoryBaseDao().insert(model)
                        }
                    }
                }
            }
            myProgressDialog!!.dismiss()
        } catch (e: Exception) {
            e.printStackTrace()
            myProgressDialog!!.dismiss()
            Toast.makeText(this, "Something went wrong: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

/*class IngredientsActivity : BaseActivity(), ResponseInterface {
    private lateinit var binding: ActivityIngredientsBinding
    private var ingredientsList: ArrayList<IngredientsTable> = arrayListOf()
    private var mixList: ArrayList<IngredientsTable> = arrayListOf()
    private var ingredientNamesList: ArrayList<String> = arrayListOf()
    private var totalInventoryCallsToMake = 0
    private var inventoryResponseCount = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ingredientNamesList =
            intent.getStringArrayListExtra("ingredients_list")?.distinct() as ArrayList<String>
        val adapter = CoasterBarIngredientsAdapter(ingredientNamesList.distinct())
        binding.rvIngredients.adapter = adapter

        getIngredientsApicall(this, IngredientsApiCall)

        binding.btnProceed.setOnClickListener {
            callAPIForStoreIngredient()
        }
    }

    private fun callAPIForStoreIngredient() {
        lifecycleScope.launch {
            val userInventoryBaseModels: MutableList<UserInventoryBaseModel> =
                AppDatabase.getDatabase(
                    this@IngredientsActivity
                )?.userInventoryBaseDao()?.allCurated!!
            val userInventoryMixerModels: MutableList<UserInventoryMixerModel> =
                AppDatabase.getDatabase(
                    this@IngredientsActivity
                )?.userInventoryMixerDao()?.allCurated!!
// Extract names from both inventories
            val baseNames = userInventoryBaseModels.map { it.name }
            val mixerNames = userInventoryMixerModels.map { it.name }

// Combine inventory names into a set for fast lookup
            val inventoryNameSet = (baseNames + mixerNames).toSet()

// Filter names NOT in inventory
            val filteredIngredientList = ingredientNamesList.filterNot { it in inventoryNameSet }

// Convert to ArrayList if needed
            val newIngredientList = ArrayList(filteredIngredientList)

            *//*val userInventoryBaseModel = UserInventoryBaseModel(
                0, 1, 0, 0, 0, getPrefInt(userId), 1198, "0", 0, 0, ""
            )*//*
      *//*      val newIngredientList = ingredientNamesList.filterNot { name ->
                userInventoryBaseModels.any { it.name == name } || userInventoryMixerModels.any { it.name == name }
            }*//*

            totalInventoryCallsToMake = newIngredientList.size
            inventoryResponseCount = 0

            newIngredientList.forEach { data ->
                val result = ingredientsList.firstOrNull { it.name == data }
                if (result != null) {
                    val userInventoryBaseModel = UserInventoryBaseModel(
                        0,                      // id
                        1,                      // isActive
                        0,                      // fkNewIngredientMixer
                        0,                      // fkbrand
                        0,                      // fkNewBrand
                        getPrefInt(userId),     // fkUserId
                        result.parent_ingredient_id,    // fkIngredientMixer
                        "0",                    // image
                        0,                      // originalQuanity
                        0,                      // remaingQuantity
                        ""                      // barcode
                    )
                    addUserInventoryBase(
                        this@IngredientsActivity,
                        userInventoryBaseModel,
                        AddUserInventoryBaseGetApiCall
                    )
                }
            }

            newIngredientList.forEach { data ->
                val result = mixList.firstOrNull { it.name == data }
                if (result != null) {
                    val userInventoryMixerModel = UserInventoryMixerModel(

                    0,                      // id
                    1,                      // isActive
                    0,                      // fkNewIngredientMixer
                    0,                      // fkbrand
                    0,                      // fkNewBrand
                    getPrefInt(userId),     // fkUserId
                    result.parent_ingredient_id,   // fkIngredientMixer
                    "0",                    // image
                    0,                      // originalQuanity
                    0,                      // remaingQuantity
                    ""                      // barcode
                )
                addUserInventoryMixer(
                    this@IngredientsActivity,
                    userInventoryMixerModel,
                    AddUserInventoryMixerGetApiCall
                )
                }
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(IngredientsApiCall, ignoreCase = true)) {
            println("IngredientsActivity  $tag   ${Gson().toJson(jsonElement)}")
            ingredientsList = IngredientsTable.getIngredients(jsonElement)
            // Now you can use ingredientsList as needed
            ingredientsList.forEach {
                println("Ingredient ID: ${it.id}, Name: ${it.name}")
            }
            getIngredientMixerApicall(this, IngredientMixerApiCall)

        } else if (tag.equals(IngredientMixerApiCall, ignoreCase = true)) {
            mixList = IngredientsTable.getIngredients(jsonElement)
            println("IngredientsActivity  $tag   ${Gson().toJson(jsonElement)}")
            mixList.forEach {
                println("Ingredient ID mixList : ${it.id}, Name: ${it.name}")
            }

        } else if (tag.equals(AddUserInventoryMixerGetApiCall) || tag.equals(AddUserInventoryBaseGetApiCall)) {
            println("IngredientsActivity  $tag   ${Gson().toJson(jsonElement)}")
            inventoryResponseCount++

            if (inventoryResponseCount >= totalInventoryCallsToMake) {
                if (!isLiquorSelect) {
                    val inventoryMixerModel: UserInventoryMixerModel =
                        UserInventoryMixerModel.getMixerInventory(jsonElement)
                    val count = AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .getCount(inventoryMixerModel.id)
                    if (count > 0) {
                        showToast(resources.getString(R.string.str_mixer_already_in_list))
                        AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                            .update(inventoryMixerModel)
                    } else {
                        showToast(resources.getString(R.string.str_mixer_ingredient_added))
                        AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                            .insert(inventoryMixerModel)
                    }
                } else {
                    val userInventoryBaseModel: UserInventoryBaseModel =
                        UserInventoryBaseModel.getBaseInventory(jsonElement)
                    val count = AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .getCount(userInventoryBaseModel.id)
                    if (count > 0) {
                        showToast(resources.getString(R.string.str_liquor_already_in_list))
                        AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                            .update(userInventoryBaseModel)
                    } else {
                        showToast(resources.getString(R.string.str_liquor_ingredient_added))
                        AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                            .insert(userInventoryBaseModel)
                    }
                }
                Toast.makeText(this, "All ingredients added successfully", Toast.LENGTH_SHORT).show()
            }
        }
    }
}*/
