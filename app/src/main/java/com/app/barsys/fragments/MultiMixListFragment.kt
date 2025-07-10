package com.app.barsys.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.app.barsys.activities.HomeActivity
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.BarsBrandsAdapter
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.databinding.FragmentMultiMixlistBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants


class MultiMixListFragment : Fragment() {
    var totalMixlistCount: Int = 0
    private lateinit var binding: FragmentMultiMixlistBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMultiMixlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getMatchedMixListsFromInventory1()
    }

    private fun getRecipes() {
        val db = AppDatabase.getDatabase(requireActivity())!!

        val baseIds =
            db.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds =
            db.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        val baseChildIds = Constants.getChildChain(requireContext(), baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(db.curatedIngredientsMixerDao()!!.getRecipesids(uniqueMixerIds))

        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = db.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = db.curatedIngredientsMixerDao()!!.getAllids(recipeId)

            baseIngredients!!.all { it in uniqueBaseIds } &&
                    mixerIngredients.all { it in uniqueMixerIds }
        }

        val recipeModels = db.recipeDao()!!.getAllById(validRecipeIds)
        val mixListArray = db.playlistDao()!!.all
        mixListArray.forEach {
            val recipeIds = AppDatabase.getDatabase(requireActivity())?.playListRecipeDao()
                ?.getAll(it.playListId)
            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    AppDatabase.getDatabase(requireActivity())?.recipeDao()
                        ?.getFromId(rIds.fkRecipeDisp)?.let {
                            println("mixListArray-> ${it.name}")

                        }
                }
            }
        }

        val mixListDetailsList: List<RecipeModel> =
            Config.getRecipes(requireActivity(), recipeModels)

        println("Mixlist-> ${recipeModels.size}")
    }

    private fun getMatchedMixlistsFromInventory() {
        val db = AppDatabase.getDatabase(requireActivity())!!

        // Step 1: Get curated inventory (base + mixer)
        val baseIds =
            db.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds =
            db.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        // Step 2: Include children
        val baseChildIds = Constants.getChildChain(requireContext(), baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }
        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(
            db.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptyList()
        )

        // Step 4: Filter only valid recipes (all ingredients present)
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = db.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = db.curatedIngredientsMixerDao()?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true &&
                    mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels = db.recipeDao()?.getAllById(validRecipeIds) ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()

        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        // Step 5: Go through all mixlists and check if all recipes are in valid list
        val mixListArray = db.playlistDao()?.all ?: emptyList()

        mixListArray.forEach { playlist ->
            val mixListRecipes = db.playListRecipeDao()?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    db.recipeDao()?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels.addAll(listOf(playlist))
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels.addAll(listOf(playlist))
                }
            }
        }
        // Final Output
        starterKitMixlists.forEach { (name, recipes) ->
            println("StarterKit: $name -> ${recipes.map { it.name }}")
        }
        normalMixlists.forEach { (name, recipes) ->
            println("Normal Mixlist: $name -> ${recipes.map { it.name }}")
        }
        totalMixlistCount = starterKitMixlists.size + normalMixlists.size

        val mixListDetailsList = mutableListOf<RecipeModel>()
        val multipleMixlist = mutableListOf<PlayListsTable>()

        starterKitMixlists.values.forEach { mixListDetailsList.addAll(it) }
        normalMixlists.values.forEach { mixListDetailsList.addAll(it) }

        multipleMixlist.addAll(starterKitPlayListCategoryModels)
        multipleMixlist.addAll(normalPlayListCategoryModels)

        if (totalMixlistCount == 1) {
            // Single view: extract the only mixlist (starter or normal)
            val entry = starterKitMixlists.entries.firstOrNull() ?: normalMixlists.entries.first()
            val mixlistName = entry.key
            val recipes = entry.value

            binding.titleTv.text = mixlistName

            val readyAdapter = ReadyToPourAdapter(
                mixListDetailsList,
                requireActivity(),
                requireActivity() as HomeActivity
            )
            binding.mixListRv.adapter = readyAdapter

        } else {
            binding.titleTv.text = "Mixlists"
            val readyAdapter = AllMixListAdapter(multipleMixlist, requireContext()).also {
                it.checkScreen = "MultiMixList"
            }
            binding.mixListRv.adapter = readyAdapter

        }

    }

    private fun getMatchedMixListsFromInventory1() {
        var matchedBarsBrandRecipes: List<RecipeIDNameModel> = listOf()
        val matchedBarsModel = mutableListOf<BarsModel>()
        //MixList and Starter kit
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()

        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        val mixListDetailsList = mutableListOf<RecipeModel>()
        val multipleMixlist = mutableListOf<PlayListsTable>()


        // Step 1: Get curated inventory (base + mixer)
        val baseIds = AppDatabase.getDatabase(requireActivity())!!
            .userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds = AppDatabase.getDatabase(requireActivity())!!
            .userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        // Step 2: Include children
        val baseChildIds = Constants.getChildChain(requireContext(), baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()
                ?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()
                ?.getRecipesids(uniqueMixerIds) ?: emptyList()
        )

        // Step 4: Filter only valid recipes (all ingredients present)
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients =
                AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()
                    ?.getAllids(recipeId)
            val mixerIngredients =
                AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()
                    ?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels =
            AppDatabase.getDatabase(requireActivity())!!.recipeDao()?.getAllById(validRecipeIds)
                ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        val barsBrandModel: List<BarsModel> =
            AppDatabase.getDatabase(requireActivity())!!.barsDao()!!.all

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
            AppDatabase.getDatabase(requireActivity())!!.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = AppDatabase.getDatabase(requireActivity())!!.playListRecipeDao()
                ?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    AppDatabase.getDatabase(requireActivity())!!.recipeDao()
                        ?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels.addAll(listOf(playlist))
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels.addAll(listOf(playlist))
                }
            }
        }

        val totalMixlistCount =
            starterKitMixlists.size + normalMixlists.size + matchedBarsModel.size

        starterKitMixlists.values.forEach { mixListDetailsList.addAll(it) }
        normalMixlists.values.forEach { mixListDetailsList.addAll(it) }

        multipleMixlist.addAll(starterKitPlayListCategoryModels)
        multipleMixlist.addAll(normalPlayListCategoryModels)
        var mixListName: String = ""
        if (totalMixlistCount == 1) {
            if (starterKitMixlists.size != 0 || normalMixlists.size != 0) {
                val entry =
                    starterKitMixlists.entries.firstOrNull() ?: normalMixlists.entries.firstOrNull()
                mixListName = entry?.key ?: ""
                val recipes = entry?.value ?: ""
            }


            binding.titleTv.text = mixListName.ifEmpty {
                ({
                    matchedBarsModel.forEach {
                        mixListName = it.name.toString()
                    }
                }).toString()
            }

            if (starterKitMixlists.isNotEmpty() || normalMixlists.isNotEmpty()) {
                val readyAdapter = ReadyToPourAdapter(
                    mixListDetailsList,
                    requireActivity(),
                    requireActivity() as HomeActivity
                )
                binding.mixListRv.adapter = readyAdapter
            }
            if (matchedBarsModel.size != 0) {
                val barsBrandsReadyAdapter = BarsBrandsAdapter(matchedBarsModel, requireContext())
                binding.barsBrandsRv.adapter = barsBrandsReadyAdapter
            }

        } else {
            binding.titleTv.text = "Mixlists"

            if (multipleMixlist.size != 0) {
                val readyAdapter = AllMixListAdapter(multipleMixlist, requireContext()).also {
                    it.checkScreen = "MultiMixList"
                }
                binding.mixListRv.adapter = readyAdapter
            }
            if (matchedBarsModel.size != 0) {
                val barsBrandsReadyAdapter = BarsBrandsAdapter(matchedBarsModel, requireContext())
                binding.barsBrandsRv.adapter = barsBrandsReadyAdapter
            }
        }
    }

}