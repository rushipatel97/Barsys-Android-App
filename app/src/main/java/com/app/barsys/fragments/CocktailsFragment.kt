package com.app.barsys.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class CocktailsFragment(
    private val playListId: Int,
    private val recipeModels: ArrayList<RecipeModel>
) : Fragment() {
    private lateinit var mixListDetailsRv: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        return super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.fragment_mix_cocktails, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        mixListDetailsRv = view.findViewById(R.id.mixListDetailsRv)
        setData()
    }

    private fun setData() {
        recipeModels.forEach { item ->
            if (item.isCustom == 0) {
                val recipeTempModel = Config.getRecipe(requireContext(), item!!)
                item.curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
                item.curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
            }

        }

        val readyAdapter = MixListDetailsAdapter(
            recipeModels,
            requireContext(),
            requireContext() as MixDetailsActivity
        )
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
        mixListDetailsRv.layoutManager = layoutManager
        mixListDetailsRv.adapter = readyAdapter

        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            mixListDetailsRv,
            requireContext(),
            recipeModels,
            mixListDetailsRv.layoutManager as LinearLayoutManager
        )

        val fkUserId = Config.getPrefInt(Constants.userId)
        val postCountModel = PostCountModel(fkUserId, playListId, "1", 1)
        (requireActivity() as BaseActivity?)?.postCount(
            requireContext(),
            postCountModel,
            Constants.PostCountApiCall
        )
    }
}