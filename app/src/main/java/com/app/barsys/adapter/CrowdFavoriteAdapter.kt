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
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class CrowdFavoriteAdapter(
    private val crowdFavoriteList: List<RecipeModel>,
    private val mContext: Context,
    private val isFromHomeActivity: Boolean,
    private val craftCallBack: CraftCallBack
) :
    RecyclerView.Adapter<CrowdFavoriteAdapter.CrowdFavoriteViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    inner class CrowdFavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val crowdFavIv: RoundedImageView = itemView.findViewById(R.id.crowdFavIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val crowdFavTitleTv: TextView = itemView.findViewById(R.id.crowdFavTitleTv)
        val ingredientsTv: TextView = itemView.findViewById(R.id.ingredientsTv)
        val tryNowTv: TextView = itemView.findViewById(R.id.tryNowTv)
        val tvCraft: TextView = itemView.findViewById(R.id.tvCraft)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CrowdFavoriteViewHolder {

        if (mContext is CrowdFavoritesListActivity) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_crowd_favorite_layout, parent, false)
            return CrowdFavoriteViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_crowd_favorite_explore_layout, parent, false)
            return CrowdFavoriteViewHolder(view)
        }


    }

    override fun onBindViewHolder(holder: CrowdFavoriteViewHolder, position: Int) {
        val crowdFavorite = crowdFavoriteList[position]

        Glide.with(mContext).load(crowdFavorite.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.crowdFavIv)
        holder.crowdFavTitleTv.text = crowdFavorite.name
        holder.ingredientsTv.text = crowdFavorite.recipesIngredients.toString()


        if (crowdFavorite.likedByYou == 0) {
            holder.likeIv.setImageResource(R.drawable.heart_recipes)
        } else {
            holder.likeIv.setImageResource(R.drawable.heart_recipes_like)
        }

        holder.likeIv.setOnClickListener {
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            val likeUnlikeModel: LikeUnlikeModel
            if (crowdFavorite.likedByYou == 1) {
                crowdFavorite.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
            } else {
                crowdFavorite.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )

            Config.setLikeDislike(crowdFavorite.likedByYou, holder.likeIv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", crowdFavorite.id)
            if (isFromHomeActivity) {
                (mContext as HomeActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            } else {
                (mContext as CrowdFavoritesListActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }

        }

        holder.tvCraft.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService?.btConnect!! &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                var isLiqueurQuantityLow = false
                var isMixerQuantityLow = false
                val stationList = AppDatabase.getDatabase(mContext)?.stationDao()?.all
                if (!stationList.isNullOrEmpty() && (crowdFavorite.curatedIngredientsBaseModels.isNotEmpty() || crowdFavorite.curatedMixersBaseModels.isNotEmpty())) {
                    for (item in stationList) {
                        for (lq in crowdFavorite.curatedIngredientsBaseModels) {
                            val parentIngredientId =
                                AppDatabase.getDatabase(mContext)?.ingredientsDao()
                                    ?.getParentIngredientIdByName(lq.name)
                            if (item.quentity < lq.baseQuantValue && item.ingredient == parentIngredientId) {
                                isLiqueurQuantityLow = true
                                break
                            }
                        }
                        for (lq in crowdFavorite.curatedMixersBaseModels) {
                            val parentIngredientId = AppDatabase.getDatabase(mContext)?.mixersDao()
                                ?.getParentIngredientIdByName(lq.name)
                            if (item.quentity < lq.mixerQuantValue && item.ingredient == parentIngredientId) {
                                isMixerQuantityLow = true
                                break
                            }
                        }
                    }
                    if (isMixerQuantityLow || isLiqueurQuantityLow) {
                        (mContext as BaseActivity).showToast(mContext.resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                        return@setOnClickListener
                    }
                }
            }
            craftCallBack.onCraftClick(crowdFavorite.id)
        }
    }

    override fun getItemCount(): Int {
        return crowdFavoriteList.size
    }
}