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
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.setLikeDislike
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class CocktailMixologistAdapter(
    private val cocktailMixologistList: List<UserRecipeModel>,
    private val mContext: Context,
    private val onCraftClick: CraftCallBack
) :
    RecyclerView.Adapter<CocktailMixologistAdapter.ReadyToPourViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val readyToPourIv: RoundedImageView = itemView.findViewById(R.id.crowdFavIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val readyToPourTitleTv: TextView = itemView.findViewById(R.id.crowdFavTitleTv)
        val infoTv: TextView = itemView.findViewById(R.id.ingredientsTv)
        val tryNowTv: TextView = itemView.findViewById(R.id.tryNowTv)
       // val countTv: TextView = itemView.findViewById(R.id.countTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        val cocktailsMixologist = cocktailMixologistList[position]

        Glide.with(mContext).load(cocktailsMixologist.image).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.readyToPourIv)

        holder.readyToPourTitleTv.text = cocktailsMixologist.name
        /*holder.countTv.text = "(" +
                (cocktailsMixologist.userCuratedIngredientsBaseModels.size + cocktailsMixologist.userCuratedMixersBaseModels.size ).toString() + ")"*/

        holder.infoTv.text = Html.fromHtml(cocktailsMixologist.recipesIngredients)
        setLikeDislike(cocktailsMixologist.likedByYou, holder.likeIv)
        holder.likeIv.visibility=View.GONE
        holder.likeIv.setOnClickListener {
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            if (cocktailsMixologist.likedByYou == 1) {
                cocktailsMixologist.likedByYou = 0
            } else {
                cocktailsMixologist.likedByYou = 1
            }
            val likeUnlikeModel =
                LikeUnlikeModel(0, cocktailsMixologist.id, cocktailsMixologist.likedByYou)

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                PostUserFavoritesApiCall
            )
            setLikeDislike(cocktailsMixologist.likedByYou, holder.likeIv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", cocktailsMixologist.id)
            intent.putExtra(Constants.isFromMixologist, true)
            intent.putExtra("isCustom", true)
            (mContext as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        holder.tryNowTv.setOnClickListener {
            onCraftClick.onCraftClick(cocktailsMixologist.id)
        }
    }

    override fun getItemCount(): Int {
        return cocktailMixologistList.size
    }
}