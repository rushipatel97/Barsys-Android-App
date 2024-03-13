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
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.BlogPostModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class ExploreRecipeAdapter(
    private val exploreRecipeList: List<PlayListsTable>,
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
        Glide.with(mContext).load(crowdFavorite.playListImage).into(holder.exploreRecipeIv)
        holder.titleTv.text = crowdFavorite.name
        holder.subTitleTv.text = crowdFavorite.description
        holder.exploreRecipeIv.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}