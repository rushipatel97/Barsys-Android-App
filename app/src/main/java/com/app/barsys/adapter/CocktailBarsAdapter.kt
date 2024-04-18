package com.app.barsys.adapter

import android.content.Context
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView

class CocktailBarsAdapter(
    private val cocktailBarsList: List<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<CocktailBarsAdapter.ReadyToPourViewHolder>() {
    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val barsIv: RoundedImageView = itemView.findViewById(R.id.readyToPourIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val barsTitleTv: TextView = itemView.findViewById(R.id.readyToPourTitleTv)
        val infoTv: TextView = itemView.findViewById(R.id.infoTv)
        val countTv: TextView = itemView.findViewById(R.id.countTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ready_to_pour_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        val cocktailBars = cocktailBarsList[position]

        // Glide.with(mContext).load(cocktailsMixologist.image).into(holder.barsIv)
        holder.barsIv.setImageResource(cocktailBars.imageUrl)
        holder.barsTitleTv.text = cocktailBars.title
        holder.infoTv.text = Html.fromHtml(cocktailBars.subTitle)
        holder.countTv.text = "(" + cocktailBars.readTime + ")"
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
        return cocktailBarsList.size
    }
}