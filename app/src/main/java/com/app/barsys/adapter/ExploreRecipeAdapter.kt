package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView


class ExploreRecipeAdapter(
    private val exploreRecipeList: ArrayList<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ExploreRecipeAdapter.ExploreRecipeViewHolder>() {

    inner class ExploreRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exploreRecipeIv: RoundedImageView = itemView.findViewById(R.id.exploreRecipeIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreRecipeViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_layout, parent, false)
        return ExploreRecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeViewHolder, position: Int) {
        val crowdFavorite = exploreRecipeList[position]
        holder.exploreRecipeIv.setImageResource(crowdFavorite.imageUrl)
        holder.titleTv.text = crowdFavorite.title
        holder.subTitleTv.text = crowdFavorite.readTime
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}