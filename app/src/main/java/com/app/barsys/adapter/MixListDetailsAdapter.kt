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
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class MixListDetailsAdapter(
    private val mixListDetailsList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<MixListDetailsAdapter.MixListDetailsViewHolder>() {

    inner class MixListDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixlistDetailsIv: RoundedImageView = itemView.findViewById(R.id.mixlistDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heart_tv: ImageView = itemView.findViewById(R.id.heart_tv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixListDetailsViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_details_layout, parent, false)
        return MixListDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MixListDetailsViewHolder, position: Int) {
        val allMixList = mixListDetailsList[position]
        Glide.with(mContext).load(allMixList.imageUrl).into(holder.mixlistDetailsIv)
        holder.titleTv.text = allMixList.title + " (" + allMixList.readTime + ")"
        holder.subTitleTv.text = allMixList.subTitle
    }

    override fun getItemCount(): Int {
        return mixListDetailsList.size
    }
}