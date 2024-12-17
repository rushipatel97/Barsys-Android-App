package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.BarsActivity
import com.app.barsys.activities.BarsAndMixologistsListActivity
import com.app.barsys.activities.BarsBrandsMixologistActivity
import com.app.barsys.activities.BarsListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixologistActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.BarsBrandsMixologistsModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur


class BarsBrandsMixologistsAdapter(
    private val barsList: List<BarsBrandsMixologistsModel>,
    private val mContext: Context,
    private val isFromHome: Boolean
) :
    RecyclerView.Adapter<BarsBrandsMixologistsAdapter.BarsBrandsMixologistsViewHolder>() {

    inner class BarsBrandsMixologistsViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val mixologistIV: ImageView = itemView.findViewById(R.id.mixologistIV)
        val instaIcon: ImageView = itemView.findViewById(R.id.instaIcon)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val blurView: BlurView = itemView.findViewById(R.id.blurView)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BarsBrandsMixologistsViewHolder {
        var view: View? = null
        view = if (isFromHome) {
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bars_brands_mixologist_combine, parent, false)
        } else {
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mixologist_list_layout, parent, false)
        }
        return BarsBrandsMixologistsViewHolder(view!!)
    }

    override fun onBindViewHolder(holder: BarsBrandsMixologistsViewHolder, position: Int) {
        val crowdFavorite = barsList[position]
        Glide.with(mContext)
            .load(if (crowdFavorite.imageUrl == "") crowdFavorite.userDisplayImage else crowdFavorite.imageUrl)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixologistIV)
        holder.titleTv.text = crowdFavorite.name
        if (crowdFavorite.email != "") {
            holder.subTitleTv.visibility = View.VISIBLE
            holder.subTitleTv.text = crowdFavorite.email
        } else {
            holder.subTitleTv.visibility = View.GONE
        }
        if (crowdFavorite.userDisplayImage != "") {
            holder.instaIcon.visibility = View.VISIBLE
        } else {
            holder.instaIcon.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            if (crowdFavorite.imageUrl != "") {
                val barsModel = BarsModel()
                barsModel.id = crowdFavorite.id
                barsModel.name = crowdFavorite.name
                barsModel.slug = crowdFavorite.slug
                barsModel.description = crowdFavorite.description
                barsModel.imageUrl = crowdFavorite.imageUrl
                barsModel.location = crowdFavorite.location
                barsModel.recipeCount = crowdFavorite.recipeCount
                val intent = Intent(mContext, BarsActivity::class.java)
                intent.putExtra("bars", barsModel)
                if (isFromHome) {
                    (mContext as HomeActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                } else {
                    (mContext as BarsBrandsMixologistActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }
            } else {
                val mixologistModel = MixologistModel()
                mixologistModel.id = crowdFavorite.id
                mixologistModel.username = crowdFavorite.name
                mixologistModel.email = crowdFavorite.email
                mixologistModel.aboutMe = crowdFavorite.about_me
                mixologistModel.userCoverImage = crowdFavorite.userCoverImage
                mixologistModel.userDisplayImage = crowdFavorite.userDisplayImage
                mixologistModel.facebook_profile_url = crowdFavorite.facebook_profile_url
                mixologistModel.twitter_profile_url = crowdFavorite.twitter_profile_url
                mixologistModel.instagram_profile_url = crowdFavorite.instagram_profile_url
                mixologistModel.hasHardware = crowdFavorite.hasHardware
                mixologistModel.usertype = crowdFavorite.usertype
                val intent = Intent(mContext, MixologistActivity::class.java)
                intent.putExtra("mixologist", mixologistModel)
                if (isFromHome) {
                    (mContext as HomeActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                } else {
                    (mContext as BarsBrandsMixologistActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }
            }

        }
        val radius = 5f

        val decorView = (mContext as BaseActivity).window.decorView;
        val rootView = decorView!!.findViewById<ViewGroup>(android.R.id.content);

        holder.blurView.setupWith(rootView, RenderScriptBlur(mContext))
            .setBlurRadius(radius)

        holder.blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        holder.blurView.clipToOutline = true
        holder.blurView.setBlurRadius(5f)
    }

    override fun getItemCount(): Int {
        return barsList.size
    }
}