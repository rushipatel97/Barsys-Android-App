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
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class EditMixListRecipeAdapter(
    private val recipeList: ArrayList<RecipeModel>,
    private val mContext: Context,
    private val updateRecipe: UpdateRecipe
) :
    RecyclerView.Adapter<EditMixListRecipeAdapter.MixListDetailsViewHolder>() {

    interface UpdateRecipe {
        fun deleteRecipe(recipeId: Int)
    }

    inner class MixListDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixlistDetailsIv: RoundedImageView = itemView.findViewById(R.id.mixlistDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heartTv: ImageView = itemView.findViewById(R.id.heartTv)
        val deleteIv: ImageView = itemView.findViewById(R.id.deleteIv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixListDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_edit_mixlist_recipe_layout, parent, false)
        return MixListDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MixListDetailsViewHolder, position: Int) {
        val recipeModel = recipeList[position]
        Glide.with(mContext).load(recipeModel.image).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.mixlistDetailsIv)
        holder.titleTv.text = recipeModel.name
        holder.subTitleTv.text = recipeModel.recipesIngredients
        Config.setLikeDislike(recipeModel.likedByYou, holder.heartTv)

        holder.heartTv.setOnClickListener {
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
            Config.setLikeDislike(recipeModel.likedByYou, holder.heartTv)
        }
        holder.deleteIv.setOnClickListener {
            updateRecipe.deleteRecipe(recipeModel.id)
            recipeList.remove(recipeModel)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }
}