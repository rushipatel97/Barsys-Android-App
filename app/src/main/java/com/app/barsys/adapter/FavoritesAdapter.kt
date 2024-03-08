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
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView

class FavoritesAdapter(
    private val crowdFavoriteList: ArrayList<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<FavoritesAdapter.FavoritesViewHolder>() {
    inner class FavoritesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val crowdFavIv: RoundedImageView = itemView.findViewById(R.id.crowdFavIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val crowdFavTitleTv: TextView = itemView.findViewById(R.id.crowdFavTitleTv)
        val likeTv: TextView = itemView.findViewById(R.id.likeTv)
        val tryNowTv: TextView = itemView.findViewById(R.id.tryNowTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritesViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_layout, parent, false)
        return FavoritesViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoritesViewHolder, position: Int) {
        val crowdFavorite = crowdFavoriteList[position]
        holder.crowdFavIv.setImageResource(crowdFavorite.imageUrl)
        holder.crowdFavTitleTv.text = crowdFavorite.title
        holder.likeTv.text = crowdFavorite.readTime
        holder.tryNowTv.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return crowdFavoriteList.size
    }
}