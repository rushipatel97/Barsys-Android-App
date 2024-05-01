package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class RecipeListAdapter(
    private val recipeList: List<RecipeModel>,
    private val mContext: Context,
    private val selectedRecipe: SelectedRecipe
) :
    RecyclerView.Adapter<RecipeListAdapter.RecipeListViewHolder>() {
    interface SelectedRecipe {
        fun getRecipe(position: Int, recipeModel: RecipeModel)
    }

    inner class RecipeListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recipeIv: RoundedImageView =
            itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heart_tv: ImageView = itemView.findViewById(R.id.heartTv)
        val arrowIv: ImageView = itemView.findViewById(R.id.arrowIv)
        val mainRecipeLayout: RelativeLayout = itemView.findViewById(R.id.mainRecipeLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeListViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_details_layout, parent, false)
        return RecipeListViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeListViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val recipeModel = recipeList[position]
        Glide.with(mContext).load(recipeModel.image).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.recipeIv)
        holder.titleTv.text = recipeModel.name
        holder.subTitleTv.text = recipeModel.recipesIngredients

        Config.setLikeDislike(recipeModel.likedByYou, holder.heart_tv)

        holder.mainRecipeLayout.setOnClickListener {
            selectedRecipe.getRecipe(position,recipeModel)
        }

        holder.heart_tv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (recipeModel.likedByYou == 1) {
                recipeModel.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
            } else {
                recipeModel.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            Config.setLikeDislike(recipeModel.likedByYou, holder.heart_tv)
        }
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }
}