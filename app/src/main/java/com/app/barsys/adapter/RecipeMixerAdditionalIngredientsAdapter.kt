package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.utils.Commons

class RecipeMixerAdditionalIngredientsAdapter(
    private val exploreRecipeDetailsList: List<CuratedIngredientsGarnishModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<RecipeMixerAdditionalIngredientsAdapter.ExploreRecipeDetailsViewHolder>() {

    inner class ExploreRecipeDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val item1Tv: TextView = itemView.findViewById(R.id.item1Tv)
        val qtyItem1: TextView = itemView.findViewById(R.id.qtyItem1)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ExploreRecipeDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_recipe_mix_garnish, parent, false)
        return ExploreRecipeDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeDetailsViewHolder, position: Int) {
        val additionalIngredient = exploreRecipeDetailsList[position]
        holder.item1Tv.text = additionalIngredient.name
        /*if (additionalIngredient.garnishQuantMetricName == null) {
            holder.qtyItem1.text =
                String.format(
                    "%.02f ${if (Commons.pickerValue.size > additionalIngredient.garnishQuantMetric) Commons.pickerValue[additionalIngredient.garnishQuantMetric] else "Piece(s)"}",
                    additionalIngredient.garnishQuantValue
                )
        } else {
            holder.qtyItem1.text =
                String.format(
                    "%.02f ${Commons.pickerValue[additionalIngredient.garnishQuantMetric]}",
                    additionalIngredient.garnishQuantValue
                )
        }*/
    }

    override fun getItemCount(): Int {
        return exploreRecipeDetailsList.size
    }
}