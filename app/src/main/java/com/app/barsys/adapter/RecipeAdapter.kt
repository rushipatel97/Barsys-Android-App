package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.models.RecipeModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class RecipeAdapter(
    private val exploreRecipeDetailsList: List<RecipeModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<RecipeAdapter.ExploreRecipeDetailsViewHolder>() {

    inner class ExploreRecipeDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exploreRecipeDetailsIv: RoundedImageView =
            itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heart_tv: ImageView = itemView.findViewById(R.id.heart_tv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreRecipeDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_details_layout, parent, false)
        return ExploreRecipeDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeDetailsViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val allMixList = exploreRecipeDetailsList[position]
        Glide.with(mContext).load(allMixList.image).into(holder.exploreRecipeDetailsIv)
        holder.titleTv.text = allMixList.name
        holder.subTitleTv.text = allMixList.recipesIngredients

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeDetailsList.size
    }
}