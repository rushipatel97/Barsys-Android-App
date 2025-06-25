package com.app.barsys.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.text.toUpperCase
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import java.util.Locale

class RecipeMixerIngredientAdapter(private val context: Context,
                                   private val recipeList: ArrayList<CuratedIngredientsBaseModel>,
                                   private val qtyMeasurementText: String):
    RecyclerView.Adapter<RecipeMixerIngredientAdapter.IngredientHolder>() {

    inner class IngredientHolder(holder: View):RecyclerView.ViewHolder(holder) {
        val ingredientItemTv: TextView = itemView.findViewById(R.id.ingredientItemTv)
        val ingredientValueTv: TextView = itemView.findViewById(R.id.ingredientValueTv)
        val llBrandIngredient: LinearLayout = itemView.findViewById(R.id.llBrandIngredient)
        val ivBrandIcon: ImageView = itemView.findViewById(R.id.ivIngredientBrandImg)
        val tvBrandName: TextView = itemView.findViewById(R.id.tvIngredientBrandName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeMixerIngredientAdapter.IngredientHolder {
        return IngredientHolder(
            LayoutInflater.from(context).inflate(R.layout.adapter_recipe_mix_ingredient, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }

    override fun onBindViewHolder(holder: RecipeMixerIngredientAdapter.IngredientHolder, position: Int) {
        val ingredient = recipeList[position]
        holder.ingredientItemTv.text = ingredient.name
        if (ingredient.brand.isNullOrEmpty()) {
            holder.llBrandIngredient.visibility = View.GONE
        } else if (!ingredient.brand.isNullOrEmpty()) {
            holder.llBrandIngredient.visibility = View.VISIBLE
            if (ingredient.brandIcon.isNullOrEmpty()) {
                holder.ivBrandIcon.visibility = View.GONE
            } else {
                Glide.with(context).load(ingredient.brandIcon).into(holder.ivBrandIcon)
            }
            holder.tvBrandName.text = ingredient.brand.toString()
        }
        var qty = ""
        qty = if (qtyMeasurementText == "oz") {
            Constants.mGetOZToML(ingredient.baseQuantValue.toString())
        } else {
            Constants.getMLFromRoundUp(ingredient.baseQuantValue).toInt().toString()
           // Constants.mGetMLFromRoundUp(ingredient.baseQuantValue).toDouble().toInt().toString()
        }
        holder.ingredientValueTv.text = String.format(qty + " " + qtyMeasurementText.uppercase(
            Locale.getDefault()
        ))
//        Log.d("TAG", "Recipe Name: ${ingredient.recipeName}")
    }
}