package com.app.barsys.adapter

import android.app.Activity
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
import com.app.barsys.activities.BarsAndMixologistsListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixologistActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur


class MixologistAdapter(
    private val mixologistList: List<MixologistModel>,
    private val mContext: Context,
    private val isFromHome: Boolean
) :
    RecyclerView.Adapter<MixologistAdapter.MixologistViewHolder>() {

    inner class MixologistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixologistIV: ImageView = itemView.findViewById(R.id.mixologistIV)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val blurView: BlurView = itemView.findViewById(R.id.blurView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixologistViewHolder {
        var view: View? = null
        if (isFromHome) {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mixologist_layout, parent, false)
        } else {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mixologist_list_layout, parent, false)
        }
        return MixologistViewHolder(view!!)
    }

    override fun onBindViewHolder(holder: MixologistViewHolder, position: Int) {
        val crowdFavorite = mixologistList[position]
        Glide.with(mContext).load(crowdFavorite.userDisplayImage)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixologistIV)
        holder.titleTv.text = crowdFavorite.username
        holder.subTitleTv.text = crowdFavorite.email

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, MixologistActivity::class.java)
            intent.putExtra("mixologist", crowdFavorite)
            if (isFromHome) {
                (mContext as HomeActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            } else {
                (mContext as BarsAndMixologistsListActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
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
        return mixologistList.size
    }
}