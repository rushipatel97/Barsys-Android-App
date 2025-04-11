package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.activities.PartyModeAddRecipes
import com.app.barsys.activities.PartyModeCreateYourMixlist
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.adapter.PartyModeCreateYourMixlistAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PartyModeCreateYourMixlistCocktailsFragment : Fragment() {
    private lateinit var mixListRecipeRv: RecyclerView
    private lateinit var partyModeCreateYourMixlistAdapter: PartyModeCreateYourMixlistAdapter
    private lateinit var ll_add_recipe: LinearLayout
    private lateinit var tvCreateMixlistInfo: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        return super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.fragment_party_mode_cocktails, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        clickListeners()
    }

    private fun init(view: View) {
        mixListRecipeRv = view.findViewById(R.id.mixListRecipeRv)
        tvCreateMixlistInfo = view.findViewById(R.id.tvCreateMixlistInfo)
        ll_add_recipe = view.findViewById(R.id.ll_add_recipe)
    }

    private fun clickListeners() {
        ll_add_recipe.setOnClickListener {
            val intent = Intent(requireContext(), PartyModeAddRecipes::class.java)
            (requireActivity() as PartyModeCreateYourMixlist).startActivityForResult(
                intent,
                Constants.requestCodeForActivityResult
            )
        }
    }

    fun setRecipes(recipeModel: List<RecipeModel>) {
        if (recipeModel.isNotEmpty()) {
            tvCreateMixlistInfo.visibility = View.GONE
            partyModeCreateYourMixlistAdapter =
                PartyModeCreateYourMixlistAdapter(
                    requireContext(),
                    recipeModel,
                    requireActivity() as PartyModeCreateYourMixlist
                )
            mixListRecipeRv.adapter = partyModeCreateYourMixlistAdapter
            partyModeCreateYourMixlistAdapter.notifyItemRangeChanged(0, recipeModel.size - 1)
        } else {
            tvCreateMixlistInfo.visibility = View.VISIBLE
        }
    }
}