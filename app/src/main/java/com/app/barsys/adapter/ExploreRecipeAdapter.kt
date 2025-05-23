package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class ExploreRecipeAdapter(
    private val exploreRecipeList: List<PlayListsTable>,
    private val mContext: Context,
    private val customViewType: Int
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    inner class ExploreRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val recipeImg: RoundedImageView = itemView.findViewById(R.id.recipeImg)
        val exploreRecipeLayout: RelativeLayout = itemView.findViewById(R.id.exploreRecipeLayout)
    }

    inner class CocktailsStarterKitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStarterKitTitle: TextView = itemView.findViewById(R.id.tvStarterKitTitle)
        val tvTotalCocktails: TextView = itemView.findViewById(R.id.tvTotalCocktails)
        val rvIngredientsList: RecyclerView = itemView.findViewById(R.id.rvIngredientsList)
        val ivRecipeImg: ImageView = itemView.findViewById(R.id.ivRecipeImg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            1 -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.layout_cocktails_starter_kit, parent, false)
                CocktailsStarterKitViewHolder(view)
            }

            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_explore_recipe_layout, parent, false)
                ExploreRecipeViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = exploreRecipeList[position]

        when (holder) {
            is CocktailsStarterKitViewHolder -> {
                holder.tvStarterKitTitle.text = item.name
                holder.tvTotalCocktails.text = mContext.getString(
                    R.string.total_cocktails_starter_kit_drinks_in_playlist,
                    item.recipes.size.toString()
                )
                Glide.with(mContext).load(item.playListImage)
                    .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
                    .into(holder.ivRecipeImg)
                holder.itemView.setOnClickListener {
                    val intent = Intent(mContext, MixDetailsActivity::class.java)
                    intent.putExtra("playListId", item.playListId)
                    intent.putExtra("isFromMyMixList", false)
                    (mContext as HomeActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }
            }

            is ExploreRecipeViewHolder -> {
                holder.titleTv.text = item.name
                Glide.with(mContext).load(item.playListImage)
                    .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
                    .into(holder.recipeImg)
                holder.exploreRecipeLayout.setOnClickListener {
//            val intent = Intent(mContext, MixListDetailsActivity::class.java)
                    val intent = Intent(mContext, MixDetailsActivity::class.java)
                    intent.putExtra("playListId", item.playListId)
                    intent.putExtra("isFromMyMixList", false)
                    (mContext as HomeActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }

    override fun getItemViewType(position: Int): Int {
        /*return super.getItemViewType(position)*/
        return if (customViewType == 1) {
            1
        } else {
            2
        }
    }
}