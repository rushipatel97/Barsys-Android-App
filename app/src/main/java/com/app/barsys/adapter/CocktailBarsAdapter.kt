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
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class CocktailBarsAdapter(
    private val cocktailBarsList: List<RecipeModel>,
    private val mContext: Context,
    private val craftCallBack: CraftCallBack
) :
    RecyclerView.Adapter<CocktailBarsAdapter.ReadyToPourViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exploreRecipeDetailsIv: RoundedImageView =
            itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val heartTv: ImageView = itemView.findViewById(R.id.heartTv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val arrowTv: TextView = itemView.findViewById(R.id.arrowTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_explore_recipe_details_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        val cocktailBars = cocktailBarsList[position]

        Glide.with(mContext).load(cocktailBars.image).into(holder.exploreRecipeDetailsIv)
        holder.titleTv.text = cocktailBars.name
        holder.subTitleTv.text = cocktailBars.recipesIngredients.toString()
        holder.arrowTv.text = "Craft"
        Config.setLikeDislike(cocktailBars.likedByYou, holder.heartTv)

        holder.heartTv.setOnClickListener {
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            if (cocktailBars.likedByYou == 1) {
                cocktailBars.likedByYou = 0
            } else {
                cocktailBars.likedByYou = 1
            }
            val likeUnlikeModel =
                LikeUnlikeModel(cocktailBars.id, 0, cocktailBars.likedByYou)

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            Config.setLikeDislike(cocktailBars.likedByYou, holder.heartTv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", cocktailBars.id)
            intent.putExtra("isCustom", false)
            (mContext as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        holder.arrowTv.setOnClickListener {
            craftCallBack.onCraftClick(cocktailBars.id)
        }
    }

    override fun getItemCount(): Int {
        return cocktailBarsList.size
    }
}