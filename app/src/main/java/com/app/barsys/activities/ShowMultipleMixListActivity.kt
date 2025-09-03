package com.app.barsys.activities

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.BarsBrandsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.databinding.ActivityShowMultipleMixListBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BARLIST
import com.app.barsys.utils.Constants.BARNAME
import com.app.barsys.utils.Constants.MULTIPLE_MIX_LIST_ID
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.Constants.isMultipleMixlist
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class ShowMultipleMixListActivity : BaseActivity() {
    private lateinit var binding: ActivityShowMultipleMixListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowMultipleMixListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        isMultipleMixlist = "0"
        isCraftScreenRedirection = "MyBarFragment"
        binding.backImg.setOnClickListener {
            finish()
        }
        getMatchedMixListsFromInventory1()
    }

    @SuppressLint("SetTextI18n")
    private fun getMatchedMixListsFromInventory1() {
        var matchedBarsBrandRecipes: List<RecipeIDNameModel>
        val matchedBarsModel = mutableListOf<BarsModel>()
        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val multipleMixlist = mutableListOf<PlayListsTable>()

        // Step 1: Get curated inventory (base + mixer)
        val baseIds = AppDatabase.getDatabase(this)!!
            .userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds = AppDatabase.getDatabase(this)!!
            .userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        // Step 2: Include children
        val baseChildIds = Constants.getChildChain(this, baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(this, mixerIds).map { it.id }

        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()
                ?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(
            AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()
                ?.getRecipesids(uniqueMixerIds) ?: emptyList()
        )

        // Step 4: Filter only valid recipes (all ingredients present)
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients =
                AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()
                    ?.getAllids(recipeId)
            val mixerIngredients =
                AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()
                    ?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels =
            AppDatabase.getDatabase(this)!!.recipeDao()?.getAllById(validRecipeIds)
                ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        val barsBrandModel: List<BarsModel> =
            AppDatabase.getDatabase(this)!!.barsDao()!!.all

        println("getBarsBrands-> ${barsBrandModel.size}")

        barsBrandModel.forEach { bar ->
            if (bar.recipes.isNotEmpty()) {
                matchedBarsBrandRecipes = bar.recipes.filter { recipeId ->
                    recipeModelIds.contains(recipeId.id)
                }

                if (matchedBarsBrandRecipes.isNotEmpty()) {
                    matchedBarsModel.add(bar)
                    println("Matched Mixologist: ${matchedBarsModel.size} ${matchedBarsBrandRecipes.size} ${bar.name} -> ${matchedBarsBrandRecipes.map { it.name }}")
                }
            }
        }

        val mixListArray =
            AppDatabase.getDatabase(this)!!.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = AppDatabase.getDatabase(this)!!.playListRecipeDao()
                ?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    AppDatabase.getDatabase(this)!!.recipeDao()
                        ?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitPlayListCategoryModels.addAll(listOf(playlist))
                } else {
                    normalPlayListCategoryModels.addAll(listOf(playlist))
                }
            }
        }


        multipleMixlist.addAll(starterKitPlayListCategoryModels)
        multipleMixlist.addAll(normalPlayListCategoryModels)

        binding.titleTv.text = "Mixlists"
        if (multipleMixlist.size != 0) {
            val readyAdapter = AllMixListAdapter(multipleMixlist, this).also {
                it.checkScreen = "MultiMixList"
            }
            readyAdapter.onItemClickListener = object : AllMixListAdapter.OnItemClickListener {
                override fun onItemClick(item: PlayListsTable) {
                    MULTIPLE_MIX_LIST_ID = 0
                    MULTIPLE_MIX_LIST_ID = item.playListId
                    lifecycleScope.launch {
                        delay(100) // milliseconds
                        finish()
                    }
                }
            }
            binding.mixListRv.adapter = readyAdapter
        }
        if (matchedBarsModel.size != 0) {
            val barsBrandsReadyAdapter = BarsBrandsAdapter(matchedBarsModel, this).also {
                it.checkScreen = "MultiMixList"
            }
            barsBrandsReadyAdapter.onItemClickListener =
                object : BarsBrandsAdapter.OnItemClickListener {
                    override fun onItemClick(
                        playListId: String,
                        recipeList: ArrayList<RecipeIDNameModel>
                    ) {
                        BARLIST = recipeList
                        BARNAME = playListId
                        lifecycleScope.launch {
                            delay(100) // milliseconds
                            finish()
                        }
                    }
                }
            binding.barsBrandsRv.adapter = barsBrandsReadyAdapter
        }
    }
}