package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.unit.Constraints
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.utils.Constants

class RecipeIngredientAdapter(
    private val recipeIngredientList: List<CuratedIngredientsBaseModel>,
    private val mContext: Context,
    private val qtyMeasurementText: String
) :
    RecyclerView.Adapter<RecipeIngredientAdapter.RecipeIngredientViewHolder>() {

    inner class RecipeIngredientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ingredientItemTv: TextView = itemView.findViewById(R.id.ingredientItemTv)
        val ingredientValueTv: TextView = itemView.findViewById(R.id.ingredientValueTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeIngredientViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe_ingredient, parent, false)
        return RecipeIngredientViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeIngredientViewHolder, position: Int) {
        val blogPost = recipeIngredientList[position]
        holder.ingredientItemTv.text = blogPost.name
        var qty = ""
        if (qtyMeasurementText.equals("oz")) {
            qty = Constants.getOZToML(blogPost.baseQuantValue.toString())
        } else {
            qty = Constants.getMLFromRoundUp(blogPost.baseQuantValue).toString()
        }
        holder.ingredientValueTv.text = qty + " $qtyMeasurementText"
    }

    override fun getItemCount(): Int {
        return recipeIngredientList.size
    }
}