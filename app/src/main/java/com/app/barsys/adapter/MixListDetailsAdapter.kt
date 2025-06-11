package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MedyoRecipeActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.ShowMixlistActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.baseclass.BaseActivity.Companion.activity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class MixListDetailsAdapter(
    private val mixListDetailsList: List<RecipeModel>,
    private val mContext: Context,
    private val craftCall: CraftCallBack
) :
    RecyclerView.Adapter<MixListDetailsAdapter.MixListDetailsViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }


    inner class MixListDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixlistDetailsIv: RoundedImageView = itemView.findViewById(R.id.mixlistDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heartIv: ImageView = itemView.findViewById(R.id.heartIv)
        val tvCraft: TextView = itemView.findViewById(R.id.tvCraft)
        val rlCocktailItemLayout: RelativeLayout = itemView.findViewById(R.id.rlCocktailItemLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixListDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_details_layout, parent, false)
        return MixListDetailsViewHolder(view)
//        if (mContext is ExploreRecipeActivity) {
//            val view = LayoutInflater.from(parent.context)
//                .inflate(R.layout.item_mixlist_details_small_view_layout, parent, false)
//            return MixListDetailsViewHolder(view)
//        } else {
//            val view = LayoutInflater.from(parent.context)
//                .inflate(R.layout.item_mixlist_details_layout, parent, false)
//            return MixListDetailsViewHolder(view)
//        }
    }

    override fun onBindViewHolder(holder: MixListDetailsViewHolder, position: Int) {
        val allMixList = mixListDetailsList[position]
        Glide.with(mContext).load(allMixList.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixlistDetailsIv)
        holder.titleTv.text = allMixList.name
        holder.subTitleTv.text = allMixList.recipesIngredients
        Config.setLikeDislike(allMixList.likedByYou, holder.heartIv)

        holder.heartIv.setOnClickListener {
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
                likeUnlikeModel = if (allMixList.isCustom == 1) {
                    LikeUnlikeModel(0, allMixList.id, allMixList.likedByYou)
                } else {
                    LikeUnlikeModel(allMixList.id, 0, allMixList.likedByYou)
                }
            } else {
                allMixList.likedByYou = 1
                likeUnlikeModel = if (allMixList.isCustom == 1) {
                    LikeUnlikeModel(0, allMixList.id, allMixList.likedByYou)
                } else {
                    LikeUnlikeModel(allMixList.id, 0, allMixList.likedByYou)
                }
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )

            Config.setLikeDislike(allMixList.likedByYou, holder.heartIv)
        }

        holder.rlCocktailItemLayout.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            intent.putExtra("isCustom", allMixList.isCustom == 1)
            if (mContext is MedyoRecipeActivity) {
                mContext.startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            } else {
                if (mContext is MixDetailsActivity) {
                    (mContext as MixDetailsActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }else{
                    (mContext as ShowMixlistActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }

            }
        }

        holder.tvCraft.setOnClickListener {
            craftCall.onCraftClick(allMixList.id)
        }
    }

    override fun getItemCount(): Int {
        return mixListDetailsList.size
    }
}