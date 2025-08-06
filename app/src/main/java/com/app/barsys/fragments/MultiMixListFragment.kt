package com.app.barsys.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.app.barsys.activities.HomeActivity
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.BarsBrandsAdapter
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.databinding.FragmentMultiMixlistBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BARLIST
import com.app.barsys.utils.Constants.BARNAME
import com.app.barsys.utils.Constants.MULTIPLE_MIX_LIST_ID


class MultiMixListFragment : Fragment(),MixListDetailsAdapter.CraftCallBack {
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
        val isBarsys360Connected = mBindedService?.btConnect == true &&
                whichDeviceSelect == Constants.IS_BARSYS_360
        if (MULTIPLE_MIX_LIST_ID!=0) {
            val mixListRecipes =
                AppDatabase.getDatabase(requireActivity())!!.playListRecipeDao()?.getAll(MULTIPLE_MIX_LIST_ID)
                    ?: emptyList()
            val matchedRecipes = mixListRecipes.mapNotNull { link ->
                AppDatabase.getDatabase(requireActivity())!!.recipeDao()?.getFromId(link.fkRecipeDisp)
            }

            binding.titleTv.text = AppDatabase.getDatabase(requireActivity())?.playlistDao()?.getName(MULTIPLE_MIX_LIST_ID)
            println("Matched MixList: ${matchedRecipes.map { it.name }}")
            val readyAdapter = MixListDetailsAdapter(
                matchedRecipes,
                requireActivity(),
                this
            )
            binding.mixListRv.adapter = readyAdapter
            MULTIPLE_MIX_LIST_ID = 0
        }else if (BARLIST.size != 0){
            binding.titleTv.text = BARNAME
            val tempRecipeList = ArrayList<RecipeModel>()
            for (recipe in BARLIST!!) {
                val recipeTemp =
                    AppDatabase.getDatabase(requireActivity())?.recipeDao()?.getFromId(recipe.id!!)
                if (recipeTemp != null) {
                    tempRecipeList.add(recipeTemp)
                }
            }
            val readyAdapter = MixListDetailsAdapter(
                tempRecipeList,
                requireActivity(),
                this
            )
            binding.mixListRv.adapter = readyAdapter
            BARLIST = ArrayList<RecipeIDNameModel>()
        }else{
            loadMatchedMixLists(isBarsys360Connected)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadMatchedMixLists(isBarsys360: Boolean) {
        val db = AppDatabase.getDatabase(requireActivity()) ?: return
        val mixListDetailsList = mutableListOf<RecipeModel>()
        val multipleMixlist = mutableListOf<PlayListsTable>()
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()
        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        // Step 1: Fetch inventory
        val baseIds = mutableListOf<Int>()
        val mixerIds = mutableListOf<Int>()

        if (isBarsys360) {
            val stationModelList = db.stationDao().all
            for (item in stationModelList) {
                if (item.type == "1") {
                    mixerIds.add(UserInventoryMixerModel(item.ingredient).fkIngredientMixer)
                } else {
                    baseIds.add(UserInventoryBaseModel(item.ingredient).fkIngredientBase)
                }
            }
        } else {
            baseIds += db.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }
            mixerIds += db.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }
        }

        // Step 2: Add child ingredients
        baseIds += Constants.getChildChain(requireContext(), baseIds).map { it.id }
        mixerIds += Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds += db.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptySet()

        // Step 4: Filter valid recipes
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = db.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = db.curatedIngredientsMixerDao()?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true &&
                    mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels = db.recipeDao()?.getAllById(validRecipeIds) ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        // Step 5: Match playlists (MixLists)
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
                    starterKitPlayListCategoryModels += playlist
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels += playlist
                }
            }
        }

        starterKitMixlists.values.forEach { mixListDetailsList += it }
        normalMixlists.values.forEach { mixListDetailsList += it }
        multipleMixlist += starterKitPlayListCategoryModels
        multipleMixlist += normalPlayListCategoryModels

        val totalMixlistCount = starterKitMixlists.size + normalMixlists.size

        val mixListName: String

        if (totalMixlistCount == 1) {
            val entry =
                starterKitMixlists.entries.firstOrNull() ?: normalMixlists.entries.firstOrNull()
            mixListName = entry?.key ?: ""

            binding.titleTv.text = mixListName.ifEmpty {
                mixListDetailsList.firstOrNull()?.name ?: "Mixlist"
            }

            if (starterKitMixlists.isNotEmpty() || normalMixlists.isNotEmpty()) {
                val readyAdapter = ReadyToPourAdapter(
                    mixListDetailsList,
                    requireActivity(),
                    requireActivity() as HomeActivity
                )
                binding.mixListRv.adapter = readyAdapter
            }
        } else {
            binding.titleTv.text = "Mixlists"

            if (multipleMixlist.isNotEmpty()) {
                val readyAdapter = AllMixListAdapter(multipleMixlist, requireContext()).also {
                    it.checkScreen = "MultiMixList"
                }
                binding.mixListRv.adapter = readyAdapter
            }
        }

        // Only in non-Barsys360 flow: match mixologists
        if (!isBarsys360) {
            val barsBrandModel = db.barsDao()?.all ?: emptyList()
            val matchedBarsModel = mutableListOf<BarsModel>()

            barsBrandModel.forEach { bar ->
                val matchedRecipes = bar.recipes.filter { recipeModelIds.contains(it.id) }
                if (matchedRecipes.isNotEmpty()) {
                    matchedBarsModel += bar
                    println("Matched Mixologist: ${bar.name} -> ${matchedRecipes.map { it.name }}")
                }
            }

            if (matchedBarsModel.isNotEmpty()) {
                val barsBrandsAdapter = BarsBrandsAdapter(matchedBarsModel, requireContext()).also {
                    it.checkScreen = "MultiMixList"
                }
                binding.barsBrandsRv.adapter = barsBrandsAdapter
            }
        }
    }
    override fun onCraftClick(recipeId: Int) {}

}