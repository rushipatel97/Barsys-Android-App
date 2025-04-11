package com.app.barsys.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.RecipeModel
import com.bumptech.glide.Glide

class PartyModeCreateYourMixlistAdapter(
    private val context: Context,
    private var recipeList: List<RecipeModel>,
    val partyModeRecipeDelete: PartyModeRecipeDelete
) : RecyclerView.Adapter<PartyModeCreateYourMixlistAdapter.CreateYourMixlistViewHolder>() {

    interface PartyModeRecipeDelete {
        fun onActionDelete(id: Int)
    }

    class CreateYourMixlistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleTv = view.findViewById<TextView>(R.id.titleTv)
        val subTitleTv = view.findViewById<TextView>(R.id.subTitleTv)
        val mixlistDetailsIv = view.findViewById<ImageView>(R.id.mixlistDetailsIv)
        val ivDelete = view.findViewById<ImageView>(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CreateYourMixlistViewHolder {
        val vh = LayoutInflater.from(parent.context)
            .inflate(R.layout.rv_item_party_mode_add_recipes, parent, false)
        return CreateYourMixlistViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }

    override fun onBindViewHolder(holder: CreateYourMixlistViewHolder, position: Int) {
        val obj = recipeList[position]
        setData(holder, obj)
    }

    private fun setData(holder: CreateYourMixlistViewHolder, obj: RecipeModel) {
        holder.ivDelete.visibility = View.VISIBLE
        holder.titleTv.text = obj.name.ifEmpty { "" }
        holder.subTitleTv.text = obj.recipesIngredients ?: ""
        Glide.with(context).load(obj.image).placeholder(R.drawable.explore_recipe_1)
            .into(holder.mixlistDetailsIv)
        holder.ivDelete.setOnClickListener {
            partyModeRecipeDelete.onActionDelete(obj.id)
        }
    }
}