package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class EditMixListRecipeAdapter(
    private val recipeList: List<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<EditMixListRecipeAdapter.MixListDetailsViewHolder>() {

    inner class MixListDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixlistDetailsIv: RoundedImageView = itemView.findViewById(R.id.mixlistDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heart_tv: ImageView = itemView.findViewById(R.id.heart_tv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixListDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_edit_mixlist_recipe_layout, parent, false)
        return MixListDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MixListDetailsViewHolder, position: Int) {
        val allMixList = recipeList[position]
        //Glide.with(mContext).load(allMixList.image).into(holder.mixlistDetailsIv)
        holder.mixlistDetailsIv.setImageResource(allMixList.imageUrl)
        holder.titleTv.text = allMixList.title
        holder.subTitleTv.text = allMixList.subTitle
        //  Config.setLikeDislike(allMixList.isLike, holder.heart_tv)

        holder.heart_tv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            /* if (allMixList.likedByYou == 1) {
                 allMixList.likedByYou = 0
                 likeUnlikeModel = LikeUnlikeModel(allMixList.id, 0, allMixList.likedByYou)
             } else {
                 allMixList.likedByYou = 1
                 likeUnlikeModel = LikeUnlikeModel(allMixList.id, 0, allMixList.likedByYou)
             }

             (mContext as BaseActivity).likeUnlike(
                 mContext,
                 likeUnlikeModel,
                 Constants.PostUserFavoritesApiCall
             )
             Config.setLikeDislike(allMixList.likedByYou, holder.heart_tv)*/
        }
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }
}