package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class FavoritesAdapter(
    private val crowdFavoriteList: ArrayList<RecipeModel>,
    private val mContext: Context,
    private val deleteCount: DeleteCount,
    private val onCraftCall: CraftCallback
) :
    RecyclerView.Adapter<FavoritesAdapter.FavoritesViewHolder>() {


    interface CraftCallback {
        fun onCraftCall(recipeId: Int)
    }

    inner class FavoritesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val crowdFavIv: RoundedImageView = itemView.findViewById(R.id.crowdFavIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val crowdFavTitleTv: TextView = itemView.findViewById(R.id.crowdFavTitleTv)
        val ingredientsTv: TextView = itemView.findViewById(R.id.ingredientsTv)
        val tryNowTv: TextView = itemView.findViewById(R.id.tryNowTv)
    }

    interface DeleteCount {
        fun onDeleteCount(position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritesViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_layout, parent, false)
        return FavoritesViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoritesViewHolder, position: Int) {
        val crowdFavorite = crowdFavoriteList[position]

        Glide.with(mContext).load(crowdFavorite.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.crowdFavIv)
        holder.crowdFavTitleTv.text = crowdFavorite.name
        holder.ingredientsTv.text = crowdFavorite.recipesIngredients.toString()

        Config.setLikeDislike(crowdFavorite.likedByYou, holder.likeIv)

        holder.likeIv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            if (crowdFavorite.likedByYou == 1) {
                crowdFavorite.likedByYou = 0
                if (crowdFavorite.isCustom == 1) {
                    likeUnlikeModel = LikeUnlikeModel(0, crowdFavorite.id, crowdFavorite.likedByYou)
                } else {
                    likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
                }
                val returnIntent = Intent()
                returnIntent.putExtra("isLike", false)
                returnIntent.putExtra("id", crowdFavorite.id)

                (mContext as BaseActivity).setResult(AppCompatActivity.RESULT_OK, returnIntent)
                crowdFavoriteList.removeAt(position)
            } else {
                crowdFavorite.likedByYou = 1
                if (crowdFavorite.isCustom == 1) {
                    likeUnlikeModel = LikeUnlikeModel(0, crowdFavorite.id, crowdFavorite.likedByYou)
                } else {
                    likeUnlikeModel = LikeUnlikeModel(crowdFavorite.id, 0, crowdFavorite.likedByYou)
                }
            }

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            deleteCount.onDeleteCount(position)
            Log.e("TAG", "onBindViewHolder: likedByYou =" + crowdFavorite.likedByYou)
            Config.setLikeDislike(crowdFavorite.likedByYou, holder.likeIv)
            notifyDataSetChanged()
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", crowdFavorite.id)
            intent.putExtra("isCustom", crowdFavorite.isCustom == 1)
            (mContext as MyFavoritesActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        holder.tryNowTv.setOnClickListener {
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
                                    ?.getParentIngredientId(lq.fkIngredientBase)
                            if (item.quentity < lq.baseQuantValue && item.ingredient == parentIngredientId) {
                                isLiqueurQuantityLow = true
                                break
                            }
                        }
                    }
                    for (item in stationList) {
                        for (lq in crowdFavorite.curatedMixersBaseModels) {
                            val parentIngredientId = AppDatabase.getDatabase(mContext)?.mixersDao()
                                ?.getParentIngredientId(lq.fkIngredientMixer)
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
            onCraftCall.onCraftCall(crowdFavorite.id)
        }
    }

    override fun getItemCount(): Int {
        return crowdFavoriteList.size
    }
}