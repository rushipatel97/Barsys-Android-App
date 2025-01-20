package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.BlogListActivity
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MedyoOptionListActivity
import com.app.barsys.activities.MedyoRecipeActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.BlogPostModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur


class MedyoOptionAdapter(
    private val exploreRecipeList: List<BlogPostModel>,
    private val mContext: Context,
) : RecyclerView.Adapter<MedyoOptionAdapter.ExploreRecipeViewHolder>() {

    inner class ExploreRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val recipeImg: RoundedImageView = itemView.findViewById(R.id.recipeImg)
        val exploreRecipeLayout: RelativeLayout = itemView.findViewById(R.id.exploreRecipeLayout)
        val blurView: BlurView = itemView.findViewById(R.id.blurView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExploreRecipeViewHolder {
        if (mContext is MedyoOptionListActivity) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_medyo_list_layout, parent, false)
            return ExploreRecipeViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_medyo_layout, parent, false)
            return ExploreRecipeViewHolder(view)
        }

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medyo_layout, parent, false)
        return ExploreRecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExploreRecipeViewHolder, position: Int) {
        val crowdFavorite = exploreRecipeList[position]
        holder.titleTv.text = crowdFavorite.title
        holder.subTitleTv.text = crowdFavorite.subTitle

        Glide.with(mContext).load(crowdFavorite.imageUrl)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.recipeImg)
        holder.exploreRecipeLayout.setOnClickListener {
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            if (position == 0 || position == 1 || position == 2) {
                val intent = Intent(mContext, MedyoRecipeActivity::class.java)
                intent.putExtra("title", crowdFavorite.title)
                intent.putExtra("position", position)
                if (mContext is MedyoOptionListActivity) {
                    (mContext as MedyoOptionListActivity).startActivityForResult(
                        intent, Constants.MoreOptionRequestCode
                    )
                } else {
                    (mContext as HomeActivity).startActivityForResult(
                        intent, Constants.MoreOptionRequestCode
                    )
                }

            } else {
                val intent = Intent(mContext, BlogListActivity::class.java)
                intent.putExtra("isFromMedyoData", true)
                intent.putExtra("title", crowdFavorite.title)
                intent.putExtra("position", position)

                if (mContext is MedyoOptionListActivity) {
                    (mContext as MedyoOptionListActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                } else {
                    (mContext as HomeActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }

            }

        }
        val radius = 2f

        val decorView = (mContext as BaseActivity).window.decorView;
        val rootView = decorView!!.findViewById<ViewGroup>(android.R.id.content);

        holder.blurView.setupWith(rootView, RenderScriptBlur(mContext))
            .setBlurRadius(radius)

        holder.blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        holder.blurView.clipToOutline = true
        holder.blurView.setBlurRadius(2f)
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }
}