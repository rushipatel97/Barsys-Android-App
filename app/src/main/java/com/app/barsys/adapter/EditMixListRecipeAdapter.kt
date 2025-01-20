package com.app.barsys.adapter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.CreateEditMixListActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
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
        Glide.with(mContext).load(recipeModel.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixlistDetailsIv)
        holder.titleTv.text = recipeModel.name
        holder.subTitleTv.text = recipeModel.recipesIngredients
        Config.setLikeDislike(recipeModel.likedByYou, holder.heartTv)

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
            if (recipeModel.isCustom == 1) {
                if (recipeModel.likedByYou == 1) {
                    recipeModel.likedByYou = 0
                    likeUnlikeModel = LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                } else {
                    recipeModel.likedByYou = 1
                    likeUnlikeModel = LikeUnlikeModel(0, recipeModel.id, recipeModel.likedByYou)
                }
            } else {
                if (recipeModel.likedByYou == 1) {
                    recipeModel.likedByYou = 0
                    likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
                } else {
                    recipeModel.likedByYou = 1
                    likeUnlikeModel = LikeUnlikeModel(recipeModel.id, 0, recipeModel.likedByYou)
                }
            }


            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            Config.setLikeDislike(recipeModel.likedByYou, holder.heartTv)
            val intent = Intent()
            intent.putExtra("isLike", recipeModel.likedByYou)
            intent.putExtra("id", recipeModel.id)
            (mContext as CreateEditMixListActivity).setResult(Activity.RESULT_OK, intent)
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