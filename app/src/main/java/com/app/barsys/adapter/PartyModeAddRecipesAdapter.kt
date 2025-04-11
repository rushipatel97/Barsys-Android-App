package com.app.barsys.adapter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.PartyModeAddRecipes
import com.app.barsys.models.MixlistTypeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide

class PartyModeAddRecipesAdapter(
    private val context: Context,
    private var recipesList: List<RecipeModel>,
    private val ingredientsMisMatch: IngredientsMisMatch
) : RecyclerView.Adapter<PartyModeAddRecipesAdapter.PartyModeAddRecipesViewHolder>() {

    interface IngredientsMisMatch {
        fun ingredientsMismatch(id: Int)
    }

    inner class PartyModeAddRecipesViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleTv = view.findViewById<TextView>(R.id.titleTv)
        val subTitleTv = view.findViewById<TextView>(R.id.subTitleTv)
        val mixlistDetailsIv = view.findViewById<ImageView>(R.id.mixlistDetailsIv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PartyModeAddRecipesViewHolder {
        val vh = LayoutInflater.from(parent.context)
            .inflate(R.layout.rv_item_party_mode_add_recipes, parent, false)
        return PartyModeAddRecipesViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return recipesList.size
    }

    override fun onBindViewHolder(holder: PartyModeAddRecipesViewHolder, position: Int) {
        val obj: RecipeModel = recipesList[position]
        setData(holder, obj)
    }

    private fun setData(holder: PartyModeAddRecipesViewHolder, obj: RecipeModel) {
        holder.titleTv.text = obj.name.ifEmpty { "" }
        holder.subTitleTv.text = obj.recipesIngredients ?: ""
        Glide.with(context).load(obj.image).placeholder(R.drawable.explore_recipe_1)
            .into(holder.mixlistDetailsIv)
        holder.itemView.setOnClickListener {
            ingredientsMisMatch.ingredientsMismatch(obj.id)
        }
    }

    fun searchFilteration(filteredList: List<RecipeModel>) {
        this.recipesList = filteredList
        notifyDataSetChanged()
    }

    fun setData(newList: List<RecipeModel>) {
        this.recipesList = newList
        notifyDataSetChanged()
    }

}