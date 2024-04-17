package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.utils.Config.Companion.setLikeDislike
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class CocktailMixologistAdapter(
    private val cocktailMixologistList: List<BlogPostModel?>,
    private val mContext: Context
) :
    RecyclerView.Adapter<CocktailMixologistAdapter.ReadyToPourViewHolder>() {
    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val readyToPourIv: RoundedImageView = itemView.findViewById(R.id.readyToPourIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val readyToPourTitleTv: TextView = itemView.findViewById(R.id.readyToPourTitleTv)
        val infoTv: TextView = itemView.findViewById(R.id.infoTv)
        val countTv: TextView = itemView.findViewById(R.id.countTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ready_to_pour_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        val cocktailsMixologist = cocktailMixologistList[position]!!

        //  Glide.with(mContext).load(cocktailsMixologist.image).into(holder.readyToPourIv)
        holder.readyToPourIv.setImageResource(cocktailsMixologist.imageUrl)
        holder.readyToPourTitleTv.text = cocktailsMixologist.title
        holder.infoTv.text = Html.fromHtml(cocktailsMixologist.subTitle)
        holder.countTv.text = "(" + cocktailsMixologist.readTime + ")"
        /* setLikeDislike(cocktailsMixologist.likedByYou, holder.likeIv)

         holder.likeIv.setOnClickListener {
             val likeUnlikeModel: LikeUnlikeModel
             if (cocktailsMixologist.likedByYou == 1) {
                 cocktailsMixologist.likedByYou = 0
                 likeUnlikeModel = LikeUnlikeModel(cocktailsMixologist.id, 0, cocktailsMixologist.likedByYou)
             } else {
                 cocktailsMixologist.likedByYou = 1
                 likeUnlikeModel = LikeUnlikeModel(cocktailsMixologist.id, 0, cocktailsMixologist.likedByYou)
             }

             (mContext as BaseActivity).likeUnlike(
                 mContext,
                 likeUnlikeModel,
                 PostUserFavoritesApiCall
             )
             setLikeDislike(cocktailsMixologist.likedByYou, holder.likeIv)
         }*/

        holder.itemView.setOnClickListener {
        }
    }

    override fun getItemCount(): Int {
        return cocktailMixologistList.size
    }
}