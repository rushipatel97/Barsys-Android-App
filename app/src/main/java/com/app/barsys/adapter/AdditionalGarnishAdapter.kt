package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.utils.Constants

class AdditionalGarnishAdapter(
    private val exploreRecipeDetailsList: List<CuratedIngredientsGarnishModel>,
    private val mContext: Context,
    private val qtyMeasurementText: String,
) :
    RecyclerView.Adapter<AdditionalGarnishAdapter.ExploreRecipeDetailsViewHolder>() {

    inner class ExploreRecipeDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val item1Tv: TextView = itemView.findViewById(R.id.item1Tv)
        val qtyItem1: TextView = itemView.findViewById(R.id.qtyItem1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreRecipeDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_additional_ingredients_details, parent, false)
        return ExploreRecipeDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeDetailsViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val allMixList = exploreRecipeDetailsList[position]
        val name: String = AppDatabase.getDatabase(mContext)!!.garnishDao()!!.getNameById(allMixList.fkIngredientGarnish)
        holder.item1Tv.text = name
        var qty = ""
        if (qtyMeasurementText.equals("oz")) {
            qty = Constants.getOZToML(allMixList.garnishQuantValue.toString())
        } else {
            qty = allMixList.garnishQuantValue.toString()
        }
        holder.qtyItem1.text = qty + " $qtyMeasurementText" /*+ allMixList.garnishQuantMetricName.toString()*/
    }

    override fun getItemCount(): Int {
        return exploreRecipeDetailsList.size
    }
}