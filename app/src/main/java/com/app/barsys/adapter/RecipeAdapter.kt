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
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class RecipeAdapter(
    private val exploreRecipeDetailsList: List<RecipeModel>,
    private val mContext: Context,
    private val craftClick: CraftCallBack
) :
    RecyclerView.Adapter<RecipeAdapter.ExploreRecipeDetailsViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    inner class ExploreRecipeDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exploreRecipeDetailsIv: RoundedImageView =
            itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heartTv: ImageView = itemView.findViewById(R.id.heartTv)
        val arrowTv: TextView = itemView.findViewById(R.id.arrowTv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ExploreRecipeDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_details_layout, parent, false)
        return ExploreRecipeDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeDetailsViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val allMixList = exploreRecipeDetailsList[position]
        Glide.with(mContext).load(allMixList.image).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.exploreRecipeDetailsIv)
        holder.titleTv.text = allMixList.name
        holder.subTitleTv.text = allMixList.recipesIngredients

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            (mContext as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
        if (allMixList.likedByYou == 0) {
            holder.heartTv.setImageResource(R.drawable.heart_create)
        } else {
            holder.heartTv.setImageResource(R.drawable.heart_create_red)
        }
        holder.heartTv.setOnClickListener {
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            val likeUnlikeModel: LikeUnlikeModel
            if (allMixList.likedByYou == 1) {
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
            if (allMixList.likedByYou == 0) {
                holder.heartTv.setImageResource(R.drawable.heart_create)
            } else {
                holder.heartTv.setImageResource(R.drawable.heart_create_red)
            }
        }

        holder.arrowTv.setOnClickListener {
            craftClick.onCraftClick(allMixList.id)
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeDetailsList.size
    }
}