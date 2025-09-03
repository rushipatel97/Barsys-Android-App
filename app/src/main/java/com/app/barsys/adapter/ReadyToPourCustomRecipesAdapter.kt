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
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config.Companion.setLikeDislike
import com.app.barsys.utils.Constants.MoreOptionRequestCode
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class ReadyToPourCustomRecipesAdapter(
    private val readyToPourList: List<UserRecipeModel?>,
    private val mContext: Context,
    private val craftClick: ReadyToPourAdapter.CraftCallBack
) :
    RecyclerView.Adapter<ReadyToPourCustomRecipesAdapter.ReadyToPourViewHolder>() {
    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    var craftScreenRedirection = ""

    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val readyToPourIv: RoundedImageView = itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val likeIv: ImageView = itemView.findViewById(R.id.heartTv)
        val readyToPourTitleTv: TextView = itemView.findViewById(R.id.titleTv)
        val infoTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val arrowTv: TextView = itemView.findViewById(R.id.arrowTv)
        // val countTv: TextView = itemView.findViewById(R.id.countTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_details_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        var readyToPour = readyToPourList[position]!!

        Glide.with(mContext).load(readyToPour.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.readyToPourIv)
        holder.readyToPourTitleTv.text = readyToPour.name
        holder.infoTv.text = readyToPour.recipesIngredients
        holder.arrowTv.text = "Craft"


        setLikeDislike(readyToPour.likedByYou, holder.likeIv)

        holder.likeIv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (readyToPour.likedByYou == 1) {
                readyToPour.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(0, readyToPour.id, readyToPour.likedByYou)
            } else {
                readyToPour.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(0, readyToPour.id, readyToPour.likedByYou)
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                PostUserFavoritesApiCall
            )
            setLikeDislike(readyToPour.likedByYou, holder.likeIv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", readyToPour.id)
            intent.putExtra("isCustom", true)
            intent.putExtra("isScreen", craftScreenRedirection)
            (mContext as HomeActivity).startActivityForResult(intent, MoreOptionRequestCode)
        }
        holder.arrowTv.setOnClickListener {
            craftClick.onCraftClick(readyToPour.id)
        }
    }

    override fun getItemCount(): Int {
        return readyToPourList.size
    }
}