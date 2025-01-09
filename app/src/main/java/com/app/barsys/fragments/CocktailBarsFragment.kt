package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.BarsActivity
import com.app.barsys.adapter.CocktailBarsAdapter
import com.app.barsys.adapter.CocktailMixologistAdapter
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.AnalyticsEvent

class CocktailBarsFragment : Fragment() {
    private lateinit var cocktailBarsRv: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_cocktail_bars, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cocktailBarsRv = view.findViewById(R.id.cocktailBarsRv)
    }

    fun setAdapter(recipeModels: ArrayList<RecipeModel>) {

        val readyAdapter = CocktailBarsAdapter(recipeModels, requireContext(), requireContext() as BarsActivity)
        val layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        cocktailBarsRv.layoutManager = layoutManager
        cocktailBarsRv.adapter = readyAdapter
        cocktailBarsRv.onFlingListener = null

        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            cocktailBarsRv,
            requireContext(),
            recipeModels,
            cocktailBarsRv.layoutManager as LinearLayoutManager
        )
    }
}