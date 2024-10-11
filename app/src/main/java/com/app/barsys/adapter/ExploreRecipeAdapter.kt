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
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class ExploreRecipeAdapter(
    private val exploreRecipeList: List<PlayListsTable>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ExploreRecipeAdapter.ExploreRecipeViewHolder>() {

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
        holder.titleTv.text = crowdFavorite.name
        holder.subTitleTv.text = "Explore from our " + crowdFavorite.name
        Glide.with(mContext).load(crowdFavorite.playListImage).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.recipeImg)
        holder.exploreRecipeLayout.setOnClickListener {
//            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            val intent = Intent(mContext, MixDetailsActivity::class.java)
            intent.putExtra("playListId", crowdFavorite.playListId)
            intent.putExtra("isFromMyMixList", false)
            (mContext as HomeActivity).startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}