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


class CrowdFavoriteAdapter(
    private val crowdFavoriteList: ArrayList<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<CrowdFavoriteAdapter.CrowdFavoriteViewHolder>() {

    inner class CrowdFavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val crowdFavIv: RoundedImageView = itemView.findViewById(R.id.crowdFavIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val crowdFavTitleTv: TextView = itemView.findViewById(R.id.crowdFavTitleTv)
        val likeTv: TextView = itemView.findViewById(R.id.likeTv)
        val tryNowTv: TextView = itemView.findViewById(R.id.tryNowTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CrowdFavoriteViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_crowd_favorite_layout, parent, false)
        return CrowdFavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: CrowdFavoriteViewHolder, position: Int) {
        val crowdFavorite = crowdFavoriteList[position]
        holder.crowdFavIv.setImageResource(crowdFavorite.imageUrl)
        holder.crowdFavTitleTv.text = crowdFavorite.title
        holder.likeTv.text = crowdFavorite.readTime
    }

    override fun getItemCount(): Int {
        return crowdFavoriteList.size
    }
}