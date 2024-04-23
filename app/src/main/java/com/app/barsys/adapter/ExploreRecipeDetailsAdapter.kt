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
import com.app.barsys.models.UserRecipeModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class ExploreRecipeDetailsAdapter(
    private val exploreRecipeDetailsList: List<UserRecipeModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ExploreRecipeDetailsAdapter.ExploreRecipeDetailsViewHolder>() {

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
        holder.subTitleTv.text = allMixList.description

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            intent.putExtra("isCustom", true)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeDetailsList.size
    }
}