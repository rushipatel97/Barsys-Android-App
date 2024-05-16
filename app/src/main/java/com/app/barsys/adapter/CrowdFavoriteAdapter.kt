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
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class CrowdFavoriteAdapter(
    private val crowdFavoriteList: List<RecipeModel>,
    private val mContext: Context,
    private val isFromHomeActivity: Boolean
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

        Glide.with(mContext).load(crowdFavorite.image).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.crowdFavIv)
        holder.crowdFavTitleTv.text = crowdFavorite.name
        holder.likeTv.text = crowdFavorite.likecount.toString()
        holder.likeTv.visibility=View.GONE

        if (crowdFavorite.likedByYou == 0) {
            holder.likeIv.setImageResource(R.drawable.heart_crowd_fav)
        } else {
            holder.likeIv.setImageResource(R.drawable.heart_red_header_icon)
        }

        holder.likeIv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (crowdFavorite.likedByYou == 1) {
                crowdFavorite.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
            } else {
                crowdFavorite.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            Config.setLikeDislike(crowdFavorite.likedByYou, holder.likeIv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", crowdFavorite.id)
            if(isFromHomeActivity){
                (mContext as HomeActivity).startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }else{
                (mContext as CrowdFavoritesListActivity).startActivityForResult(intent,Constants.MoreOptionRequestCode)
            }

        }
    }

    override fun getItemCount(): Int {
        return crowdFavoriteList.size
    }
}