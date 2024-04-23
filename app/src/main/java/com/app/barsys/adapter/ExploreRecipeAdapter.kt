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
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.PlayListsTable


class ExploreRecipeAdapter(
    private val exploreRecipeList: List<PlayListsTable>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ExploreRecipeAdapter.ExploreRecipeViewHolder>() {

    inner class ExploreRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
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
        holder.exploreRecipeLayout.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            intent.putExtra("playListId", crowdFavorite.playListId)
            intent.putExtra("isFromMyMixList", false)
            (mContext as HomeActivity).startActivityForResult(intent,1111)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}