package com.app.barsys.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.CocktailMixologistAdapter
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config

class CocktailsMixoLogistFragment(private var mixologist: MixologistModel?) : Fragment() {
    private lateinit var cocktailMixologistRv: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_cocktails_mixo_logist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cocktailMixologistRv = view.findViewById(R.id.cocktailMixologistRv)
    }

    fun setAdapter(recipeModels: ArrayList<UserRecipeModel>) {

        val readyAdapter = CocktailMixologistAdapter(recipeModels, requireContext())
        val layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        cocktailMixologistRv.layoutManager = layoutManager
        cocktailMixologistRv.adapter = readyAdapter
        cocktailMixologistRv.onFlingListener = null

        AnalyticsEvent().setCustomRecipeCountFromVerticalRecyclerView(
            cocktailMixologistRv,
            requireContext(),
            recipeModels as List<UserRecipeModel>,
            cocktailMixologistRv.layoutManager as LinearLayoutManager
        )
    }
}