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
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView

class ExploreMoreAdapter(
    private val exploreMoreList: ArrayList<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<ExploreMoreAdapter.ExploreMoreViewHolder>() {
    inner class ExploreMoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exp_more_iv: ImageView = itemView.findViewById(R.id.exp_more_iv)
        val likeIv: ImageView = itemView.findViewById(R.id.like_iv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val count_tv: TextView = itemView.findViewById(R.id.count_tv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreMoreViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_more_layout, parent, false)
        return ExploreMoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreMoreViewHolder, position: Int) {
        val crowdFavorite = exploreMoreList[position]
        holder.exp_more_iv.setImageResource(crowdFavorite.imageUrl)
        holder.titleTv.text = crowdFavorite.title
        holder.subTitleTv.text = crowdFavorite.subTitle
        holder.count_tv.text = "(" + crowdFavorite.readTime + ")"
        holder.exp_more_iv.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return exploreMoreList.size
    }
}