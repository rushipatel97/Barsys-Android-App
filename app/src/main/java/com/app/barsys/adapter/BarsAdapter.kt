package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class BarsAdapter(
    private val barsList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<BarsAdapter.BarsViewHolder>() {

    inner class BarsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bars_iv: RoundedImageView = itemView.findViewById(R.id.bars_iv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarsViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bars_layout, parent, false)
        return BarsViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarsViewHolder, position: Int) {
        val bars = barsList[position]
        Glide.with(mContext).load(bars.imageUrl).placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.bars_iv)
        holder.titleTv.text = bars.title
    }

    override fun getItemCount(): Int {
        return barsList.size
    }
}