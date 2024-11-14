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
import com.app.barsys.activities.BarsListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixologistActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.BarsModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import java.util.zip.GZIPOutputStream


class BarsAdapter(
    private val barsList: List<BarsModel>,
    private val mContext: Context,
    private val isFromHome: Boolean
) :
    RecyclerView.Adapter<BarsAdapter.BarsViewHolder>() {

    inner class BarsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixologistIV: ImageView = itemView.findViewById(R.id.mixologistIV)
        val instaIcon: ImageView = itemView.findViewById(R.id.instaIcon)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val blurView: BlurView = itemView.findViewById(R.id.blurView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarsViewHolder {

        var view: View? = null
        if (isFromHome) {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mixologist_layout, parent, false)
        } else {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mixologist_list_layout, parent, false)
        }
        return BarsViewHolder(view!!)
    }

    override fun onBindViewHolder(holder: BarsViewHolder, position: Int) {
        val crowdFavorite = barsList[position]
        Glide.with(mContext).load(crowdFavorite.imageUrl)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixologistIV)
        holder.titleTv.text = crowdFavorite.name
        holder.subTitleTv.visibility = View.GONE
        holder.instaIcon.visibility = View.GONE

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, BarsActivity::class.java)
            intent.putExtra("bars", crowdFavorite)
            if (isFromHome) {
                (mContext as HomeActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            } else {
                (mContext as BarsListActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }

        }
        val radius = 20f

        val decorView = (mContext as BaseActivity).window.decorView;
        val rootView = decorView!!.findViewById<ViewGroup>(android.R.id.content);

        holder.blurView.setupWith(rootView, RenderScriptBlur(mContext))
            .setBlurRadius(radius)

        holder.blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        holder.blurView.clipToOutline = true
        holder.blurView.setBlurRadius(20f)
    }

    override fun getItemCount(): Int {
        return barsList.size
    }
}