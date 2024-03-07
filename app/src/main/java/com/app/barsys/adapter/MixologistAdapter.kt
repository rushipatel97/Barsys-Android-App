package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.MixologistModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class MixologistAdapter(
    private val mixologistList: List<MixologistModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<MixologistAdapter.MixologistViewHolder>() {

    inner class MixologistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixologistIV: ImageView = itemView.findViewById(R.id.mixologistIV)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixologistViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixologist_layout, parent, false)
        return MixologistViewHolder(view)
    }

    override fun onBindViewHolder(holder: MixologistViewHolder, position: Int) {
        val crowdFavorite = mixologistList[position]
        Glide.with(mContext).load(crowdFavorite.userDisplayImage).into(holder.mixologistIV)
        holder.titleTv.text = crowdFavorite.username
        holder.subTitleTv.text = crowdFavorite.username
    }

    override fun getItemCount(): Int {
        return mixologistList.size
    }
}