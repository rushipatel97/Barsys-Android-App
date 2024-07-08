package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.BlogListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MedyoRecipeActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.BlogPostModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class MedyoOptionAdapter(
    private val exploreRecipeList: List<BlogPostModel>,
    private val mContext: Context,
) : RecyclerView.Adapter<MedyoOptionAdapter.ExploreRecipeViewHolder>() {

    inner class ExploreRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val recipeImg: RoundedImageView = itemView.findViewById(R.id.recipeImg)
        val exploreRecipeLayout: RelativeLayout = itemView.findViewById(R.id.exploreRecipeLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreRecipeViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_layout, parent, false)
        return ExploreRecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeViewHolder, position: Int) {
        val crowdFavorite = exploreRecipeList[position]
        holder.titleTv.text = crowdFavorite.title
        holder.subTitleTv.text = crowdFavorite.subTitle

        Glide.with(mContext).load(crowdFavorite.imageUrl)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.recipeImg)
        holder.exploreRecipeLayout.setOnClickListener {
            if (position == 0 || position == 1 || position == 2) {
                val intent = Intent(mContext, MedyoRecipeActivity::class.java)
                intent.putExtra("title", crowdFavorite.title)
                intent.putExtra("position", position)
                (mContext as HomeActivity).startActivityForResult(
                    intent, Constants.MoreOptionRequestCode
                )
            } else {
                val intent = Intent(mContext, BlogListActivity::class.java)
                intent.putExtra("isFromMedyoData",true)
                intent.putExtra("title", crowdFavorite.title)
                intent.putExtra("position", position)

                (mContext as HomeActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }

        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}