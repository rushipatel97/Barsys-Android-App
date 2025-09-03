package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.text.Html
import android.util.Log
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
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config.Companion.setLikeDislike
import com.app.barsys.utils.Constants.MoreOptionRequestCode
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class ReadyToPourAdapter(
    private val readyToPourList: List<RecipeModel?>,
    private val mContext: Context,
    private val craftClick: CraftCallBack
) :
    RecyclerView.Adapter<ReadyToPourAdapter.ReadyToPourViewHolder>() {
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
        holder.arrowTv.text = "Craft"
        holder.infoTv.text = Html.fromHtml(readyToPour.description)

        val count =
            (readyToPour.curatedIngredientsGarnishModels.size + readyToPour.curatedIngredientsBaseModels.size + readyToPour.curatedMixersBaseModels.size)

        // val count = holder.infoTv.text.split(",").size
        //holder.countTv.text = "(" + count + ")"
        Log.e("TAG", "onBindViewHolder like: " + readyToPour.likedByYou)
        setLikeDislike(readyToPour.likedByYou, holder.likeIv)

        holder.likeIv.setOnClickListener {
            Log.e("TAG", "onBindViewHolder like: " + readyToPour.likedByYou)
            val likeUnlikeModel: LikeUnlikeModel
            if (readyToPour.likedByYou == 1) {
                readyToPour.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(readyToPour.id, 0, readyToPour.likedByYou)
            } else {
                readyToPour.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(readyToPour.id, 0, readyToPour.likedByYou)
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